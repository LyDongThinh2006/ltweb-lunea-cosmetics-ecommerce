package com.lunea.dto;

import com.lunea.entity.enums.EOrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class OrderSummaryDTO {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");

    private final long id;
    private final String orderCode;
    private final EOrderStatus status;
    private final LocalDateTime createdAt;
    private final long quantity;
    private final BigDecimal subtotal;
    private final BigDecimal discountAmount;
    private final BigDecimal shippingFee;

    public BigDecimal getFinalTotal() {
        return subtotal.subtract(discountAmount).add(shippingFee);
    }

    public String getCreatedAtLabel() {
        return createdAt.format(DATE_FORMAT);
    }

    public String getStatusLabel() {
        return status.getLabel();
    }
}
