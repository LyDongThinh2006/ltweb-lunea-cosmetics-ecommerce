package com.lunea.dto;

import com.lunea.util.ParamsUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class ConfirmRefundFormDTO {
    @NotNull(message = "Thiếu mã đơn hàng")
    @Positive(message = "Mã đơn hàng không hợp lệ")
    private final Long orderId;

    @NotNull(message = "Thiếu lần thanh toán")
    @Positive(message = "Lần thanh toán không hợp lệ")
    private final Long paymentId;

    @NotBlank(message = "Vui lòng nhập số tiền đã hoàn")
    @Pattern(regexp = ParamsUtil.PAYMENT_AMOUNT_PATTERN, message = "Số tiền đã hoàn không hợp lệ")
    private final String refundedAmount;

    public static ConfirmRefundFormDTO from(HttpServletRequest request) {
        return new ConfirmRefundFormDTO(ParamsUtil.longOrNull(request, "orderId"),
                ParamsUtil.longOrNull(request, "paymentId"), ParamsUtil.trimmed(request, "refundedAmount"));
    }

    public BigDecimal refundedAmountValue() {
        return new BigDecimal(refundedAmount);
    }
}
