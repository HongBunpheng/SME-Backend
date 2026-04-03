package com.wingbank.smeportal.controller;

import com.wingbank.smeportal.dto.CustomerServiceDtos;
import com.wingbank.smeportal.service.CustomerServiceSupportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer-service")
@RequiredArgsConstructor
public class CustomerServiceController {

    private final CustomerServiceSupportService supportService;

    @PostMapping("/requests")
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerServiceDtos.CustomerServiceRequestResponse createRequest(
            @Valid @RequestBody CustomerServiceDtos.CreateRequest request) {
        return supportService.createRequest(request);
    }

    @GetMapping("/requests/business/{businessId}")
    public Page<CustomerServiceDtos.CustomerServiceRequestResponse> list(
            @PathVariable Long businessId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return supportService.findBusinessRequests(businessId, page, size);
    }

    @PostMapping("/requests/{requestId}/messages")
    public CustomerServiceDtos.CustomerServiceRequestResponse addMessage(
            @PathVariable Long requestId,
            @Valid @RequestBody CustomerServiceDtos.AddMessageRequest request) {
        return supportService.addMessage(requestId, request);
    }

    @PatchMapping("/requests/{requestId}")
    public CustomerServiceDtos.CustomerServiceRequestResponse manageRequest(
            @PathVariable Long requestId,
            @Valid @RequestBody CustomerServiceDtos.UpdateSupportRequest request) {
        return supportService.manageBusinessCase(requestId, request);
    }
}
