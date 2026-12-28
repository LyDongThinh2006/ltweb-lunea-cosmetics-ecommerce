package com.lunea.entity;

import com.lunea.entity.enums.EOrderStatus;
import com.lunea.exception.BusinessException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.Hibernate;

@Entity(name = "SalesOrder")
@Table(name = "orders")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, updatable = false, length = 30)
    private String orderCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false, updatable = false)
    private CustomerEntity customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shipping_address_id", nullable = false, updatable = false)
    private AddressEntity shippingAddress;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shipping_method_id", nullable = false, updatable = false)
    private ShippingMethodEntity shippingMethod;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coupon_id", updatable = false)
    private CouponEntity coupon;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "staff_id")
    private EmployeeEntity staff;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private EOrderStatus status;

    @Column(updatable = false, length = 500)
    private String note;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.PERSIST)
    private List<OrderItemEntity> items = new ArrayList<>();

    public static OrderEntity create(String code, CustomerEntity customer, AddressEntity address,
                                     ShippingMethodEntity shippingMethod, EOrderStatus initial, String note) {
        return create(code, customer, address, shippingMethod, initial, note, LocalDateTime.now());
    }

    public static OrderEntity create(String code, CustomerEntity customer, AddressEntity address,
                                     ShippingMethodEntity shippingMethod, EOrderStatus initial, String note,
                                     LocalDateTime createdAt) {
        if (code == null || code.isBlank() || code.length() > 30) {
            throw new BusinessException("Mã đơn hàng không hợp lệ");
        }
        if (initial != EOrderStatus.WAITING_CONFIRMATION && initial != EOrderStatus.WAITING_PAYMENT) {
            throw new BusinessException("Trạng thái khởi tạo đơn hàng không hợp lệ");
        }
        if (note != null && note.length() > 500) {
            throw new BusinessException("Ghi chú tối đa 500 ký tự");
        }

        OrderEntity order = new OrderEntity();
        order.customer = Objects.requireNonNull(customer, "Thiếu khách hàng");
        order.shippingAddress = Objects.requireNonNull(address, "Thiếu địa chỉ giao hàng");
        order.shippingMethod = Objects.requireNonNull(shippingMethod, "Thiếu phương thức vận chuyển");
        CustomerEntity owner = address.getCustomer();
        if (address.isArchived() || owner == null
                || (owner != customer && (customer.getId() == null || !customer.getId().equals(owner.getId())))) {
            throw new BusinessException("Địa chỉ giao hàng không hợp lệ");
        }
        if (!shippingMethod.isActive()) {
            throw new BusinessException("Phương thức vận chuyển đã ngừng sử dụng");
        }
        order.orderCode = code;
        order.status = initial;
        order.note = note;
        order.createdAt = Objects.requireNonNull(createdAt, "Thiếu thời điểm đặt hàng").truncatedTo(ChronoUnit.MICROS);
        return order;
    }

    public List<OrderItemEntity> getItems() {
        return Collections.unmodifiableList(items);
    }

    public void addItem(ProductVariantEntity variant, int quantity) {
        requireMutableItems();
        items.add(new OrderItemEntity(this, variant, quantity));
    }

    /** Caller kiểm tra và tiêu lượt coupon trong cùng transaction sau khi đã thêm các dòng hàng. */
    public void applyCoupon(CouponEntity coupon) {
        requireMutableItems();
        requireItems();
        this.coupon = Objects.requireNonNull(coupon, "Thiếu mã giảm giá");
    }

    private void requireMutableItems() {
        if (id != null || coupon != null
                || (status != EOrderStatus.WAITING_CONFIRMATION && status != EOrderStatus.WAITING_PAYMENT)) {
            throw new BusinessException("Đơn hàng đã chốt dòng hàng và mã giảm giá");
        }
    }

    @PrePersist
    private void requireItems() {
        if (items.isEmpty()) {
            throw new BusinessException("Đơn hàng phải có ít nhất một dòng sản phẩm");
        }
    }

    public BigDecimal getSubtotal() {
        return items.stream().map(OrderItemEntity::getLineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getDiscountAmount() {
        return discountFor(getSubtotal());
    }

    public BigDecimal getShippingFee() {
        return shippingMethod.getBaseFee();
    }

    public BigDecimal getFinalTotal() {
        BigDecimal subtotal = getSubtotal();
        return subtotal.subtract(discountFor(subtotal)).add(getShippingFee());
    }

    private BigDecimal discountFor(BigDecimal subtotal) {
        return coupon == null ? BigDecimal.ZERO : coupon.discountFor(subtotal, createdAt);
    }

    public void changeStatus(EOrderStatus next, EmployeeEntity by) {
        if (!status.canMoveTo(next)) {
            throw new BusinessException("Không thể chuyển đơn từ " + status + " sang " + next);
        }
        this.status = next;
        if (by != null) {
            this.staff = by;
        }
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || Hibernate.getClass(this) != Hibernate.getClass(other)) {
            return false;
        }
        OrderEntity that = (OrderEntity) other;
        return id != null && id.equals(that.getId());
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}
