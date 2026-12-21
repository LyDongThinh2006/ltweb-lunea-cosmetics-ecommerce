package com.lunea.dto;

import com.lunea.exception.ValidationException;
import com.lunea.util.ParamsUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public record VariantFormDTO(
        Long id,
        Long version,

        @NotNull(message = "Thiếu mã sản phẩm") Long productId,

        @NotBlank(message = "Mã SKU không được để trống") @Pattern(regexp = "^[A-Z0-9-]{3,50}$", message = "Mã SKU dài 3–50 ký tự, chỉ gồm chữ in hoa, số và dấu gạch ngang") String sku,

        @NotBlank(message = "Tên biến thể không được để trống") @Size(max = 150, message = "Tên biến thể tối đa 150 ký tự") String variantName,

        @NotNull(message = "Giá bán không được để trống") @DecimalMin(value = "0", message = "Giá bán không được âm") @Digits(integer = 13, fraction = 0, message = "Giá bán phải là số nguyên đồng VNĐ (tối đa 13 chữ số)") BigDecimal price,

        boolean isActive,

        Set<Long> attributeValueIds,

        @Min(value = 0, message = "Ngưỡng cảnh báo tồn kho không được âm") Integer minThreshold) {
    public static VariantFormDTO from(HttpServletRequest req) {
        return new VariantFormDTO(
                ParamsUtil.longOrNull(req, "id"),
                ParamsUtil.longOrNull(req, "version"),
                ParamsUtil.longOrNull(req, "productId"),
                ParamsUtil.trimmed(req, "sku").toUpperCase(Locale.ROOT),
                ParamsUtil.trimmed(req, "variantName"),
                parseBigDecimal(ParamsUtil.trimmed(req, "price"), "price"),
                parseBoolean(req, "isActive"),
                parseLongSet(req.getParameterValues("attributeValueIds"), "attributeValueIds"),
                ParamsUtil.intOrNull(req, "minThreshold"));
    }

    private static BigDecimal parseBigDecimal(String raw, String fieldName) {
        if (raw.isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(raw);
        } catch (NumberFormatException failure) {
            throw new ValidationException(Map.of(fieldName, "Vui lòng nhập số tiền hợp lệ"));
        }
    }

    private static boolean parseBoolean(HttpServletRequest req, String name) {
        String raw = ParamsUtil.trimmed(req, name);
        return "true".equalsIgnoreCase(raw) || "on".equalsIgnoreCase(raw) || "1".equals(raw);
    }

    private static Set<Long> parseLongSet(String[] values, String fieldName) {
        if (values == null || values.length == 0) {
            return Set.of();
        }
        Set<Long> result = new LinkedHashSet<>();
        for (String raw : values) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            try {
                result.add(Long.valueOf(raw.trim()));
            } catch (NumberFormatException failure) {
                throw new ValidationException(Map.of(fieldName, "Danh sách thuộc tính không hợp lệ"));
            }
        }
        return Collections.unmodifiableSet(result);
    }
}