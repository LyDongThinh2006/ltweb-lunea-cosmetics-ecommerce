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
public final class RegisterFormDTO {
    @NotBlank(message = "Vui lòng nhập họ và tên")
    @Size(min = 2, max = 100, message = "Họ và tên từ 2 đến 100 ký tự")
    private final String fullName;

    @NotBlank(message = "Vui lòng nhập email")
    @Email(message = "Email không đúng định dạng")
    @Size(max = 150, message = "Email tối đa 150 ký tự")
    private final String email;

    @NotBlank(message = "Vui lòng nhập số điện thoại")
    @Pattern(regexp = "^0\\d{9}$", message = "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng 0")
    private final String phone;
    @NotBlank(message = "Vui lòng nhập mật khẩu")
    private final String password;
    @NotBlank(message = "Vui lòng xác nhận mật khẩu")
    private final String confirmPassword;

    public static RegisterFormDTO from (HttpServletRequest req) {
        String rawPassword = req.getParameter("password");
        String rawConfirm = req.getParameter("confirmPassword");

        return new RegisterFormDTO(
            ParamsUtil.trimmed(req, "fullName"),
            ParamsUtil.trimmed(req, "email"),
            ParamsUtil.trimmed(req, "phone"),
            rawPassword == null ? "" : rawPassword,
            rawConfirm == null ? "" : rawConfirm);
    }
}
