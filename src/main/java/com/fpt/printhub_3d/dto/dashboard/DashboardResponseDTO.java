package com.fpt.printhub_3d.dto.dashboard;

import com.fpt.printhub_3d.dto.finance.FinancialReportDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

@Builder
@Schema(description = "Số liệu tổng quan dashboard")
public record DashboardResponseDTO(
        int orderCount,
        long completedCount,
        long completedMarketplaceCount,
        long completedCustomCount,
        BigDecimal paidAmount,
        int customCount,
        int customRequestedCount,
        int customQuotedCount,
        int customInProductionCount,
        BigDecimal totalRevenue,
        int activePrintingOrders,
        int pendingDisputesCount,
        long totalUsersCount,
        List<RecentPrintJobDTO> recentJobs,
        FinancialReportDTO financialSummary
) {
    @Builder
    public record RecentPrintJobDTO(
            String id,
            String item,
            String factory,
            String status,
            String type,
            BigDecimal price
    ) {}
}
