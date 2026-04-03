package com.wingbank.smeportal.repository;

import com.wingbank.smeportal.model.CustomerServiceRequest;
import com.wingbank.smeportal.model.enums.ServiceCategory;
import com.wingbank.smeportal.model.enums.ServiceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerServiceRequestRepository extends JpaRepository<CustomerServiceRequest, Long> {

    Page<CustomerServiceRequest> findByBusinessId(Long businessId, Pageable pageable);

    Page<CustomerServiceRequest> findByAssignedToId(Long assignedToId, Pageable pageable);

    Page<CustomerServiceRequest> findByAssignedToIsNull(Pageable pageable);

    Page<CustomerServiceRequest> findByCategoryAndStatus(ServiceCategory category, ServiceStatus status, Pageable pageable);
}
