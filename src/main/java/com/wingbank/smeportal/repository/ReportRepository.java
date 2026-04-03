package com.wingbank.smeportal.repository;

import com.wingbank.smeportal.model.Report;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long> {

    List<Report> findByBusinessIdOrderByCreatedAtDesc(Long businessId);

    List<Report> findAllByOrderByCreatedAtDesc();
}
