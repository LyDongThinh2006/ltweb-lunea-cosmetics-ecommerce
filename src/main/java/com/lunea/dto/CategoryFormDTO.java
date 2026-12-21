package com.lunea.dto;

import com.lunea.util.ParamsUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Locale;

public record CategoryFormDTO(
    Long id,

    @NotBlank(message = "Tên danh mục không được để trống")
    @Size(min = 2, max = 100, message = "Tên danh mục phải từ 2 đến 100 ký tự")
    String name,

    @NotBlank(message = "Slug không được để trống")
    @Size(max = 120, message = "Slug tối đa 120 ký tự")
    @Pattern(
        regexp = "^[a-z0-9]+(-[a-z0-9]+)*$",
        message = "Slug chỉ gồm chữ thường không dấu, số và dấu gạch ngang"
    )
    String slug,

    @Size(max = 1000, message = "Mô tả tối đa 1000 ký tự")
    String description,

    Long parentId
) {
    public static CategoryFormDTO from(HttpServletRequest req) {
        return new CategoryFormDTO(
            ParamsUtil.longOrNull(req, "id"),
            ParamsUtil.trimmed(req, "name"),
            ParamsUtil.trimmed(req, "slug").toLowerCase(Locale.ROOT),
            blankToNull(ParamsUtil.trimmed(req, "description")),
            ParamsUtil.longOrNull(req, "parentId")
        );
    }

    private static String blankToNull(String value) {
        return value == null || value.isEmpty() ? null : value;
    }
}
