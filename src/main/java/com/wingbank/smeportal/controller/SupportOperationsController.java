package com.wingbank.smeportal.controller;

import com.wingbank.smeportal.dto.CustomerServiceDtos;
import com.wingbank.smeportal.service.CustomerServiceSupportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/support-ops")
@RequiredArgsConstructor
public class SupportOperationsController {

    private final CustomerServiceSupportService supportService;

    @GetMapping("/requests")
    public Page<CustomerServiceDtos.CustomerServiceRequestResponse> listAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return supportService.findAllRequests(page, size);
    }

    @GetMapping("/requests/assigned/{userId}")
    public Page<CustomerServiceDtos.CustomerServiceRequestResponse> listAssigned(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return supportService.findAssignedRequests(userId, page, size);
    }

    @GetMapping("/requests/unassigned")
    public Page<CustomerServiceDtos.CustomerServiceRequestResponse> listUnassigned(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return supportService.findUnassignedRequests(page, size);
    }

    @PatchMapping("/requests/{requestId}")
    public CustomerServiceDtos.CustomerServiceRequestResponse updateRequest(
            @PathVariable Long requestId,
            @Valid @RequestBody CustomerServiceDtos.UpdateSupportRequest request) {
        return supportService.updateSupport(requestId, request);
    }
}
