package com.lunea.dto;

import com.lunea.entity.enums.EPaymentMethod;
import com.lunea.util.ParamsUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.util.Locale;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class CheckoutFormDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String COUPON_CODE_PATTERN = "[A-Z0-9]{4,30}";

    @NotBlank(message = "Thiếu mã đặt hàng")
    @Size(max = 30, message = "Mã đặt hàng không hợp lệ")
    private final String checkoutToken;

    @NotNull(message = "Vui lòng chọn địa chỉ")
    @Positive(message = "Địa chỉ không hợp lệ")
    private final Long addressId;

    @NotNull(message = "Vui lòng chọn phương thức vận chuyển")
    @Positive(message = "Phương thức vận chuyển không hợp lệ")
    private final Long shippingMethodId;

    @NotNull(message = "Vui lòng chọn phương thức thanh toán")
    private final EPaymentMethod paymentMethod;

    @Pattern(regexp = COUPON_CODE_PATTERN, message = "Mã giảm giá phải có 4–30 chữ cái hoặc chữ số")
    private final String couponCode;

    @Size(max = 500, message = "Ghi chú tối đa 500 ký tự")
    private final String note;

    public static CheckoutFormDTO from(HttpServletRequest request) {
        return new CheckoutFormDTO(
                ParamsUtil.trimmed(request, "checkoutToken"),
                ParamsUtil.longOrNull(request, "addressId"),
                ParamsUtil.longOrNull(request, "shippingMethodId"),
                ParamsUtil.enumOrNull(request, "paymentMethod", EPaymentMethod.class),
                couponCodeFrom(request),
                request.getParameter("note"));
    }

    public static String couponCodeFrom(HttpServletRequest request) {
        String coupon = ParamsUtil.trimmed(request, "couponCode");
        return coupon.isEmpty() ? null : coupon.toUpperCase(Locale.ROOT);
    }
}
