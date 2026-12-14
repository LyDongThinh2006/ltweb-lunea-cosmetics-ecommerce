package com.lunea.dto;

import com.lunea.entity.enums.EGender;
import com.lunea.exception.ValidationException;
import com.lunea.util.ParamsUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Map;

public record ProfileFormDTO (
    @NotBlank(message = "Vui lòng nhập họ và tên")
    @Size(min = 2, max = 100, message = "Họ và tên phải từ 2 đến 100 ký tự")
    String fullName,

    @NotBlank(message = "Vui lòng nhập số điện thoại")
    @Pattern(regexp = "^0\\d{9}$", message = "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng 0")
    String phone,

    @Past(message = "Ngày sinh phải trong quá khứ")
    LocalDate dateOfBirth,

    EGender gender,

    Long skinTypeId
){
        public static ProfileFormDTO from(HttpServletRequest request) {
            LocalDate dob = parseDateOrNull(ParamsUtil.trimmed(request, "dateOfBirth"));
            EGender gender = parseGenderOrNull(ParamsUtil.trimmed(request, "gender"));
            Long skinTypeId = ParamsUtil.longOrNull(request, "skinTypeId");

            return new ProfileFormDTO(
                ParamsUtil.trimmed(request, "fullName"),
                ParamsUtil.trimmed(request, "phone"),
                dob,
                gender,
                skinTypeId
            );
        }

        private static LocalDate parseDateOrNull(String raw) {
            if (raw.isEmpty()) {
                return null;
            }
            try {
                return LocalDate.parse(raw);
            } catch (DateTimeException failure) {
                throw new ValidationException(Map.of("dateOfBirth", "Ngày sinh không hợp lệ"));
            }
        }

        private static EGender parseGenderOrNull(String raw) {
            if (raw.isEmpty()) {
                return null;
            }
            try {
                return EGender.valueOf(raw);
            } catch (IllegalArgumentException failure) {
                throw new ValidationException(Map.of("gender", "Giới tính không hợp lệ"));
            }
        }
}
