package com.lunea.dto;

import com.lunea.util.ParamsUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AttributeFormDTO(
    Long id,

    @NotBlank(message = "Tên thuộc tính không được để trống")
    @Size(min = 2, max = 100, message = "Tên thuộc tính phải từ 2 đến 100 ký tự")
    String name
) {
    public static AttributeFormDTO from(HttpServletRequest req) {
        return new AttributeFormDTO(
            ParamsUtil.longOrNull(req, "id"),
            ParamsUtil.trimmed(req, "name")
        );
    }
}
