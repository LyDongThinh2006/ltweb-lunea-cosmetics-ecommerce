package com.lunea.dto;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotBlank;

public record PasswordFormDTO(
    @NotBlank(message = "Vui lòng nhập mật khẩu hiện tại")
    String currentPassword,

    @NotBlank(message = "Vui lòng nhập mật khẩu mới")
    String newPassword,

    @NotBlank(message = "Vui lòng xác nhận mật khẩu mới")
    String confirmPassword) {

    public static PasswordFormDTO from(HttpServletRequest req) {
        String current = req.getParameter("currentPassword");
        String next = req.getParameter("newPassword");
        String confirm = req.getParameter("confirmPassword");
        return new PasswordFormDTO(
            current == null ? "" : current,
            next == null ? "" : next,
            confirm == null ? "" : confirm);
    }
}
