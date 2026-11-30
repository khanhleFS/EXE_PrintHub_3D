package com.fpt.printhub_3d.dto.review;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(description = "Kết quả cập nhật trạng thái công khai của đánh giá đơn in Custom 3D")
public record CustomReviewVisibilityResponseDTO(
        AdminCustomOrderReviewDTO review,
        long publicCount,
        int maxPublicLimit
) {
}
