package com.lunea.dto;

import com.lunea.util.ParamsUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ForgotPasswordFormDTO(
    @NotBlank(message = "Vui lòng nhập email")
    @Email(message = "Email không đúng định dạng")
    @Size(max = 150, message = "Email tối đa 150 ký tự")
    String email
) {
    public static ForgotPasswordFormDTO from(HttpServletRequest req) {
        return new ForgotPasswordFormDTO(ParamsUtil.trimmed(req, "email"));
    }
}
