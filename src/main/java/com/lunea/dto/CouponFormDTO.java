package com.lunea.dto;

import com.lunea.entity.CouponEntity;
import com.lunea.entity.enums.EDiscountType;
import com.lunea.util.ParamsUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class CouponFormDTO {
    private final Long id;
    private final Long version;

    @NotBlank(message = "Mã giảm giá không được để trống")
    @Pattern(regexp = "^[A-Z0-9]{4,30}$", message = "Mã giảm giá gồm 4-30 ký tự chữ in hoa hoặc số")
    private final String code;

    @NotNull(message = "Vui lòng chọn loại giảm giá")
    private final EDiscountType discountType;

    @NotNull(message = "Giá trị giảm không được để trống")
    @DecimalMin(value = "0.01", message = "Giá trị giảm phải lớn hơn 0")
    @Digits(integer = 13, fraction = 2, message = "Giá trị giảm không hợp lệ")
    private final BigDecimal discountValue;

    @NotNull(message = "Giá trị đơn tối thiểu không được để trống")
    @DecimalMin(value = "0", message = "Giá trị đơn tối thiểu không được âm")
    @Digits(integer = 13, fraction = 2, message = "Giá trị đơn tối thiểu không hợp lệ")
    private final BigDecimal minOrderValue;

    @NotNull(message = "Vui lòng chọn thời gian bắt đầu hợp lệ")
    private final LocalDateTime startDate;

    @NotNull(message = "Vui lòng chọn thời gian kết thúc hợp lệ")
    private final LocalDateTime endDate;

    @Min(value = 1, message = "Giới hạn lượt sử dụng phải lớn hơn 0")
    private final Integer usageLimit;

    private final boolean active;

    public static CouponFormDTO from(HttpServletRequest req) {
        return new CouponFormDTO(
                ParamsUtil.longOrNull(req, "id"),
                ParamsUtil.longOrNull(req, "version"),
                CouponEntity.normalizeCode(ParamsUtil.trimmed(req, "code")),
                ParamsUtil.enumOrNull(req, "discountType", EDiscountType.class),
                parseDecimalOrNull(ParamsUtil.trimmed(req, "discountValue")),
                parseDecimalOrNull(ParamsUtil.trimmed(req, "minOrderValue")),
                parseDateTimeOrNull(ParamsUtil.trimmed(req, "startDate")),
                parseDateTimeOrNull(ParamsUtil.trimmed(req, "endDate")),
                ParamsUtil.intOrNull(req, "usageLimit"),
                "true".equalsIgnoreCase(req.getParameter("active")) || "on".equalsIgnoreCase(req.getParameter("active")));
    }

    private static BigDecimal parseDecimalOrNull(String raw) {
        if (raw.isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(raw);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static LocalDateTime parseDateTimeOrNull(String raw) {
        if (raw.isEmpty()) {
            return null;
        }
        try {
            return LocalDateTime.parse(raw);
        } catch (DateTimeParseException ignored) {
            return null;
        }
    }
}
