package com.lunea.dto;

import com.lunea.util.ParamsUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class SupplierFormDTO {
    private final Long id;

    @NotBlank(message = "Tên nhà cung cấp không được để trống")
    @Size(min = 2, max = 150, message = "Tên nhà cung cấp phải từ 2 đến 150 ký tự")
    private final String name;

    @Size(max = 20, message = "Số điện thoại tối đa 20 ký tự")
    @Pattern(regexp = "^$|^[0-9+()\\-\\s]{8,20}$", message = "Số điện thoại không hợp lệ")
    private final String phone;

    @Size(max = 150, message = "Email tối đa 150 ký tự")
    @Email(message = "Email không hợp lệ")
    private final String email;

    @Size(max = 500, message = "Địa chỉ tối đa 500 ký tự")
    private final String address;

    public static SupplierFormDTO from(HttpServletRequest req) {
        return new SupplierFormDTO(
                ParamsUtil.longOrNull(req, "id"),
                ParamsUtil.trimmed(req, "name"),
                blankToNull(ParamsUtil.trimmed(req, "phone")),
                blankToNull(ParamsUtil.trimmed(req, "email")),
                blankToNull(ParamsUtil.trimmed(req, "address")));
    }

    private static String blankToNull(String value) {
        return value == null || value.isEmpty() ? null : value;
    }
}
