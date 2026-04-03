package com.wingbank.smeportal.dto;

import com.wingbank.smeportal.model.enums.BusinessType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class BusinessDtos {

    public record CreateBusinessRequest(
            @NotBlank String businessName,
            @NotNull BusinessType businessType,
            String contactInfo,
            Long ownerId
    ) {
    }

    public record UpdateBusinessRequest(
            @NotBlank String businessName,
            @NotNull BusinessType businessType,
            String contactInfo,
            Long ownerId
    ) {
    }

    public record BusinessResponse(
            Long id,
            String businessName,
            BusinessType businessType,
            String contactInfo,
            Long ownerId
    ) {
    }
}
