package com.lunea.dto;

import com.lunea.entity.PurchaseOrderEntity;
import com.lunea.entity.PurchaseOrderItemEntity;
import com.lunea.entity.enums.EPurchaseStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class PurchaseOrderDTO {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");

    private final Long id;
    private final String orderCode;
    private final EPurchaseStatus status;
    private final LocalDateTime createdAt;
    private final Long supplierId;
    private final String supplierName;
    private final long version;
    private final String createdByName;
    private final BigDecimal totalCost;
    private final int itemCount;
    private final List<ItemDTO> items;

    public String getCreatedAtLabel() {
        return createdAt.format(DATE_FORMAT);
    }

    @Getter
    @AllArgsConstructor
    public static final class ItemDTO {
        private final Long variantId;
        private final String sku;
        private final String productName;
        private final String variantName;
        private final int quantity;
        private final BigDecimal unitCost;
        private final BigDecimal lineTotal;
    }

    public static PurchaseOrderDTO fromSummary(PurchaseOrderEntity po) {
        return new PurchaseOrderDTO(
                po.getId(),
                po.getOrderCode(),
                po.getStatus(),
                po.getCreatedAt(),
                po.getSupplier().getId(),
                po.getSupplier().getName(),
                po.getVersion(),
                po.getCreatedBy().getFullName(),
                po.getTotalCost(),
                po.getItems().size(),
                List.of());
    }

    public static PurchaseOrderDTO fromDetail(PurchaseOrderEntity po) {
        List<ItemDTO> itemDTOs = po.getItems().stream()
                .sorted(Comparator.comparing(PurchaseOrderItemEntity::getId))
                .map(i -> new ItemDTO(
                        i.getVariant().getId(),
                        i.getVariant().getSku(),
                        i.getVariant().getProduct().getName(),
                        i.getVariant().getVariantName(),
                        i.getQuantity(),
                        i.getUnitCost(),
                        i.getLineTotal()))
                .toList();
        return new PurchaseOrderDTO(
                po.getId(),
                po.getOrderCode(),
                po.getStatus(),
                po.getCreatedAt(),
                po.getSupplier().getId(),
                po.getSupplier().getName(),
                po.getVersion(),
                po.getCreatedBy().getFullName(),
                po.getTotalCost(),
                itemDTOs.size(),
                itemDTOs);
    }
}
