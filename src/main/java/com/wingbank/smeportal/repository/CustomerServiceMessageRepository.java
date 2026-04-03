package com.wingbank.smeportal.repository;

import com.wingbank.smeportal.model.CustomerServiceMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerServiceMessageRepository extends JpaRepository<CustomerServiceMessage, Long> {

    List<CustomerServiceMessage> findByRequestIdOrderByCreatedAtAsc(Long requestId);
}
