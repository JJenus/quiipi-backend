package com.quiipi.controller;

import com.quiipi.dto.ClientSummaryDto;
import com.quiipi.dto.DashboardSummaryResponse;
import com.quiipi.dto.ExpiringItemDto;
import com.quiipi.dto.ChartDataPoint;
import com.quiipi.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Endpoints for dashboard data and analytics")
public class DashboardController {
    
    private final DashboardService dashboardService;
    
    @GetMapping("/summary")
    @Operation(summary = "Get dashboard summary", description = "Returns all data needed for the main dashboard")
    public ResponseEntity<DashboardSummaryResponse> getDashboardSummary() {
        return ResponseEntity.ok(dashboardService.getDashboardSummary());
    }
    
    @GetMapping("/expiring-items")
    @Operation(summary = "Get expiring items", description = "Returns all items that are expiring soon")
    public ResponseEntity<List<ExpiringItemDto>> getExpiringItems() {
        return ResponseEntity.ok(dashboardService.getExpiringSubscriptions());
    }
    
    @GetMapping("/revenue-chart")
    @Operation(summary = "Get revenue chart data", description = "Returns revenue data for charts")
    public ResponseEntity<List<ChartDataPoint>> getRevenueChart() {
        return ResponseEntity.ok(dashboardService.getRevenueByMonth());
    }
    
    @GetMapping("/upcoming-deadlines")
    @Operation(summary = "Get upcoming deadlines", description = "Returns upcoming project deadlines")
    public ResponseEntity<List<ExpiringItemDto>> getUpcomingDeadlines() {
        return ResponseEntity.ok(dashboardService.getUpcomingDeadlines());
    }
    
    @GetMapping("/pending-balances")
    @Operation(summary = "Get pending balances", description = "Returns clients with pending balances")
    public ResponseEntity<List<ClientSummaryDto>> getPendingBalances() {
        return ResponseEntity.ok(dashboardService.getClientsWithPendingBalances());
    }
}