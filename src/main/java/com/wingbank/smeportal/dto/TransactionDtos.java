package com.wingbank.smeportal.dto;

import com.wingbank.smeportal.model.enums.TransactionStatus;
import com.wingbank.smeportal.model.enums.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionDtos {

    public record CreateTransactionRequest(
            @NotNull Long businessId,
            @NotNull TransactionType type,
            @NotNull @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
            BigDecimal amount,
            @NotNull TransactionStatus status
    ) {
    }

    public record UpdateTransactionRequest(
            @NotNull TransactionType type,
            @NotNull @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
            @NotNull BigDecimal amount,
            @NotNull TransactionStatus status
    ) {
    }

    public record DeleteTransactionRequest(
            String reason
    ) {
    }

    public record DeleteTransactionResponse(
            Long id,
            String transactionCode,
            String message
    ) {
    }

    public record TransactionResponse(
            Long id,
            Long businessId,
            String businessName,
            String transactionCode,
            TransactionType type,
            BigDecimal amount,
            TransactionStatus status,
            LocalDateTime createdAt
    ) {
    }

    public record DashboardSummaryResponse(
            long totalTransactions,
            BigDecimal totalInflow,
            BigDecimal totalOutflow,
            Object recentActivity
    ) {
    }
}
