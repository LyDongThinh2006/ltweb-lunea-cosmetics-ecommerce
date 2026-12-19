package com.lunea.dto;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
public final class CheckoutDTO {
    private final CartDTO cart;
    private final List<AddressOption> addresses;
    private final List<ShippingOption> shippingMethods;
    private final AddressOption selectedAddress;
    private final ShippingOption selectedShipping;
    private final BigDecimal discountAmount;
    private final String appliedCouponCode;

    public CheckoutDTO(CartDTO cart, List<AddressOption> addresses, List<ShippingOption> shippingMethods,
                       Long addressId, Long shippingId, String couponCode, BigDecimal discountAmount) {
        this.cart = cart;
        this.addresses = List.copyOf(addresses);
        this.shippingMethods = List.copyOf(shippingMethods);
        this.selectedAddress = addressId == null
                ? this.addresses.stream().findFirst().orElse(null)
                : this.addresses.stream().filter(address -> address.getId() == addressId).findFirst().orElse(null);
        this.selectedShipping = shippingId == null
                ? this.shippingMethods.stream().findFirst().orElse(null)
                : this.shippingMethods.stream().filter(method -> method.getId() == shippingId).findFirst().orElse(null);
        this.appliedCouponCode = discountAmount == null ? null : couponCode;
        this.discountAmount = discountAmount == null ? BigDecimal.ZERO : discountAmount;
    }

    public BigDecimal getSubtotal() {
        return cart.getSubtotal();
    }

    public BigDecimal getShippingFee() {
        return selectedShipping == null ? null : selectedShipping.getBaseFee();
    }

    public BigDecimal getFinalTotal() {
        return selectedShipping == null ? null : getSubtotal().subtract(getDiscountAmount()).add(getShippingFee());
    }

    public boolean isCartReady() {
        return !cart.getLines().isEmpty() && cart.getLines().stream()
                .allMatch(line -> line.isSellable() && line.getAvailable() >= line.getQuantity());
    }

    @Getter
    @AllArgsConstructor
    public static final class AddressOption {
        private final long id;
        private final String receiverName;
        private final String receiverPhone;
        private final String street;
        private final String ward;
        private final String province;
    }

    @Getter
    @AllArgsConstructor
    public static final class ShippingOption {
        private final long id;
        private final String name;
        private final BigDecimal baseFee;
        private final int estimatedDays;
    }
}
