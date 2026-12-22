package com.lunea.dto;

import com.lunea.util.ParamsUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProductImageFormDTO(
    @NotNull(message = "Thiếu mã sản phẩm")
    Long productId,

    Long variantId,

    @NotBlank(message = "Đường dẫn ảnh không được để trống")
    @Size(max = 500, message = "Đường dẫn ảnh tối đa 500 ký tự")
    @Pattern(
        regexp = "^(?!.*\\.\\.)/(assets/images|media)/[A-Za-z0-9._/-]+$",
        message = "Đường dẫn ảnh phải bắt đầu bằng /assets/images/ hoặc /media/ và không chứa .."
    )
    String url,

    boolean isPrimary,

    @NotNull(message = "Thứ tự hiển thị không được để trống")
    @Min(value = 0, message = "Thứ tự hiển thị phải từ 0 trở lên")
    Integer sortOrder
) {
    public static ProductImageFormDTO from(HttpServletRequest req) {
        Integer parsedOrder = ParamsUtil.intOrNull(req, "sortOrder");
        return new ProductImageFormDTO(
            ParamsUtil.longOrNull(req, "productId"),
            ParamsUtil.longOrNull(req, "variantId"),
            ParamsUtil.trimmed(req, "url"),
            parseBoolean(req, "isPrimary"),
            parsedOrder == null ? 0 : parsedOrder
        );
    }

    private static boolean parseBoolean(HttpServletRequest req, String name) {
        String raw = ParamsUtil.trimmed(req, name);
        return "true".equalsIgnoreCase(raw) || "on".equalsIgnoreCase(raw) || "1".equals(raw);
    }
}
