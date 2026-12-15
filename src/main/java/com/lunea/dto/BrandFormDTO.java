package com.lunea.dto;

import com.lunea.util.ParamsUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BrandFormDTO(
        Long id,

        @NotBlank(message = "Tên thương hiệu không để trống") @Size(min = 2, max = 100, message = "Tên thương hiệu phải từ 2 đến 100 ký tự") String name,

        @Size(max = 100, message = "Xuất xứ tối đa 100 ký tự") String origin,

        @Size(max = 255, message = "Đường dẫn logo tối đa 255 ký tự") @Pattern(regexp = "^(?!.*\\.\\.)/(assets/images|media)/[A-Za-z0-9._/-]+$", message = "Đường dẫn logo phải bắt đầu bằng /assets/images/ hoặc /media/") String logoUrl,

        @Size(max = 2000, message = "Mô tả tối đa 2000 ký tự") String description) {
    public static BrandFormDTO from(HttpServletRequest req) {
        return new BrandFormDTO(
                ParamsUtil.longOrNull(req, "id"),
                ParamsUtil.trimmed(req, "name"),
                blankToNull(ParamsUtil.trimmed(req, "origin")),
                blankToNull(ParamsUtil.trimmed(req, "logoUrl")),
                blankToNull(ParamsUtil.trimmed(req, "description")));
    }

    private static String blankToNull(String value) {
        return value == null || value.isEmpty() ? null : value;
    }
}
