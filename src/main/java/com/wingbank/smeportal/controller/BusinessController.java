package com.wingbank.smeportal.controller;

import com.wingbank.smeportal.dto.BusinessDtos;
import com.wingbank.smeportal.service.BusinessService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/businesses")
@RequiredArgsConstructor
public class BusinessController {

    private final BusinessService businessService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BusinessDtos.BusinessResponse create(@Valid @RequestBody BusinessDtos.CreateBusinessRequest request) {
        return businessService.create(request);
    }

    @GetMapping
    public List<BusinessDtos.BusinessResponse> list() {
        return businessService.findAll();
    }

    @PatchMapping("/{businessId}")
    public BusinessDtos.BusinessResponse update(@PathVariable Long businessId,
                                                @Valid @RequestBody BusinessDtos.UpdateBusinessRequest request) {
        return businessService.update(businessId, request);
    }
}
