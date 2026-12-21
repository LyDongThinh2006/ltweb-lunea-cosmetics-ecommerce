package com.lunea.dto;

import com.lunea.util.ParamsUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SkinTypeFormDTO(
    Long id,

    @NotBlank(message = "Tên loại da không được để trống")
    @Size(min = 2, max = 100, message = "Tên loại da phải từ 2 đến 100 ký tự")
    String name,

    @Size(max = 500, message = "Mô tả tối đa 500 ký tự")
    String description
) {
    public static SkinTypeFormDTO from(HttpServletRequest req) {
        return new SkinTypeFormDTO(
            ParamsUtil.longOrNull(req, "id"),
            ParamsUtil.trimmed(req, "name"),
            blankToNull(ParamsUtil.trimmed(req, "description"))
        );
    }

    private static String blankToNull(String value) {
        return value == null || value.isEmpty() ? null : value;
    }
}
