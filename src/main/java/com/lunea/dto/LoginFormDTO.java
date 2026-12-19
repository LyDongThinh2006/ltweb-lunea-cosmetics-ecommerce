package com.lunea.dto;

import com.lunea.util.ParamsUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginFormDTO (
    @NotBlank(message = "Vui lòng nhập email")
    @Email(message = "Email không đúng định dạng")
    @Size(max = 150, message = "Email tối đa 150 ký tự")
    String email,

    @NotBlank(message = "Vui lòng nhập mật khẩu")
    String password,

    String returnUrl){
    public static LoginFormDTO from(HttpServletRequest req) {
        String rawPassword = req.getParameter("password");
        return new LoginFormDTO(
            ParamsUtil.trimmed(req, "email"),
            rawPassword == null ? "" : rawPassword,
            ParamsUtil.trimmed(req, "returnUrl"));
    }
}
