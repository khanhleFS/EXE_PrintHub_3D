package com.fpt.printhub_3d.dto.custom_prints;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

@Schema(description = "Yêu cầu báo giá lại từ phía khách hàng")
public record RequoteRequestDTO(
        @Size(max = 1000, message = "Ghi chú yêu cầu báo giá lại tối đa 1000 ký tự")
        @Schema(description = "Lý do / mong muốn điều chỉnh giá hoặc thông số từ khách hàng")
        String note
) {}
