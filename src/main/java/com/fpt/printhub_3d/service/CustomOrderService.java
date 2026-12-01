package com.fpt.printhub_3d.service;

import com.fpt.printhub_3d.dto.custom_prints.*;
import com.fpt.printhub_3d.dto.order.RewardCompletionResponseDTO;
import com.fpt.printhub_3d.entity.User;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface CustomOrderService {
    CustomOrderResponseDTO createRequest(String requirements, MultipartFile file, User buyer);
    List<CustomOrderDetailResponseDTO> getMyCustomOrders(User user);
    List<CustomOrderDetailResponseDTO> getAllCustomOrders();
    CustomOrderDetailResponseDTO getCustomOrderDetail(UUID id, User currentUser);
    CustomOrderDetailResponseDTO getAdminCustomOrderDetail(UUID id);
    CustomOrderDetailResponseDTO createCustomOrder(User user, CustomOrderCreateRequestDTO request);
    void quoteCustomOrder(UUID id, CustomOrderQuoteRequestDTO request, User admin);
    void updateCustomOrderStatus(UUID id, CustomOrderStatusRequestDTO request, User user);
    CustomOrderDetailResponseDTO requestRequoteCustomOrder(UUID id, RequoteRequestDTO request, User user);
    RewardCompletionResponseDTO completeRewards(UUID customOrderId);
    CustomOrderFileDTO getCustomOrderFile(UUID id, User currentUser);
}
