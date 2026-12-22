package com.lunea.dto;

import com.lunea.util.ParamsUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AttributeValueFormDTO(
    @NotNull(message = "Thiếu mã thuộc tính")
    Long attributeId,

    @NotBlank(message = "Giá trị thuộc tính không được để trống")
    @Size(min = 1, max = 100, message = "Giá trị thuộc tính phải từ 1 đến 100 ký tự")
    String value
) {
    public static AttributeValueFormDTO from(HttpServletRequest req) {
        return new AttributeValueFormDTO(
            ParamsUtil.longOrNull(req, "attributeId"),
            ParamsUtil.trimmed(req, "value")
        );
    }
}
