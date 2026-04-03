package com.wingbank.smeportal.controller;

import com.wingbank.smeportal.dto.TransactionDtos;
import com.wingbank.smeportal.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionDtos.TransactionResponse create(@Valid @RequestBody TransactionDtos.CreateTransactionRequest request) {
        return transactionService.create(request);
    }

    @PatchMapping("/{transactionId}")
    public TransactionDtos.TransactionResponse update(@PathVariable Long transactionId,
                                                      @Valid @RequestBody TransactionDtos.UpdateTransactionRequest request) {
        return transactionService.update(transactionId, request);
    }

    @DeleteMapping("/{transactionId}")
    public TransactionDtos.DeleteTransactionResponse delete(@PathVariable Long transactionId,
                                                            @RequestBody(required = false) TransactionDtos.DeleteTransactionRequest request) {
        return transactionService.delete(
                transactionId,
                request != null ? request : new TransactionDtos.DeleteTransactionRequest(null)
        );
    }

    @GetMapping("/business/{businessId}")
    public Page<TransactionDtos.TransactionResponse> list(
            @PathVariable Long businessId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end
    ) {
        return transactionService.filter(businessId, type, status, start, end, page, size);
    }

    @GetMapping
    public Page<TransactionDtos.TransactionResponse> listAllAccessible(
            @RequestParam(required = false) Long businessId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end
    ) {
        return transactionService.filter(businessId, type, status, start, end, page, size);
    }
}
