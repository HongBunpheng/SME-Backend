package com.wingbank.smeportal.dto;

import com.wingbank.smeportal.model.enums.ExportFormat;
import com.wingbank.smeportal.model.enums.ReportType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.AssertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ReportDtos {

    public record CreateReportRequest(
            @NotNull Long businessId,
            @NotNull ReportType reportType,
            @NotNull LocalDate startDate,
            @NotNull LocalDate endDate,
            @NotNull ExportFormat exportFormat,
            @NotNull Long createdBy
    ) {
        @AssertTrue(message = "End date must be on or after start date")
        public boolean isValidDateRange() {
            if (startDate == null || endDate == null) {
                return true;
            }
            return !endDate.isBefore(startDate);
        }
    }

    public record ReportResponse(
            Long id,
            Long businessId,
            String businessName,
            ReportType reportType,
            LocalDate startDate,
            LocalDate endDate,
            ExportFormat exportFormat,
            Long createdBy,
            LocalDateTime createdAt
    ) {
    }
}
