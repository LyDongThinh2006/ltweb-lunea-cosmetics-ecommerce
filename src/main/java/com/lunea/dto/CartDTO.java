package com.lunea.dto;

import java.math.BigDecimal;
import java.util.List;
import lombok.Getter;

@Getter
public final class CartDTO {
    private final List<CartLineDTO> lines;
    private final BigDecimal subtotal;

    public CartDTO(List<CartLineDTO> lines) {
        this.lines = List.copyOf(lines);
        this.subtotal = this.lines.stream()
                .filter(line -> line.getUnitPrice() != null)
                .map(CartLineDTO::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public long getQuantity() {
        return lines.stream().mapToLong(CartLineDTO::getQuantity).sum();
    }
}
