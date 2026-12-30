package com.lunea.dao;

import com.lunea.dto.AdminOrderDetailDTO;
import com.lunea.dto.AdminOrderRowDTO;
import com.lunea.dto.OrderDetailDTO;
import com.lunea.dto.OrderDetailDTO.Item;
import com.lunea.dto.OrderDetailDTO.Payment;
import com.lunea.dto.OrderDetailDTO.ShippingAddress;
import com.lunea.dto.OrderSummaryDTO;
import com.lunea.entity.AddressEntity;
import com.lunea.entity.CouponEntity;
import com.lunea.entity.OrderEntity;
import com.lunea.entity.OrderItemEntity;
import com.lunea.entity.PaymentEntity;
import com.lunea.entity.ProductEntity;
import com.lunea.entity.RegionEntity;
import com.lunea.entity.enums.EOrderStatus;
import com.lunea.entity.enums.EPaymentStatus;
import com.lunea.entity.enums.EProductStatus;
import com.lunea.util.TransactionUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;

public class OrderDAO {
    private final PaymentDAO paymentDAO = new PaymentDAO();

    public OptionalLong findOrderIdByCode(EntityManager em, long customerId, String orderCode) {
        TypedQuery<Long> query = em.createQuery("""
                SELECT o.id FROM SalesOrder o WHERE o.orderCode = :orderCode AND o.customer.id = :customerId
                """, Long.class);
        query.setParameter("orderCode", orderCode);
        query.setParameter("customerId", customerId);
        try {
            return OptionalLong.of(query.getSingleResult());
        } catch (NoResultException failure) {
            return OptionalLong.empty();
        }
    }

    public Optional<OrderEntity> lockById(EntityManager em, long orderId) {
        return Optional.ofNullable(em.find(OrderEntity.class, orderId, LockModeType.PESSIMISTIC_WRITE));
    }

    public Optional<OrderEntity> lockByCustomer(EntityManager em, long customerId, long orderId) {
        TypedQuery<OrderEntity> query = em.createQuery("""
                SELECT o FROM SalesOrder o WHERE o.id = :orderId AND o.customer.id = :customerId
                """, OrderEntity.class);
        query.setParameter("orderId", orderId);
        query.setParameter("customerId", customerId);
        query.setLockMode(LockModeType.PESSIMISTIC_WRITE);
        try {
            return Optional.of(query.getSingleResult());
        } catch (NoResultException failure) {
            return Optional.empty();
        }
    }

    public List<OrderSummaryDTO> findCustomerOrders(long customerId, int offset, int limit) {
        return TransactionUtil.readSnapshot(em -> {
            List<Long> ids = em.createQuery("""
                    SELECT o.id FROM SalesOrder o
                    WHERE o.customer.id = :customerId
                    ORDER BY o.createdAt DESC, o.id DESC
                    """, Long.class).setParameter("customerId", customerId)
                    .setFirstResult(offset).setMaxResults(limit).getResultList();
            if (ids.isEmpty()) return List.of();

            return em.createQuery("""
                    SELECT o FROM SalesOrder o
                    JOIN FETCH o.shippingMethod
                    LEFT JOIN FETCH o.coupon
                    LEFT JOIN FETCH o.items
                    WHERE o.id IN :ids AND o.customer.id = :customerId
                    ORDER BY o.createdAt DESC, o.id DESC
                    """, OrderEntity.class).setParameter("ids", ids).setParameter("customerId", customerId)
                    .getResultList().stream().map(this::toSummary).toList();
        });
    }

    public Optional<OrderDetailDTO> findCustomerOrder(long customerId, long orderId) {
        return TransactionUtil.readSnapshot(em -> findOrderForDetail(em, orderId, customerId)
                .map(order -> toDetail(em, order)));
    }

    public List<AdminOrderRowDTO> findAdminOrders(EOrderStatus status, int offset, int limit) {
        return TransactionUtil.readSnapshot(em -> {
            // Phân trang theo đơn trước khi tải các dòng hàng của trang đó.
            String condition = status == null ? "" : " WHERE o.status = :status";
            TypedQuery<Long> idQuery = em.createQuery("SELECT o.id FROM SalesOrder o" + condition
                    + " ORDER BY o.createdAt DESC, o.id DESC", Long.class);
            if (status != null) idQuery.setParameter("status", status);
            List<Long> ids = idQuery.setFirstResult(offset).setMaxResults(limit).getResultList();
            if (ids.isEmpty()) return List.of();

            List<OrderEntity> orders = em.createQuery("""
                    SELECT o FROM SalesOrder o
                    JOIN FETCH o.customer
                    JOIN FETCH o.shippingMethod
                    LEFT JOIN FETCH o.coupon
                    LEFT JOIN FETCH o.items
                    WHERE o.id IN :ids
                    ORDER BY o.createdAt DESC, o.id DESC
                    """, OrderEntity.class).setParameter("ids", ids).getResultList();
            Map<Long, EPaymentStatus> paymentStatuses = paymentDAO.findLatestStatuses(em, ids);
            return orders.stream().map(order -> new AdminOrderRowDTO(toSummary(order),
                    order.getCustomer().getFullName(), paymentStatuses.get(order.getId()))).toList();
        });
    }

    public Optional<AdminOrderDetailDTO> findAdminOrder(long orderId) {
        return TransactionUtil.readSnapshot(em -> findOrderForDetail(em, orderId, null)
                .map(order -> new AdminOrderDetailDTO(toDetail(em, order), order.getCustomer().getFullName(),
                        order.getStaff() == null ? null : order.getStaff().getFullName())));
    }

