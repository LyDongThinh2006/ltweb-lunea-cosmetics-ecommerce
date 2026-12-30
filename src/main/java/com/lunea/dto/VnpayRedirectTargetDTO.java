package com.lunea.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class VnpayRedirectTargetDTO {
    private final long orderId;
    private final String orderCode;
    private final long paymentId;
    private final BigDecimal amount;
}
