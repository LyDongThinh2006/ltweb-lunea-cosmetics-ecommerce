package com.lunea.entity;

import com.lunea.entity.enums.EPurchaseStatus;
import com.lunea.exception.BusinessException;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.Hibernate;

@Entity
@Table(
    name = "purchase_orders",
    indexes = {
        @Index(name = "ix_purchase_order_supplier", columnList = "supplier_id"),
        @Index(name = "ix_purchase_order_status", columnList = "status")
    }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PurchaseOrderEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String orderCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EPurchaseStatus status = EPurchaseStatus.DRAFT;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id", nullable = false)
    private SupplierEntity supplier;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private EmployeeEntity createdBy;

    @OneToMany(mappedBy = "purchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseOrderItemEntity> items = new ArrayList<>();

    @Version
    private long version;

    private PurchaseOrderEntity(String orderCode, SupplierEntity supplier, EmployeeEntity createdBy,
                                LocalDateTime createdAt) {
        this.orderCode = Objects.requireNonNull(orderCode, "Mã phiếu nhập không được để trống").trim();
        this.supplier = Objects.requireNonNull(supplier, "Nhà cung cấp không được để trống");
        this.createdBy = Objects.requireNonNull(createdBy, "Nhân viên tạo phiếu không được để trống");
        this.status = EPurchaseStatus.DRAFT;
        this.createdAt = Objects.requireNonNull(createdAt, "Thiếu thời điểm tạo phiếu nhập");
    }

    public static PurchaseOrderEntity create(String orderCode, SupplierEntity supplier, EmployeeEntity createdBy) {
        return create(orderCode, supplier, createdBy, LocalDateTime.now());
    }

    public static PurchaseOrderEntity create(String orderCode, SupplierEntity supplier, EmployeeEntity createdBy,
                                             LocalDateTime createdAt) {
        return new PurchaseOrderEntity(orderCode, supplier, createdBy, createdAt);
    }

    public void addItem(ProductVariantEntity variant, int quantity, BigDecimal unitCost) {
        if (status != EPurchaseStatus.DRAFT) {
            throw new BusinessException("Chỉ phiếu nhập ở trạng thái nháp mới được sửa dòng hàng");
        }
        items.add(PurchaseOrderItemEntity.create(this, variant, quantity, unitCost));
    }

    public void replaceDraft(SupplierEntity supplier) {
        if (status != EPurchaseStatus.DRAFT) {
            throw new BusinessException("Chỉ phiếu nhập ở trạng thái nháp mới được sửa dòng hàng");
        }
        this.supplier = Objects.requireNonNull(supplier, "Nhà cung cấp không được để trống");
        items.clear();
    }

    public void changeStatus(EPurchaseStatus next) {
        if (!status.canMoveTo(next)) {
            throw new BusinessException("Không thể chuyển phiếu nhập từ " + status + " sang " + next);
        }
        this.status = next;
    }

    public void markOrdered() {
        if (items.isEmpty()) {
            throw new BusinessException("Phiếu nhập phải có ít nhất một sản phẩm trước khi đặt hàng");
        }
        changeStatus(EPurchaseStatus.ORDERED);
    }

    public void markReceived() {
        changeStatus(EPurchaseStatus.RECEIVED);
    }

    public void cancel() {
        changeStatus(EPurchaseStatus.CANCELED);
    }

    public BigDecimal getTotalCost() {
        return items.stream()
            .map(PurchaseOrderItemEntity::getLineTotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || Hibernate.getClass(this) != Hibernate.getClass(other)) {
            return false;
        }
        PurchaseOrderEntity that = (PurchaseOrderEntity) other;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}
