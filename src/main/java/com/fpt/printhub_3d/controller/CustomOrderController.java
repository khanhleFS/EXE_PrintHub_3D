package com.fpt.printhub_3d.controller;

import com.fpt.printhub_3d.common.response.ApiResponse;
import com.fpt.printhub_3d.common.util.SecurityUtils;
import com.fpt.printhub_3d.controller.api.CustomOrderAPI;
import com.fpt.printhub_3d.dto.custom_prints.*;
import com.fpt.printhub_3d.dto.order.RewardCompletionResponseDTO;
import com.fpt.printhub_3d.entity.User;
import com.fpt.printhub_3d.service.CustomOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequiredArgsConstructor
@CrossOrigin("*")
public class CustomOrderController implements CustomOrderAPI {

    private final CustomOrderService customOrderService;

    @Override
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<CustomOrderDetailResponseDTO>>> getMyCustomOrders() {
        User user = SecurityUtils.getCurrentUser();
        List<CustomOrderDetailResponseDTO> result = customOrderService.getMyCustomOrders(user);
        return ResponseEntity.ok(ApiResponse.<List<CustomOrderDetailResponseDTO>>builder()
                .code(200)
                .message("Lấy danh sách yêu cầu in thành công")
                .result(result)
                .build());
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<CustomOrderDetailResponseDTO>>> getAllCustomOrders() {
        List<CustomOrderDetailResponseDTO> result = customOrderService.getAllCustomOrders();
        return ResponseEntity.ok(ApiResponse.<List<CustomOrderDetailResponseDTO>>builder()
                .code(200)
                .message("Lấy toàn bộ yêu cầu in thành công")
                .result(result)
                .build());
    }

    @Override
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CustomOrderDetailResponseDTO>> getCustomOrderDetail(UUID id) {
        User currentUser = SecurityUtils.getCurrentUser();
        CustomOrderDetailResponseDTO result = customOrderService.getCustomOrderDetail(id, currentUser);
        return ResponseEntity.ok(ApiResponse.<CustomOrderDetailResponseDTO>builder()
                .code(200)
                .message("Lấy chi tiết yêu cầu in thành công")
                .result(result)
                .build());
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CustomOrderDetailResponseDTO>> getAdminCustomOrderDetail(UUID id) {
        CustomOrderDetailResponseDTO result = customOrderService.getAdminCustomOrderDetail(id);
        return ResponseEntity.ok(ApiResponse.<CustomOrderDetailResponseDTO>builder()
                .code(200)
                .message("Lấy chi tiết yêu cầu in thành công")
                .result(result)
                .build());
    }

    @Override
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CustomOrderDetailResponseDTO>> createCustomOrder(CustomOrderCreateRequestDTO request) {
        User user = SecurityUtils.getCurrentUser();
        CustomOrderDetailResponseDTO result = customOrderService.createCustomOrder(user, request);
        return ResponseEntity.ok(ApiResponse.<CustomOrderDetailResponseDTO>builder()
                .code(200)
                .message("Tạo yêu cầu in thành công")
                .result(result)
                .build());
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> quoteCustomOrder(UUID id, CustomOrderQuoteRequestDTO request) {
        User admin = SecurityUtils.getCurrentUser();
        customOrderService.quoteCustomOrder(id, request, admin);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .code(200)
                .message("Gửi báo giá thành công")
                .build());
    }

    @Override
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> updateCustomOrderStatus(UUID id, CustomOrderStatusRequestDTO request) {
        User user = SecurityUtils.getCurrentUser();
        customOrderService.updateCustomOrderStatus(id, request, user);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .code(200)
                .message("Cập nhật trạng thái thành công")
                .build());
    }

    @Override
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CustomOrderDetailResponseDTO>> requestRequoteCustomOrder(
            UUID id,
            RequoteRequestDTO request
    ) {
        User user = SecurityUtils.getCurrentUser();
        CustomOrderDetailResponseDTO result = customOrderService.requestRequoteCustomOrder(id, request, user);
        return ResponseEntity.ok(ApiResponse.<CustomOrderDetailResponseDTO>builder()
                .code(200)
                .message("Đã gửi yêu cầu báo giá lại tới xưởng")
                .result(result)
                .build());
    }

    @Override
    @PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
    public ResponseEntity<ApiResponse<RewardCompletionResponseDTO>> completeRewards(UUID id) {
        RewardCompletionResponseDTO result = customOrderService.completeRewards(id);
        return ResponseEntity.ok(ApiResponse.<RewardCompletionResponseDTO>builder()
                .code(200)
                .message("Cộng điểm thưởng cho yêu cầu in 3D thành công")
                .result(result)
                .build());
    }

    @Override
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @GetMapping({"/api/custom-orders/{id}/file", "/api/admin/custom-orders/{id}/file"})
    public ResponseEntity<byte[]> downloadCustomOrderFile(@PathVariable UUID id) {
        User user = SecurityUtils.getCurrentUser();
        CustomOrderFileDTO fileDTO = customOrderService.getCustomOrderFile(id, user);

        String encodedFilename = URLEncoder.encode(fileDTO.filename(), StandardCharsets.UTF_8).replace("+", "%20");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileDTO.filename() + "\"; filename*=UTF-8''" + encodedFilename)
                .contentType(MediaType.parseMediaType(fileDTO.contentType()))
                .contentLength(fileDTO.data().length)
                .body(fileDTO.data());
    }
}
