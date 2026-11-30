package com.fpt.printhub_3d.controller;

import com.fpt.printhub_3d.common.response.ApiResponse;
import com.fpt.printhub_3d.dto.review.AdminCustomOrderReviewDTO;
import com.fpt.printhub_3d.dto.review.AdminReviewSummaryDTO;
import com.fpt.printhub_3d.dto.review.CustomReviewVisibilityResponseDTO;
import com.fpt.printhub_3d.dto.review.ProductReviewResponseDTO;
import com.fpt.printhub_3d.dto.review.ReviewVisibilityRequestDTO;
import com.fpt.printhub_3d.dto.review.ReviewVisibilityResponseDTO;
import com.fpt.printhub_3d.service.CustomOrderReviewService;
import com.fpt.printhub_3d.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/reviews")
public class AdminReviewController {

    private final ReviewService reviewService;
    private final CustomOrderReviewService customOrderReviewService;

    @Operation(summary = "Get customer reviews (Admin)",
            security = @SecurityRequirement(name = "Bearer Authentication"))
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Page<ProductReviewResponseDTO>> getAdminReviews(
            @RequestParam(name = "rating", required = false) @Min(1) @Max(5) Short rating,
            @RequestParam(name = "isPublic", required = false) Boolean isPublic,
            @PageableDefault(size = 10) Pageable pageable) {
        return ApiResponse.<Page<ProductReviewResponseDTO>>builder()
                .code(200)
                .message("Lấy danh sách đánh giá khách hàng thành công")
                .result(reviewService.getAdminReviews(rating, isPublic, pageable))
                .build();
    }

    @Operation(summary = "Get custom order 3D print reviews (Admin)",
            security = @SecurityRequirement(name = "Bearer Authentication"))
    @GetMapping("/custom-orders")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Page<AdminCustomOrderReviewDTO>> getAdminCustomOrderReviews(
            @RequestParam(name = "rating", required = false) @Min(1) @Max(5) Short rating,
            @RequestParam(name = "isPublic", required = false) Boolean isPublic,
            @PageableDefault(size = 10) Pageable pageable) {
        return ApiResponse.<Page<AdminCustomOrderReviewDTO>>builder()
                .code(200)
                .message("Lấy danh sách đánh giá đơn in custom thành công")
                .result(customOrderReviewService.getAdminCustomOrderReviews(rating, isPublic, pageable))
                .build();
    }

    @Operation(summary = "Get admin custom order review visibility summary",
            security = @SecurityRequirement(name = "Bearer Authentication"))
    @GetMapping("/custom-orders/summary")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<AdminReviewSummaryDTO> getAdminCustomReviewSummary() {
        return ApiResponse.<AdminReviewSummaryDTO>builder()
                .code(200)
                .message("Lấy thống kê đánh giá đơn custom thành công")
                .result(customOrderReviewService.getAdminCustomReviewSummary())
                .build();
    }

    @Operation(summary = "Toggle custom order review public visibility (shared max 10)",
            security = @SecurityRequirement(name = "Bearer Authentication"))
    @PatchMapping("/custom-orders/{id}/visibility")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<CustomReviewVisibilityResponseDTO> updateCustomReviewVisibility(
            @PathVariable Long id,
            @Valid @RequestBody ReviewVisibilityRequestDTO request) {
        return ApiResponse.<CustomReviewVisibilityResponseDTO>builder()
                .code(200)
                .message(Boolean.TRUE.equals(request.isPublic())
                        ? "Đã bật công khai đánh giá đơn custom"
                        : "Đã ẩn đánh giá đơn custom khỏi trang chủ")
                .result(customOrderReviewService.updateCustomReviewVisibility(id, Boolean.TRUE.equals(request.isPublic())))
                .build();
    }

    @Operation(summary = "Get admin review visibility summary",
            security = @SecurityRequirement(name = "Bearer Authentication"))
    @GetMapping("/summary")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<AdminReviewSummaryDTO> getAdminReviewSummary() {
        return ApiResponse.<AdminReviewSummaryDTO>builder()
                .code(200)
                .message("Lấy thống kê đánh giá thành công")
                .result(reviewService.getAdminReviewSummary())
                .build();
    }

    @Operation(summary = "Toggle review public visibility (max 10)",
            security = @SecurityRequirement(name = "Bearer Authentication"))
    @PatchMapping("/{id}/visibility")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ReviewVisibilityResponseDTO> updateReviewVisibility(
            @PathVariable Long id,
            @Valid @RequestBody ReviewVisibilityRequestDTO request) {
        return ApiResponse.<ReviewVisibilityResponseDTO>builder()
                .code(200)
                .message(Boolean.TRUE.equals(request.isPublic())
                        ? "Đã bật công khai đánh giá"
                        : "Đã ẩn đánh giá khỏi trang chủ")
                .result(reviewService.updateReviewVisibility(id, Boolean.TRUE.equals(request.isPublic())))
                .build();
    }
}
