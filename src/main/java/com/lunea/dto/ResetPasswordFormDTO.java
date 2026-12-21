package com.lunea.dto;

import com.lunea.util.ParamsUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ResetPasswordFormDTO(
    @NotBlank(message = "Vui lòng nhập email")
    @Email(message = "Email không đúng định dạng")
    @Size(max = 150, message = "Email tối đa 150 ký tự")
    String email,

    @NotBlank(message = "Vui lòng nhập mã OTP")
    @Pattern(regexp = "^\\d{6}$", message = "Mã OTP phải gồm đúng 6 chữ số")
    String otp,

    @NotBlank(message = "Vui lòng nhập mật khẩu mới")
    String newPassword,

    @NotBlank(message = "Vui lòng xác nhận mật khẩu mới")
    String confirmPassword
) {
    public static ResetPasswordFormDTO from(HttpServletRequest req) {
        String newPassword = req.getParameter("newPassword");
        String confirmPassword = req.getParameter("confirmPassword");
        return new ResetPasswordFormDTO(
            ParamsUtil.trimmed(req, "email"),
            ParamsUtil.trimmed(req, "otp"),
            newPassword == null ? "" : newPassword,
            confirmPassword == null ? "" : confirmPassword
        );
    }
}
