package com.fpt.printhub_3d.dto.custom_prints;

import com.fpt.printhub_3d.dto.order.PricingBreakdownDTO;
import com.fpt.printhub_3d.dto.payment.PaymentEvidenceResponseDTO;
import com.fpt.printhub_3d.dto.review.CustomOrderReviewResponseDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Builder
@Schema(description = "Chi tiết đầy đủ đơn in custom kèm thông số cá nhân hóa và thanh toán")
public record CustomOrderDetailResponseDTO(
        UUID id,
        UUID buyerId,
        String buyerName,
        UUID processedById,
        String processedByName,
        String requirements,
        int quantity,
        String shippingAddress,
        String attachmentUrl,
        BigDecimal unitQuotedPrice,
        BigDecimal quotedPrice,
        String quoteNote,
        Instant quotedAt,
        java.util.UUID checkoutOrderId,
        String status,
        String rulerModel,
        String customName,
        String customStudentId,
        String color,
        String fontStyle,
        String paymentMethod,
        String paymentStatus,
        Instant createdAt,
        Instant updatedAt,
        java.util.List<String> allowedActions,
        java.util.List<com.fpt.printhub_3d.dto.order.BlockedActionDTO> blockedActions,
        BigDecimal subtotalAmount,
        BigDecimal shippingFee,
        BigDecimal discountAmount,
        BigDecimal shippingDiscountAmount,
        UUID appliedSubscriptionId,
        String appliedSubscriptionName,
        Boolean priorityProduction,
        String cancelReason,
        String cancelledByRole,
        Instant cancelledAt,
        Long quoteVersion,
        PricingBreakdownDTO pricingBreakdown,
        PaymentEvidenceResponseDTO paymentEvidence,
        Boolean canReview,
        Boolean canEditReview,
        CustomOrderReviewResponseDTO review,
        Integer estimatedRewardPoints,
        String rewardStatus,
        String requoteNote,
        Instant requoteRequestedAt,
        Integer requoteCount
) {}
