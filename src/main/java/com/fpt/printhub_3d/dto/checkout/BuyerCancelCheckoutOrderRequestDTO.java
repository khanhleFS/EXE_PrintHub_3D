package com.fpt.printhub_3d.dto.checkout;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
@Schema(description = "Yêu cầu khách hàng từ chối báo giá hoặc tự hủy đơn CheckoutOrder")
public record BuyerCancelCheckoutOrderRequestDTO(
        @Size(max = 1000, message = "Lý do hủy đơn tối đa 1000 ký tự")
        @Schema(description = "Lý do từ chối báo giá / hủy đơn (tùy chọn)", example = "Giá báo vượt ngân sách dự kiến")
        String cancelReason
) {
}
