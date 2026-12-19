package com.lunea.service;

import com.lunea.dao.CouponDAO;
import com.lunea.dao.InventoryDAO;
import com.lunea.dao.OrderDAO;
import com.lunea.dao.PaymentDAO;
import com.lunea.dto.OrderDetailDTO;
import com.lunea.dto.OrderSummaryDTO;
import com.lunea.entity.OrderEntity;
import com.lunea.entity.OrderItemEntity;
import com.lunea.entity.enums.EOrderStatus;
import com.lunea.entity.enums.EPaymentStatus;
import com.lunea.exception.BusinessException;
import com.lunea.exception.ForbiddenException;
import com.lunea.exception.NotFoundException;
import com.lunea.util.TransactionUtil;
import jakarta.persistence.EntityManager;
import java.util.Comparator;
import java.util.List;

public class OrderService {
    private final OrderDAO orderDao = new OrderDAO();
    private final InventoryDAO inventoryDao = new InventoryDAO();
    private final CouponDAO couponDao = new CouponDAO();
    private final PaymentDAO paymentDao = new PaymentDAO();

    public List<OrderSummaryDTO> listCustomerOrders(long customerId) {
        return orderDao.findCustomerOrders(customerId);
    }

    public OrderDetailDTO customerOrder(long customerId, long orderId) {
        return orderDao.findCustomerOrder(customerId, orderId).orElseThrow(NotFoundException::new);
    }

    public void cancelByCustomer(long customerId, long orderId) {
        TransactionUtil.execute(em -> {
            var order = orderDao.lockByCustomer(em, customerId, orderId).orElseThrow(NotFoundException::new);
            if (!order.getCustomer().isActive()) {
                throw new ForbiddenException();
            }
            cancelLockedOrder(em, order);
            return null;
        });
    }

    private void cancelLockedOrder(EntityManager em, OrderEntity order) {
        if (!order.getStatus().canCancelByCustomer()) {
            throw new BusinessException("Đơn hàng không thể hủy ở trạng thái hiện tại");
        }

        order.getItems().stream()
                .sorted(Comparator.comparingLong((OrderItemEntity item) -> item.getVariant().getId()))
                .forEach(item -> inventoryDao.increase(em, item.getVariant().getId(), item.getQuantity()));
        if (order.getCoupon() != null) {
            couponDao.release(em, order.getCoupon().getId());
        }
        order.changeStatus(EOrderStatus.CANCELED, null);
        for (var payment : paymentDao.findByOrder(em, order.getId())) {
            if (payment.getStatus() == EPaymentStatus.PENDING) {
                payment.cancel();
            }
        }
    }
}
