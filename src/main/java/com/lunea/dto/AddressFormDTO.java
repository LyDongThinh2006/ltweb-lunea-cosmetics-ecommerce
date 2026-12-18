package com.lunea.dto;

import com.lunea.util.ParamsUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AddressFormDTO(
    Long id,

    @NotBlank(message = "Vui lòng nhập tên người nhận")
    @Size(min = 2, max = 100, message = "Tên người nhận phải từ 2 đến 100 ký tự")
    String receiverName,

    @NotBlank(message = "Vui lòng nhập số điện thoại")
    @Pattern(regexp = "^0\\d{9}$", message = "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng 0")
    String receiverPhone,

    @NotNull(message = "Vui lòng chọn xã/phường")
    Long wardId,

    @NotBlank(message = "Vui lòng nhập địa chỉ chi tiết")
    @Size(min = 5, max = 255, message = "Địa chỉ chi tiết phải từ 5 đến 255 ký tự")
    String street,

    boolean isDefault) {

    public static AddressFormDTO from(HttpServletRequest req) {
        return new AddressFormDTO(
            ParamsUtil.longOrNull(req, "id"),
            ParamsUtil.trimmed(req, "receiverName"),
            ParamsUtil.trimmed(req, "receiverPhone"),
            ParamsUtil.longOrNull(req, "wardId"),
            ParamsUtil.trimmed(req, "street"),
            "true".equalsIgnoreCase(ParamsUtil.trimmed(req, "isDefault")));
    }
}
