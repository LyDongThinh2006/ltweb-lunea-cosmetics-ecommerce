package com.lunea.service;

import com.lunea.config.BankTransferConfig;
import com.lunea.config.VnpayConfig;
import com.lunea.dao.CartDAO;
import com.lunea.dao.CheckoutDAO;
import com.lunea.dao.CouponDAO;
import com.lunea.dao.InventoryDAO;
import com.lunea.dao.OrderDAO;
import com.lunea.dao.PaymentDAO;
import com.lunea.dao.ShippingMethodDAO;
import com.lunea.dto.CheckoutDTO;
import com.lunea.dto.CheckoutFormDTO;
import com.lunea.dto.PlacedOrderDTO;
import com.lunea.dto.VnpayRedirectTargetDTO;
import com.lunea.entity.CartItemEntity;
import com.lunea.entity.OrderEntity;
import com.lunea.entity.PaymentEntity;
import com.lunea.entity.enums.EOrderStatus;
import com.lunea.entity.enums.EPaymentMethod;
import com.lunea.entity.enums.EPaymentStatus;
import com.lunea.exception.BusinessException;
import com.lunea.exception.ForbiddenException;
import com.lunea.exception.ValidationException;
import com.lunea.util.TransactionUtil;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.Map;

public class CheckoutService {
    private final CartService cartService = new CartService();
    private final CartDAO cartDao = new CartDAO();
    private final CheckoutDAO checkoutDao = new CheckoutDAO();
    private final CouponDAO couponDao = new CouponDAO();
    private final InventoryDAO inventoryDao = new InventoryDAO();
    private final OrderDAO orderDao = new OrderDAO();
    private final PaymentDAO paymentDao = new PaymentDAO();
    private final ShippingMethodDAO shippingDao = new ShippingMethodDAO();

    public CheckoutDTO preview(long customerId, Long addressId, Long shippingId, String couponCode) {
        var cart = cartService.viewCustomerCart(customerId);
        BigDecimal discount = couponCode == null || cart.getLines().isEmpty() ? null
                : checkoutDao.findCouponDiscount(couponCode, cart.getSubtotal(), LocalDateTime.now()).orElse(null);
        return new CheckoutDTO(cart, checkoutDao.findAddresses(customerId), checkoutDao.findActiveShippingMethods(),
                addressId, shippingId, couponCode, discount);
    }

    /** Controller đã xác minh checkout token thuộc session và khách đang đăng nhập. */
    public PlacedOrderDTO placeOrder(long customerId, CheckoutFormDTO form) {
        return TransactionUtil.execute(em -> {
            var customer = cartDao.lockCustomer(em, customerId);
            if (customer == null || !customer.isActive()) {
                throw new ForbiddenException();
            }

            var cart = cartDao.lockByCustomer(em, customerId);
            var existing = orderDao.findOrderIdByCode(em, customerId, form.getCheckoutToken());
            if (existing.isPresent()) {
                return existingOrderResult(em, existing.getAsLong());
            }
            EPaymentMethod method = form.getPaymentMethod();
            if (method == EPaymentMethod.BANK_TRANSFER && BankTransferConfig.configuredAccount().isEmpty()) {
                throw new ValidationException(Map.of("paymentMethod", "Chuyển khoản hiện chưa khả dụng."));
            }
            if (method == EPaymentMethod.VNPAY && VnpayConfig.configured().isEmpty()) {
                throw new ValidationException(Map.of("paymentMethod", "Thanh toán qua VNPAY hiện chưa khả dụng."));
            }
            if (cart.isEmpty() || cart.get().getItems().isEmpty()) {
                throw new BusinessException("Giỏ hàng đang trống.");
            }

            var address = checkoutDao.lockOwnedAddress(em, customerId, form.getAddressId());
            var shipping = shippingDao.lockActive(em, form.getShippingMethodId());
            EOrderStatus initialStatus = method.isOnlinePrepaid()
                    ? EOrderStatus.WAITING_PAYMENT : EOrderStatus.WAITING_CONFIRMATION;
            var order = OrderEntity.create(form.getCheckoutToken(), customer, address, shipping,
                    initialStatus, form.getNote());
            var lines = cart.get().getItems().stream()
                    .sorted(Comparator.comparing((CartItemEntity line) -> line.getVariant().getId()))
                    .toList();
            for (CartItemEntity line : lines) {
                var variant = line.getVariant();
                if (!variant.isSellable()) {
                    throw new BusinessException("Biến thể " + variant.getSku() + " đã ngừng bán.");
                }
                if (!inventoryDao.decrease(em, variant.getId(), line.getQuantity())) {
                    throw new BusinessException("Biến thể " + variant.getSku() + " không đủ hàng.");
                }
                order.addItem(variant, line.getQuantity());
            }
            if (form.getCouponCode() != null) {
                applyCoupon(em, order, form.getCouponCode());
            }
            if (method == EPaymentMethod.VNPAY && !VnpayConfig.isSupportedAmount(order.getFinalTotal())) {
                throw new BusinessException(
                        "Thanh toán qua VNPAY chỉ hỗ trợ đơn hàng từ 5.000 ₫ đến dưới 1.000.000.000 ₫.");
            }

            em.persist(order);
            PaymentEntity payment = PaymentEntity.pending(order, method, order.getFinalTotal());
            em.persist(payment);
            cart.get().clear();
            em.flush();

            VnpayRedirectTargetDTO target = method == EPaymentMethod.VNPAY
                    ? new VnpayRedirectTargetDTO(order.getId(), order.getOrderCode(),
                            payment.getId(), payment.getAmount())
                    : null;
            return new PlacedOrderDTO(order.getId(), target);
        });
    }

    private PlacedOrderDTO existingOrderResult(EntityManager em, long orderId) {
        var existingOrder = orderDao.lockById(em, orderId);
        if (existingOrder.isPresent() && existingOrder.get().getStatus() == EOrderStatus.WAITING_PAYMENT
                && VnpayConfig.configured().isPresent()) {
            var pendingVnpay = paymentDao.findByOrder(em, orderId).stream()
                    .filter(payment -> payment.getMethod() == EPaymentMethod.VNPAY
                            && payment.getStatus() == EPaymentStatus.PENDING)
                    .findFirst();
            if (pendingVnpay.isPresent()) {
                var order = existingOrder.get();
                var payment = pendingVnpay.get();
                return new PlacedOrderDTO(orderId, new VnpayRedirectTargetDTO(
                        order.getId(), order.getOrderCode(), payment.getId(), payment.getAmount()));
            }
        }
        return new PlacedOrderDTO(orderId, null);
    }

    private void applyCoupon(EntityManager em, OrderEntity order, String code) {
        var coupon = couponDao.lockByCode(em, code).orElseThrow(() ->
                new ValidationException(Map.of("couponCode", "Mã giảm giá không tồn tại.")));
        try {
            coupon.consumeUsage(order.getSubtotal(), order.getCreatedAt());
        } catch (BusinessException failure) {
            throw new ValidationException(Map.of("couponCode", failure.getMessage()));
        }
        order.applyCoupon(coupon);
    }
}