    /** Trả cả các trạng thái chưa có đơn với số lượng 0, dùng cho dashboard. */
    public Map<EOrderStatus, Long> countByStatus(EntityManager em) {
        Map<EOrderStatus, Long> counts = new EnumMap<>(EOrderStatus.class);
        for (EOrderStatus status : EOrderStatus.values()) {
            counts.put(status, 0L);
        }
        for (Object[] row : em.createQuery("SELECT o.status, COUNT(o) FROM SalesOrder o GROUP BY o.status",
                Object[].class).getResultList()) {
            counts.put((EOrderStatus) row[0], (Long) row[1]);
        }
        return Map.copyOf(counts);
    }

    private Optional<OrderEntity> findOrderForDetail(EntityManager em, long orderId, Long customerId) {
        String scope = customerId == null
                ? "JOIN FETCH o.customer LEFT JOIN FETCH o.staff WHERE o.id = :orderId"
                : "WHERE o.id = :orderId AND o.customer.id = :customerId";
        TypedQuery<OrderEntity> query = em.createQuery("""
                SELECT o FROM SalesOrder o
                JOIN FETCH o.shippingAddress address
                JOIN FETCH address.ward ward
                LEFT JOIN FETCH ward.parent
                JOIN FETCH o.shippingMethod
                LEFT JOIN FETCH o.coupon
                LEFT JOIN FETCH o.items item
                LEFT JOIN FETCH item.variant variant
                LEFT JOIN FETCH variant.product
                """ + scope, OrderEntity.class).setParameter("orderId", orderId);
        if (customerId != null) query.setParameter("customerId", customerId);
        try {
            return Optional.of(query.getSingleResult());
        } catch (NoResultException failure) {
            return Optional.empty();
        }
    }

    private OrderDetailDTO toDetail(EntityManager em, OrderEntity order) {
        List<Payment> payments = new ArrayList<>();
        for (PaymentEntity payment : paymentDAO.findByOrder(em, order.getId())) {
            payments.add(new Payment(payment.getId(), payment.getMethod(), payment.getStatus(), payment.getAmount()));
        }
        CouponEntity coupon = order.getCoupon();
        return new OrderDetailDTO(toSummary(order), toShippingAddress(order.getShippingAddress()),
                order.getShippingMethod().getName(), coupon == null ? null : coupon.getCode(), order.getNote(),
                toItems(order), List.copyOf(payments));
    }

    private OrderSummaryDTO toSummary(OrderEntity order) {
        long quantity = 0;
        for (OrderItemEntity item : order.getItems()) {
            quantity += item.getQuantity();
        }
        return new OrderSummaryDTO(order.getId(), order.getOrderCode(), order.getStatus(), order.getCreatedAt(),
                quantity, order.getSubtotal(), order.getDiscountAmount(), order.getShippingFee());
    }

    private ShippingAddress toShippingAddress(AddressEntity address) {
        RegionEntity ward = address.getWard();
        RegionEntity province = ward.getParent();
        return new ShippingAddress(address.getReceiverName(), address.getReceiverPhone(), address.getStreet(),
                ward.getName(), province == null ? null : province.getName());
    }

    private List<Item> toItems(OrderEntity order) {
        List<OrderItemEntity> sortedItems = new ArrayList<>(order.getItems());
        sortedItems.sort(Comparator.comparing(OrderItemEntity::getId));
        List<Item> items = new ArrayList<>();
        for (OrderItemEntity item : sortedItems) {
            ProductEntity product = item.getVariant() == null ? null : item.getVariant().getProduct();
            String productSlug = product == null ? null : product.getSlug();
            boolean productAvailable = product != null && product.getStatus() == EProductStatus.ACTIVE;
            items.add(new Item(item.getProductName(), item.getVariantName(), item.getSku(),
                    item.getUnitPrice(), item.getQuantity(), productSlug, productAvailable));
        }
        return List.copyOf(items);
    }

    /** Kiểm tra đơn đã hoàn tất của khách trong transaction hiện tại. */
    public boolean hasCompletedPurchase(EntityManager em, long customerId, long productId) {
        em.flush();
        TypedQuery<Long> query = em.createQuery("""
                SELECT o.id FROM SalesOrder o JOIN o.items i
                WHERE o.customer.id = :customerId AND o.status = :status AND i.variant.product.id = :productId
                """, Long.class);
        query.setParameter("customerId", customerId);
        query.setParameter("status", EOrderStatus.COMPLETED);
        query.setParameter("productId", productId);
        query.setMaxResults(1);
        return !query.getResultList().isEmpty();
    }

    /** Kiểm tra mọi đơn đã tham chiếu địa chỉ, kể cả đơn CANCELED. */
    public boolean existsByShippingAddressId(EntityManager em, long addressId) {
        return existsByReference(em, "o.shippingAddress.id", addressId);
    }

    /** Kiểm tra mọi đơn đã dùng coupon, kể cả đơn CANCELED. */
    public boolean existsByCouponId(EntityManager em, long couponId) {
        return existsByReference(em, "o.coupon.id", couponId);
    }

    /** Kiểm tra mọi đơn đã tham chiếu phương thức vận chuyển, kể cả đơn CANCELED. */
    public boolean existsByShippingMethodId(EntityManager em, long shippingMethodId) {
        return existsByReference(em, "o.shippingMethod.id", shippingMethodId);
    }

    private boolean existsByReference(EntityManager em, String referencePath, long id) {
        em.flush();
        TypedQuery<Long> query = em.createQuery(
                "SELECT o.id FROM SalesOrder o WHERE " + referencePath + " = :id", Long.class);
        query.setParameter("id", id);
        query.setMaxResults(1);
        return !query.getResultList().isEmpty();
    }
}
