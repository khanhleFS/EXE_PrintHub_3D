package com.fpt.printhub_3d.controller.api;

import com.fpt.printhub_3d.common.response.ApiResponse;
import com.fpt.printhub_3d.dto.custom_prints.*;
import com.fpt.printhub_3d.dto.order.RewardCompletionResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Custom Order Workflow APIs", description = "APIs for custom 3D printing quotation and progress tracking")
public interface CustomOrderAPI {

    @Operation(
            summary = "Get user's custom print requests",
            description = "Lấy danh sách các yêu cầu in tùy chỉnh của người dùng hiện tại.",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    @GetMapping("/api/custom-orders")
    ResponseEntity<ApiResponse<List<CustomOrderDetailResponseDTO>>> getMyCustomOrders();

    @Operation(
            summary = "Get all custom print requests (Admin)",
            description = "Quản trị viên xem toàn bộ yêu cầu in tùy chỉnh.",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    @GetMapping("/api/admin/custom-orders")
    ResponseEntity<ApiResponse<List<CustomOrderDetailResponseDTO>>> getAllCustomOrders();

    @Operation(
            summary = "Get custom print request detail by ID",
            description = "Lấy chi tiết 1 yêu cầu in tùy chỉnh theo ID (chủ sở hữu hoặc Admin).",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    @GetMapping("/api/custom-orders/{id}")
    ResponseEntity<ApiResponse<CustomOrderDetailResponseDTO>> getCustomOrderDetail(@PathVariable UUID id);

    @Operation(
            summary = "Get custom print request detail by ID (Admin)",
            description = "Quản trị viên xem chi tiết 1 yêu cầu in tùy chỉnh theo ID.",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    @GetMapping("/api/admin/custom-orders/{id}")
    ResponseEntity<ApiResponse<CustomOrderDetailResponseDTO>> getAdminCustomOrderDetail(@PathVariable UUID id);

    @Operation(
            summary = "Create custom print request",
            description = "Người dùng gửi yêu cầu in 3D kèm thông số từ tệp đã upload.",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    @PostMapping("/api/custom-orders")
    ResponseEntity<ApiResponse<CustomOrderDetailResponseDTO>> createCustomOrder(
            @Valid @RequestBody CustomOrderCreateRequestDTO request);

    @Operation(
            summary = "Quote custom order (Admin)",
            description = "Báo giá cho yêu cầu in 3D.",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    @PutMapping("/api/admin/custom-orders/{id}/quote")
    ResponseEntity<ApiResponse<Void>> quoteCustomOrder(
            @PathVariable UUID id,
            @Valid @RequestBody CustomOrderQuoteRequestDTO request);

    @Operation(
            summary = "Update custom order status",
            description = "Cập nhật trạng thái yêu cầu in (chấp nhận báo giá, hủy, in, giao hàng).",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    @PutMapping({"/api/custom-orders/{id}/status", "/api/admin/custom-orders/{id}/status", "/api/admin/custom-orders/{id}/transitions"})
    ResponseEntity<ApiResponse<Void>> updateCustomOrderStatus(
            @PathVariable UUID id,
            @Valid @RequestBody CustomOrderStatusRequestDTO request);

    @Operation(
            summary = "Xác nhận và cộng điểm thưởng cho yêu cầu in 3D đã hoàn thành",
            description = "Chỉ áp dụng khi yêu cầu in ở trạng thái COMPLETED và đã thanh toán đủ",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    @PostMapping("/api/custom-orders/{id}/complete-rewards")
    ResponseEntity<ApiResponse<RewardCompletionResponseDTO>> completeRewards(@PathVariable UUID id);

    @Operation(
            summary = "Request re-quote on standalone custom order (Buyer)",
            description = "Khách hàng yêu cầu xưởng báo giá lại đơn custom lẻ kèm ghi chú mong muốn mà không hủy đơn.",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    @PostMapping("/api/custom-orders/{id}/requote")
    ResponseEntity<ApiResponse<CustomOrderDetailResponseDTO>> requestRequoteCustomOrder(
            @PathVariable UUID id,
            @Valid @RequestBody RequoteRequestDTO request);

    @Operation(
            summary = "Download 3D model file for custom order",
            description = "Tải tệp thiết kế 3D gốc với tên tệp và phần mở rộng chuẩn xác.",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    @GetMapping({"/api/custom-orders/{id}/file", "/api/admin/custom-orders/{id}/file"})
    ResponseEntity<byte[]> downloadCustomOrderFile(@PathVariable UUID id);
}
