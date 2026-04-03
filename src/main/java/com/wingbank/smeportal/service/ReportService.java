package com.wingbank.smeportal.service;

import com.wingbank.smeportal.dto.ReportDtos;
import com.wingbank.smeportal.exception.ResourceNotFoundException;
import com.wingbank.smeportal.model.Report;
import com.wingbank.smeportal.repository.BusinessRepository;
import com.wingbank.smeportal.repository.ReportRepository;
import com.wingbank.smeportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;
    private final BusinessRepository businessRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final AccessScopeService accessScopeService;

    @Transactional
    public ReportDtos.ReportResponse create(ReportDtos.CreateReportRequest request) {
        accessScopeService.assertCanAccessBusiness(request.businessId());
        var business = businessRepository.findById(request.businessId())
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));
        var user = userRepository.findById(request.createdBy())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        boolean hasFullAccess = accessScopeService.hasFullBranchAccess(accessScopeService.getCurrentUser());
        if (!hasFullAccess && (user.getBusiness() == null || !user.getBusiness().getId().equals(request.businessId()))) {
            throw new IllegalArgumentException("Report creator must belong to the selected business");
        }

        Report report = new Report();
        report.setBusiness(business);
        report.setReportType(request.reportType());
        report.setStartDate(request.startDate());
        report.setEndDate(request.endDate());
        report.setExportFormat(request.exportFormat());
        report.setCreatedBy(user);
        Report savedReport = reportRepository.save(report);

        notificationService.notifyBusinessUsers(
                business,
                "REPORT_CREATED",
                "New report generated",
                user.getName() + " generated a " + request.reportType().name().replace('_', ' ').toLowerCase() + " report in " + request.exportFormat().name() + " format.",
                "/reports"
        );
        return toResponse(savedReport);
    }

    @Transactional(readOnly = true)
    public List<ReportDtos.ReportResponse> findByBusiness(Long businessId) {
        Long accessibleBusinessId = accessScopeService.resolveAccessibleBusinessId(businessId);
        return (accessibleBusinessId == null
                ? reportRepository.findAllByOrderByCreatedAtDesc()
                : reportRepository.findByBusinessIdOrderByCreatedAtDesc(accessibleBusinessId))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ReportDtos.ReportResponse toResponse(Report report) {
        return new ReportDtos.ReportResponse(
                report.getId(),
                report.getBusiness().getId(),
                report.getBusiness().getBusinessName(),
                report.getReportType(),
                report.getStartDate(),
                report.getEndDate(),
                report.getExportFormat(),
                report.getCreatedBy().getId(),
                report.getCreatedAt()
        );
    }
}
