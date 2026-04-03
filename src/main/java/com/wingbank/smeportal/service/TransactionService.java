package com.wingbank.smeportal.service;

import com.wingbank.smeportal.dto.TransactionDtos;
import com.wingbank.smeportal.exception.ResourceNotFoundException;
import com.wingbank.smeportal.model.Transaction;
import com.wingbank.smeportal.model.enums.TransactionType;
import com.wingbank.smeportal.repository.BusinessRepository;
import com.wingbank.smeportal.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final BusinessRepository businessRepository;
    private final NotificationService notificationService;
    private final AccessScopeService accessScopeService;

    @Transactional
    public TransactionDtos.TransactionResponse create(TransactionDtos.CreateTransactionRequest request) {
        accessScopeService.assertCanAccessBusiness(request.businessId());
        Transaction transaction = new Transaction();
        var business = businessRepository.findById(request.businessId())
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));
        transaction.setBusiness(business);
        transaction.setTransactionCode("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        transaction.setType(request.type());
        transaction.setAmount(request.amount());
        transaction.setStatus(request.status());
        Transaction savedTransaction = transactionRepository.save(transaction);
        notificationService.notifyBusinessUsers(
                business,
                "TRANSACTION_CREATED",
                "New transaction recorded",
                savedTransaction.getTransactionCode() + " was added as " + savedTransaction.getType().name().replace('_', ' ').toLowerCase() + ".",
                "/transactions"
        );
        return toResponse(savedTransaction);
    }

    @Transactional
    public TransactionDtos.TransactionResponse update(Long transactionId, TransactionDtos.UpdateTransactionRequest request) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
        accessScopeService.assertCanAccessBusiness(transaction.getBusiness().getId());

        transaction.setType(request.type());
        transaction.setAmount(request.amount());
        transaction.setStatus(request.status());
        Transaction savedTransaction = transactionRepository.save(transaction);
        notificationService.notifyBusinessUsers(
                savedTransaction.getBusiness(),
                "TRANSACTION_UPDATED",
                "Transaction updated",
                savedTransaction.getTransactionCode() + " was updated to " + savedTransaction.getStatus().name().toLowerCase() + ".",
                "/transactions"
        );
        return toResponse(savedTransaction);
    }

    @Transactional
    public TransactionDtos.DeleteTransactionResponse delete(Long transactionId, TransactionDtos.DeleteTransactionRequest request) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
        accessScopeService.assertCanAccessBusiness(transaction.getBusiness().getId());

        String transactionCode = transaction.getTransactionCode();
        var business = transaction.getBusiness();
        transactionRepository.delete(transaction);
        notificationService.notifyBusinessUsers(
                business,
                "TRANSACTION_DELETED",
                "Transaction removed",
                transactionCode + " was removed from the portal" + (request.reason() == null || request.reason().isBlank() ? "." : ": " + request.reason()),
                "/transactions"
        );
        return new TransactionDtos.DeleteTransactionResponse(transactionId, transactionCode, "Transaction deleted successfully");
    }

    @Transactional(readOnly = true)
    public Page<TransactionDtos.TransactionResponse> findByBusiness(Long businessId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Long accessibleBusinessId = accessScopeService.resolveAccessibleBusinessId(businessId);
        if (accessibleBusinessId == null) {
            return transactionRepository.findAllByOrderByCreatedAtDesc(pageable).map(this::toResponse);
        }
        return transactionRepository.findByBusinessId(accessibleBusinessId, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public TransactionDtos.DashboardSummaryResponse getDashboardSummary(Long businessId) {
        Long accessibleBusinessId = accessScopeService.resolveAccessibleBusinessId(businessId);
        List<Transaction> transactions = accessibleBusinessId == null
                ? transactionRepository.findAll()
                : transactionRepository.findByBusinessId(accessibleBusinessId, Pageable.unpaged()).getContent();
        BigDecimal inflow = transactions.stream()
                .filter(tx -> tx.getStatus() == com.wingbank.smeportal.model.enums.TransactionStatus.COMPLETED)
                .filter(tx -> tx.getType() == TransactionType.DEPOSIT || tx.getType() == TransactionType.PAYMENT_COLLECTION)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal outflow = transactions.stream()
                .filter(tx -> tx.getStatus() == com.wingbank.smeportal.model.enums.TransactionStatus.COMPLETED)
                .filter(tx -> tx.getType() == TransactionType.WITHDRAWAL || tx.getType() == TransactionType.PAYROLL
                        || tx.getType() == TransactionType.REFUND || tx.getType() == TransactionType.TRANSFER)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        List<TransactionDtos.TransactionResponse> recent = (accessibleBusinessId == null
                ? transactionRepository.findTop10ByOrderByCreatedAtDesc()
                : transactionRepository.findTop10ByBusinessIdOrderByCreatedAtDesc(accessibleBusinessId))
                .stream().map(this::toResponse).toList();
        return new TransactionDtos.DashboardSummaryResponse(transactions.size(), inflow, outflow, recent);
    }

    @Transactional(readOnly = true)
    public Page<TransactionDtos.TransactionResponse> filter(Long businessId, String type, String status,
                                                            LocalDateTime start, LocalDateTime end, int page, int size) {
        if (type == null || status == null || start == null || end == null) {
            return findByBusiness(businessId, page, size);
        }
        Long accessibleBusinessId = accessScopeService.resolveAccessibleBusinessId(businessId);
        if (accessibleBusinessId == null) {
            return findByBusiness(null, page, size);
        }
        Pageable pageable = PageRequest.of(page, size);
        return transactionRepository.findByBusinessIdAndTypeAndStatusAndCreatedAtBetween(
                accessibleBusinessId,
                Enum.valueOf(com.wingbank.smeportal.model.enums.TransactionType.class, type),
                Enum.valueOf(com.wingbank.smeportal.model.enums.TransactionStatus.class, status),
                start,
                end,
                pageable
        ).map(this::toResponse);
    }

    private TransactionDtos.TransactionResponse toResponse(Transaction transaction) {
        return new TransactionDtos.TransactionResponse(
                transaction.getId(),
                transaction.getBusiness().getId(),
                transaction.getBusiness().getBusinessName(),
                transaction.getTransactionCode(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getStatus(),
                transaction.getCreatedAt()
        );
    }
}
