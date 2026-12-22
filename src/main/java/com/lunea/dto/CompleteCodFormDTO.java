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
public final class CompleteCodFormDTO {
    @NotNull(message = "Thiếu mã đơn hàng")
    @Positive(message = "Mã đơn hàng không hợp lệ")
    private final Long orderId;

    @NotBlank(message = "Vui lòng nhập số tiền thực nhận")
    @Pattern(regexp = ParamsUtil.PAYMENT_AMOUNT_PATTERN, message = "Số tiền thực nhận không hợp lệ")
    private final String receivedAmount;

    public static CompleteCodFormDTO from(HttpServletRequest request) {
        return new CompleteCodFormDTO(ParamsUtil.longOrNull(request, "orderId"),
                ParamsUtil.trimmed(request, "receivedAmount"));
    }

    public BigDecimal receivedAmountValue() {
        return new BigDecimal(receivedAmount);
    }
}
