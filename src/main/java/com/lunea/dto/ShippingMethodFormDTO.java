package com.lunea.dto;

import com.lunea.util.ParamsUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class ShippingMethodFormDTO {
    private final Long id;

    @NotBlank(message = "Tên phương thức vận chuyển không được để trống")
    @Size(min = 2, max = 100, message = "Tên phương thức phải từ 2 đến 100 ký tự")
    private final String name;

    @NotNull(message = "Phí vận chuyển không được để trống")
    @DecimalMin(value = "0", message = "Phí vận chuyển không được âm")
    @Digits(integer = 13, fraction = 2, message = "Phí vận chuyển không hợp lệ")
    private final BigDecimal baseFee;

    @NotNull(message = "Số ngày dự kiến không được để trống")
    @Min(value = 1, message = "Số ngày giao dự kiến phải lớn hơn 0")
    private final Integer estimatedDays;

    private final boolean active;

    public static ShippingMethodFormDTO from(HttpServletRequest req) {
        String rawFee = ParamsUtil.trimmed(req, "baseFee");
        BigDecimal fee = null;
        if (!rawFee.isEmpty()) {
            try {
                fee = new BigDecimal(rawFee);
            } catch (NumberFormatException ignored) {
                fee = new BigDecimal("-1");
            }
        }
        return new ShippingMethodFormDTO(
                ParamsUtil.longOrNull(req, "id"),
                ParamsUtil.trimmed(req, "name"),
                fee,
                ParamsUtil.intOrNull(req, "estimatedDays"),
                "true".equalsIgnoreCase(req.getParameter("active")) || "on".equalsIgnoreCase(req.getParameter("active")));
    }
}
