package com.lunea.dto;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

/**
 * DTO hiển thị biến thể sản phẩm trên trang chi tiết ({@code product-detail.jsp}).
 *
 * <p>Dùng {@code class} có getter chuẩn JavaBean để JSP EL 5.0 đọc trực tiếp.
 */
@Getter
@EqualsAndHashCode
@ToString
public final class VariantDTO {

    private final Long id;
    private final String sku;
    private final String variantName;
    private final BigDecimal price;
    private final int availableQuantity;
    private final boolean sellable;
    private final Map<String, String> attributes;
    private final String primaryImageUrl;

    public VariantDTO(
            Long id,
            String sku,
            String variantName,
            BigDecimal price,
            int availableQuantity,
            boolean sellable,
            Map<String, String> attributes,
            String primaryImageUrl
    ) {
        this.id = id;
        this.sku = sku;
        this.variantName = variantName;
        this.price = price;
        this.availableQuantity = Math.max(0, availableQuantity);
        this.sellable = sellable;
        this.attributes = attributes == null || attributes.isEmpty()
                ? Map.of()
                : Collections.unmodifiableMap(new LinkedHashMap<>(attributes));
        this.primaryImageUrl = primaryImageUrl;
    }

    public boolean isInStock() {
        return sellable && availableQuantity > 0;
    }

    /** Giới hạn tối đa mỗi lần thêm vào giỏ (1–99 và không vượt tồn kho hiện tại). */
    public int getMaxOrderQuantity() {
        return isInStock() ? Math.min(99, availableQuantity) : 1;
    }

    /** Chuỗi tóm tắt thuộc tính của biến thể (ví dụ: {@code Dung tích: 30ml · Tông màu: Rose}). */
    public String getAttributeSummary() {
        if (attributes.isEmpty()) {
            return "";
        }
        return attributes.entrySet().stream()
                .map(entry -> entry.getKey() + ": " + entry.getValue())
                .collect(Collectors.joining(" · "));
    }
}
