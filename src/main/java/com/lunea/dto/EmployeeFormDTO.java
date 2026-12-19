package com.lunea.dto;

import com.lunea.entity.enums.EUserStatus;
import com.lunea.exception.ValidationException;
import com.lunea.util.ParamsUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Map;

public record EmployeeFormDTO(
    Long id,

    @NotBlank(message = "Vui lòng nhập họ và tên")
    @Size(min = 2, max = 100, message = "Họ và tên phải từ 2 đến 100 ký tự")
    String fullName,

    @NotBlank(message = "Vui lòng nhập email")
    @Email(message = "Email không đúng định dạng")
    @Size(max = 150, message = "Email không được vượt quá 150 ký tự")
    String email,

    @NotBlank(message = "Vui lòng nhập số điện thoại")
    @Pattern(regexp = "^0\\d{9}$",
        message = "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng 0")
    String phone,

    @NotNull(message = "Vui lòng chọn ngày vào làm")
    LocalDate hireDate,

    @NotNull(message = "Vui lòng chọn vai trò")
    Long roleId,

    EUserStatus status,

    String initialPassword
) {
    public static EmployeeFormDTO from(HttpServletRequest req) {
        String rawPassword = req.getParameter("initialPassword");
        return new EmployeeFormDTO(
            ParamsUtil.longOrNull(req, "id"),
            ParamsUtil.trimmed(req, "fullName"),
            ParamsUtil.trimmed(req, "email"),
            ParamsUtil.trimmed(req, "phone"),
            parseDateOrNull(ParamsUtil.trimmed(req, "hireDate")),
            ParamsUtil.longOrNull(req, "roleId"),
            parseStatusOrNull(ParamsUtil.trimmed(req, "status")),
            rawPassword == null ? "" : rawPassword);
    }

    private static LocalDate parseDateOrNull(String raw) {
        if (raw.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(raw);
        } catch (DateTimeException failure) {
            throw new ValidationException(Map.of("hireDate", "Ngày vào làm không hợp lệ"));
        }
    }

    private static EUserStatus parseStatusOrNull(String raw) {
        if (raw.isEmpty()) {
            return null;
        }
        try {
            return EUserStatus.valueOf(raw);
        } catch (IllegalArgumentException failure) {
            throw new ValidationException(Map.of("status", "Trạng thái không hợp lệ"));
        }
    }
}
