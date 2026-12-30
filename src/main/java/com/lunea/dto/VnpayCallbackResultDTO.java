package com.lunea.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class VnpayCallbackResultDTO {
    private final String rspCode;
    private final String rspMessage;
    private final Long orderId;
    private final String orderCode;
    private final boolean succeeded;
    private final String userMessage;
}
