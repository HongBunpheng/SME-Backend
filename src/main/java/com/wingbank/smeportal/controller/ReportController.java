package com.wingbank.smeportal.controller;

import com.wingbank.smeportal.dto.ReportDtos;
import com.wingbank.smeportal.service.ReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReportDtos.ReportResponse create(@Valid @RequestBody ReportDtos.CreateReportRequest request) {
        return reportService.create(request);
    }

    @GetMapping("/business/{businessId}")
    public List<ReportDtos.ReportResponse> list(@PathVariable Long businessId) {
        return reportService.findByBusiness(businessId);
    }

    @GetMapping
    public List<ReportDtos.ReportResponse> listAllAccessible(@RequestParam(required = false) Long businessId) {
        return reportService.findByBusiness(businessId);
    }
}
