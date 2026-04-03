package com.wingbank.smeportal.repository;

import com.wingbank.smeportal.model.Transaction;
import com.wingbank.smeportal.model.enums.TransactionStatus;
import com.wingbank.smeportal.model.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Page<Transaction> findByBusinessId(Long businessId, Pageable pageable);

    Page<Transaction> findAllByOrderByCreatedAtDesc(Pageable pageable);

    java.util.Optional<Transaction> findByIdAndBusinessId(Long id, Long businessId);

    Page<Transaction> findByBusinessIdAndTypeAndStatusAndCreatedAtBetween(
            Long businessId,
            TransactionType type,
            TransactionStatus status,
            LocalDateTime start,
            LocalDateTime end,
            Pageable pageable
    );

    List<Transaction> findTop10ByBusinessIdOrderByCreatedAtDesc(Long businessId);

    List<Transaction> findTop10ByOrderByCreatedAtDesc();
}
