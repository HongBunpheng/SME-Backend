package com.wingbank.smeportal.dto;

import com.wingbank.smeportal.model.enums.PriorityLevel;
import com.wingbank.smeportal.model.enums.ServiceCategory;
import com.wingbank.smeportal.model.enums.ServiceModule;
import com.wingbank.smeportal.model.enums.ServiceStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public class CustomerServiceDtos {

    public record CreateRequest(
            @NotNull Long businessId,
            @NotNull Long userId,
            @NotNull ServiceCategory category,
            @NotNull ServiceModule sourceModule,
            @NotBlank @Size(max = 150) String subject,
            @NotBlank @Size(min = 10, max = 2000) String description,
            @Size(max = 120) String referenceCode,
            PriorityLevel priority
    ) {
    }

    public record AddMessageRequest(
            @NotNull Long senderId,
            @NotBlank @Size(min = 2, max = 2000) String message,
            String attachment
    ) {
    }

    public record UpdateSupportRequest(
            Long actingUserId,
            ServiceStatus status,
            PriorityLevel priority,
            Long assignedTo,
            Boolean clearAssignment
    ) {
    }

    public record CustomerServiceMessageResponse(
            Long id,
            Long senderId,
            String senderName,
            String senderRole,
            String message,
            String attachment,
            LocalDateTime createdAt
    ) {
    }

    public record CustomerServiceRequestResponse(
            Long id,
            Long businessId,
            Long userId,
            String businessName,
            String userName,
            ServiceCategory category,
            ServiceModule sourceModule,
            String referenceCode,
            String subject,
            String description,
            ServiceStatus status,
            PriorityLevel priority,
            Long assignedTo,
            String assignedToName,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            List<CustomerServiceMessageResponse> messages
    ) {
    }
}
