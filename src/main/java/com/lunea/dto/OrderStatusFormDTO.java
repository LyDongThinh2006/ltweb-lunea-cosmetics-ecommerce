package com.lunea.dto;

import com.lunea.entity.enums.EOrderStatus;
import com.lunea.util.ParamsUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class OrderStatusFormDTO {
    @NotNull(message = "Thiếu mã đơn hàng")
    @Positive(message = "Mã đơn hàng không hợp lệ")
    private final Long orderId;

    @NotNull(message = "Thiếu trạng thái tiếp theo")
    private final EOrderStatus nextStatus;

    public static OrderStatusFormDTO from(HttpServletRequest request) {
        return new OrderStatusFormDTO(ParamsUtil.longOrNull(request, "orderId"),
                ParamsUtil.enumOrNull(request, "nextStatus", EOrderStatus.class));
    }
}
