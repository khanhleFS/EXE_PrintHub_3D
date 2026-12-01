package com.fpt.printhub_3d.service.impl;

import com.fpt.printhub_3d.dto.custom_prints.CustomOrderDetailResponseDTO;
import com.fpt.printhub_3d.dto.dashboard.DashboardResponseDTO;
import com.fpt.printhub_3d.dto.finance.FinancialReportPeriod;
import com.fpt.printhub_3d.dto.order.OrderResponseDTO;
import com.fpt.printhub_3d.entity.User;
import com.fpt.printhub_3d.repository.DisputeRepository;
import com.fpt.printhub_3d.repository.UserRepository;
import com.fpt.printhub_3d.service.CustomOrderService;
import com.fpt.printhub_3d.service.DashboardService;
import com.fpt.printhub_3d.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static com.fpt.printhub_3d.service.PaymentEvidenceService.ZERO_AMOUNT_PROMO;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final OrderService orderService;
    private final CustomOrderService customOrderService;
    private final DisputeRepository disputeRepository;
    private final UserRepository userRepository;
    private final FinancialReportingService financialReporting;

    @Override
    public DashboardResponseDTO getDashboard(User user, boolean all, FinancialReportPeriod period) {
        List<OrderResponseDTO> orders = all ? orderService.getAllOrders() : orderService.getMyOrders(user.getId());
        List<CustomOrderDetailResponseDTO> customOrders = all ? customOrderService.getAllCustomOrders() : customOrderService.getMyCustomOrders(user);

        BigDecimal paid = BigDecimal.ZERO;
        long completedMarketplace = 0;
        long completedCustom = 0;
        int activePrinting = 0;
        List<DashboardResponseDTO.RecentPrintJobDTO> recentJobs = new ArrayList<>();

        for (OrderResponseDTO o : orders) {
            if (!all && ("SUCCESS".equals(o.paymentStatus()) || "PAID".equals(o.status()) || "COMPLETED".equals(o.status()))) {
                paid = paid.add(o.totalAmount() != null ? o.totalAmount() : BigDecimal.ZERO);
            }
            if ("COMPLETED".equals(o.status())) {
                completedMarketplace++;
            }
            if ("PREPARING".equals(o.status()) || "PRINTING".equals(o.status())) {
                activePrinting++;
            }

            if (recentJobs.size() < 6 && ("PREPARING".equals(o.status()) || "PRINTING".equals(o.status()) || "PAID".equals(o.status()))) {
                String firstItem = (o.items() != null && !o.items().isEmpty()) ? o.items().get(0).productTitle() : "Đơn hàng gia công 3D";
                recentJobs.add(DashboardResponseDTO.RecentPrintJobDTO.builder()
                        .id(o.id() != null ? o.id().toString().substring(0, 8) : "ORD")
                        .item(firstItem)
                        .factory("Xưởng In PrintHub Trung Tâm")
                        .status("PRINTING".equals(o.status()) ? "Đang in 3D" : "PREPARING".equals(o.status()) ? "Chuẩn bị phôi" : "Đã thanh toán")
                        .type("MARKETPLACE")
                        .price(o.totalAmount())
                        .build());
            }
        }

        int customRequested = 0;
        int customQuoted = 0;
        int customInProduction = 0;

        for (CustomOrderDetailResponseDTO c : customOrders) {
            String st = c.status();
            if ("REQUESTED".equals(st) || "PENDING".equals(st)) {
                customRequested++;
            } else if ("QUOTED".equals(st)) {
                customQuoted++;
            } else if ("ACCEPTED".equals(st) || "PAID".equals(st) || "PREPARING".equals(st) || "PRINTING".equals(st) || "SHIPPING".equals(st)) {
                customInProduction++;
            }

            boolean zeroAmountPromo = c.paymentEvidence() != null && ZERO_AMOUNT_PROMO.equals(c.paymentEvidence().status());
            if (!all && !zeroAmountPromo && ("PAID".equals(st) || "COMPLETED".equals(st))) {
                if (c.quotedPrice() != null) {
                    paid = paid.add(c.quotedPrice());
                }
            }
            if ("COMPLETED".equals(st)) {
                completedCustom++;
            }
            if ("PREPARING".equals(st) || "PRINTING".equals(st)) {
                activePrinting++;
            }

            if (recentJobs.size() < 6 && ("PREPARING".equals(st) || "PRINTING".equals(st) || "PAID".equals(st) || "ACCEPTED".equals(st))) {
                String itemDesc = (c.rulerModel() != null && !c.rulerModel().isBlank()) ? c.rulerModel() : "Thước 3D Custom";
                if (c.customName() != null && !c.customName().isBlank()) {
                    itemDesc += " (Khắc tên: " + c.customName() + ")";
                }
                recentJobs.add(DashboardResponseDTO.RecentPrintJobDTO.builder()
                        .id(c.id() != null ? c.id().toString().substring(0, 8) : "CUS")
                        .item(itemDesc)
                        .factory("Xưởng Chế Tác Thước Sinh Viên")
                        .status("PRINTING".equals(st) ? "Đang in 3D" : "PREPARING".equals(st) ? "Chuẩn bị phôi & file" : "Chờ in")
                        .type("CUSTOM")
                        .price(c.quotedPrice())
                        .build());
            }
        }

        int pendingDisputes = (int) disputeRepository.countByStatusIn(List.of("OPEN", "PENDING"));
        long totalUsers = userRepository.count();
        var financialSummary = all ? financialReporting.summarize(period) : null;
        BigDecimal paidAmount = financialSummary != null ? financialSummary.totalCashVnd() : paid;

        long completed = completedMarketplace + completedCustom;

        return DashboardResponseDTO.builder()
                .orderCount(orders.size() + customOrders.size())
                .completedCount(completed)
                .completedMarketplaceCount(completedMarketplace)
                .completedCustomCount(completedCustom)
                .paidAmount(paidAmount)
                .customCount(customOrders.size())
                .customRequestedCount(customRequested)
                .customQuotedCount(customQuoted)
                .customInProductionCount(customInProduction)
                .totalRevenue(paidAmount)
                .activePrintingOrders(activePrinting)
                .pendingDisputesCount(pendingDisputes)
                .totalUsersCount(totalUsers)
                .recentJobs(recentJobs)
                .financialSummary(financialSummary)
                .build();
    }
}
