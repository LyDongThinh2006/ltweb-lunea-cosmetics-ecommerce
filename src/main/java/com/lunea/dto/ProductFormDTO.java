package com.lunea.dto;

import com.lunea.entity.enums.EProductStatus;
import com.lunea.exception.ValidationException;
import com.lunea.util.ParamsUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public record ProductFormDTO(
        Long id,
        Long version,

        @NotBlank(message = "Tên sản phẩm không được để trống") @Size(min = 2, max = 200, message = "Tên sản phẩm phải từ 2 đến 200 ký tự") String name,

        @NotBlank(message = "Slug không được để trống") @Size(max = 220, message = "Slug tối đa 220 ký tự") @Pattern(regexp = "^[a-z0-9]+(-[a-z0-9]+)*$", message = "Slug chỉ gồm chữ thường không dấu, số và dấu gạch ngang") String slug,

        @NotNull(message = "Vui lòng chọn thương hiệu") Long brandId,

        @NotNull(message = "Vui lòng chọn danh mục") Long categoryId,

        @Size(max = 5000, message = "Mô tả tối đa 5000 ký tự") String description,

        @Size(max = 5000, message = "Thành phần tối đa 5000 ký tự") String ingredients,

        @Size(max = 5000, message = "Hướng dẫn sử dụng tối đa 5000 ký tự") String usageGuide,

        @NotNull(message = "Vui lòng chọn trạng thái sản phẩm") EProductStatus status,
        Set<Long> skinTypeIds) {
    public static ProductFormDTO from(HttpServletRequest req) {
        return new ProductFormDTO(
                ParamsUtil.longOrNull(req, "id"),
                ParamsUtil.longOrNull(req, "version"),
                ParamsUtil.trimmed(req, "name"),
                ParamsUtil.trimmed(req, "slug").toLowerCase(Locale.ROOT),
                ParamsUtil.longOrNull(req, "brandId"),
                ParamsUtil.longOrNull(req, "categoryId"),
                blankToNull(ParamsUtil.trimmed(req, "description")),
                blankToNull(ParamsUtil.trimmed(req, "ingredients")),
                blankToNull(ParamsUtil.trimmed(req, "usageGuide")),
                parseStatus(ParamsUtil.trimmed(req, "status")),
                parseLongSet(req.getParameterValues("skinTypeIds"), "skinTypeIds"));
    }

    private static EProductStatus parseStatus(String raw) {
        if (raw.isEmpty()) {
            return null;
        }
        try {
            return EProductStatus.valueOf(raw.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException failure) {
            throw new ValidationException(Map.of("status", "Trạng thái sản phẩm không hợp lệ"));
        }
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
                throw new ValidationException(Map.of(fieldName, "Danh sách lựa chọn không hợp lệ"));
            }
        }
        return Collections.unmodifiableSet(result);
    }

    private static String blankToNull(String value) {
        return value == null || value.isEmpty() ? null : value;
    }
}
