package com.lunea.dto;

import com.lunea.util.ParamsUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReviewFormDTO(
    @NotNull(message = "Thiếu thông tin sản phẩm cần đánh giá")
    Long productId,

    @NotNull(message = "Vui lòng chọn điểm đánh giá từ 1 đến 5 sao")
    @Min(value = 1, message = "Điểm đánh giá phải từ 1 đến 5 sao")
    @Max(value = 5, message = "Điểm đánh giá phải từ 1 đến 5 sao")
    Integer rating,

    @Size(max = 2000, message = "Bình luận tối đa 2000 ký tự")
    String comment
) {
    public static ReviewFormDTO from(HttpServletRequest req) {
        return new ReviewFormDTO(
            ParamsUtil.longOrNull(req, "productId"),
            ParamsUtil.intOrNull(req, "rating"),
            ParamsUtil.trimmed(req, "comment")
        );
    }
}
