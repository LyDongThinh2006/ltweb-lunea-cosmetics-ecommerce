package com.lunea.dto;

import com.lunea.entity.PaymentEntity;
import com.lunea.util.ParamsUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class ConfirmBankTransferFormDTO {
    @NotNull(message = "Thiếu mã đơn hàng")
    @Positive(message = "Mã đơn hàng không hợp lệ")
    private final Long orderId;

    @NotNull(message = "Thiếu lần thanh toán")
    @Positive(message = "Lần thanh toán không hợp lệ")
    private final Long paymentId;

    @NotBlank(message = "Vui lòng nhập số tiền thực nhận")
    @Pattern(regexp = ParamsUtil.PAYMENT_AMOUNT_PATTERN, message = "Số tiền thực nhận không hợp lệ")
    private final String receivedAmount;

    @NotBlank(message = "Vui lòng nhập mã giao dịch")
    @Size(max = PaymentEntity.MAX_REFERENCE_LENGTH, message = "Mã giao dịch tối đa 100 ký tự")
    private final String transactionCode;

    public static ConfirmBankTransferFormDTO from(HttpServletRequest request) {
        return new ConfirmBankTransferFormDTO(ParamsUtil.longOrNull(request, "orderId"),
                ParamsUtil.longOrNull(request, "paymentId"), ParamsUtil.trimmed(request, "receivedAmount"),
                ParamsUtil.trimmed(request, "transactionCode").strip());
    }

    public BigDecimal receivedAmountValue() {
        return new BigDecimal(receivedAmount);
    }
}
