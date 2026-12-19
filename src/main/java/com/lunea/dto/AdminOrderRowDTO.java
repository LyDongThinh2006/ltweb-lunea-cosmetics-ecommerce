package com.lunea.dto;

import com.lunea.entity.enums.EPaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class AdminOrderRowDTO {
    private final OrderSummaryDTO summary;
    private final String customerName;
    private final EPaymentStatus latestPaymentStatus;
}
