package com.wingbank.smeportal.controller;

import com.wingbank.smeportal.dto.TransactionDtos;
import com.wingbank.smeportal.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final TransactionService transactionService;

    @GetMapping("/{businessId}/summary")
    public TransactionDtos.DashboardSummaryResponse summary(@PathVariable Long businessId) {
        return transactionService.getDashboardSummary(businessId);
    }

    @GetMapping("/summary")
    public TransactionDtos.DashboardSummaryResponse summaryAllAccessible(@RequestParam(required = false) Long businessId) {
        return transactionService.getDashboardSummary(businessId);
    }
}
