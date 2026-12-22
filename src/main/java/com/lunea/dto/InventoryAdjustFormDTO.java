package com.lunea.dto;

import com.lunea.util.ParamsUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class InventoryAdjustFormDTO {
    @NotNull(message = "Mã tồn kho không hợp lệ")
    private final Long id;

    @NotNull(message = "Thiếu phiên bản dữ liệu tồn kho")
    private final Long version;

    @NotNull(message = "Số lượng không được để trống")
    @Min(value = 0, message = "Số lượng tồn kho không được âm")
    private final Integer quantity;

    @NotNull(message = "Ngưỡng cảnh báo không được để trống")
    @Min(value = 0, message = "Ngưỡng cảnh báo không được âm")
    private final Integer minThreshold;

    @NotBlank(message = "Vui lòng nhập lý do điều chỉnh tồn kho")
    @Size(max = 255, message = "Lý do tối đa 255 ký tự")
    private final String reason;

    public static InventoryAdjustFormDTO from(HttpServletRequest req) {
        return new InventoryAdjustFormDTO(
                ParamsUtil.longOrNull(req, "id"),
                ParamsUtil.longOrNull(req, "version"),
                ParamsUtil.intOrNull(req, "quantity"),
                ParamsUtil.intOrNull(req, "minThreshold"),
                ParamsUtil.trimmed(req, "reason"));
    }
}
