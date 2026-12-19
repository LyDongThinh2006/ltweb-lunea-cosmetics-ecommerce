package com.lunea.dto;

import com.lunea.util.ParamsUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class CartItemFormDTO {
    @NotNull(message = "Thiếu biến thể sản phẩm")
    @Positive(message = "Biến thể không hợp lệ")
    private final Long variantId;

    @NotNull(message = "Vui lòng nhập số lượng")
    @Min(value = 1, message = "Số lượng tối thiểu là 1")
    @Max(value = 99, message = "Số lượng tối đa là 99")
    private final Integer quantity;

    public static CartItemFormDTO from(HttpServletRequest request) {
        return new CartItemFormDTO(
                ParamsUtil.longOrNull(request, "variantId"),
                ParamsUtil.intOrNull(request, "quantity"));
    }
}
