package com.wingbank.smeportal.config;

import com.wingbank.smeportal.model.Business;
import com.wingbank.smeportal.model.CustomerServiceMessage;
import com.wingbank.smeportal.model.CustomerServiceRequest;
import com.wingbank.smeportal.model.Permission;
import com.wingbank.smeportal.model.Role;
import com.wingbank.smeportal.model.Transaction;
import com.wingbank.smeportal.model.Report;
import com.wingbank.smeportal.model.User;
import com.wingbank.smeportal.model.enums.*;
import com.wingbank.smeportal.repository.BusinessRepository;
import com.wingbank.smeportal.repository.CustomerServiceMessageRepository;
import com.wingbank.smeportal.repository.CustomerServiceRequestRepository;
import com.wingbank.smeportal.repository.NotificationRepository;
import com.wingbank.smeportal.repository.PermissionRepository;
import com.wingbank.smeportal.repository.RoleRepository;
import com.wingbank.smeportal.repository.TransactionRepository;
import com.wingbank.smeportal.repository.ReportRepository;
import com.wingbank.smeportal.repository.UserRepository;
import com.wingbank.smeportal.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;
    private final BusinessRepository businessRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final ReportRepository reportRepository;
    private final CustomerServiceRequestRepository customerServiceRequestRepository;
    private final CustomerServiceMessageRepository customerServiceMessageRepository;
    private final NotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;
    private final NotificationService notificationService;

    @Bean
    CommandLineRunner seedRoles() {
        return args -> {
            List<String> permissions = List.of(
                    "dashboard:view",
                    "transaction:view",
                    "transaction:manage",
                    "report:view",
                    "report:export",
                    "staff:manage",
                    "support:request",
                    "support:reply",
                    "support:manage",
                    "admin:manage"
            );

            permissions.forEach(name -> permissionRepository.findByPermissionName(name)
                    .orElseGet(() -> {
                        Permission permission = new Permission();
                        permission.setPermissionName(name);
                        return permissionRepository.save(permission);
                    }));

            createRoleIfMissing("OWNER", Set.of("dashboard:view", "transaction:view", "transaction:manage",
                    "report:view", "report:export", "staff:manage", "support:request"));
            createRoleIfMissing("ACCOUNTANT", Set.of("dashboard:view", "transaction:view", "report:view",
                    "report:export", "support:request"));
            createRoleIfMissing("STAFF", Set.of("dashboard:view", "transaction:view", "support:request"));
            createRoleIfMissing("SUPPORT_OFFICER", Set.of("support:reply", "support:manage", "dashboard:view"));
            createRoleIfMissing("ADMIN", Set.of("admin:manage", "support:manage", "staff:manage", "dashboard:view"));

            seedDemoData();
        };
    }

    private void createRoleIfMissing(String roleName, Set<String> permissionNames) {
        Set<Permission> permissions = permissionNames.stream()
                .map(name -> permissionRepository.findByPermissionName(name).orElseThrow())
                .collect(java.util.stream.Collectors.toSet());

        Role role = roleRepository.findByRoleName(roleName)
                .orElseGet(() -> {
                    Role created = new Role();
                    created.setRoleName(roleName);
                    return created;
                });

        role.setPermissions(permissions);
        roleRepository.save(role);
    }

    private void seedDemoData() {
        Role ownerRole = roleRepository.findByRoleName("OWNER").orElseThrow();
        Role accountantRole = roleRepository.findByRoleName("ACCOUNTANT").orElseThrow();
        Role staffRole = roleRepository.findByRoleName("STAFF").orElseThrow();
        Role supportRole = roleRepository.findByRoleName("SUPPORT_OFFICER").orElseThrow();
        Role adminRole = roleRepository.findByRoleName("ADMIN").orElseThrow();

        Business techShopMain = createOrUpdateBusiness("TechShop Cambodia", BusinessType.PHONE_ELECTRONICS, "+855 12 345 678");
        Business techShopSiemReap = createOrUpdateBusiness("TechShop Siem Reap Branch", BusinessType.PHONE_ELECTRONICS, "+855 77 321 100");
        Business pharmacy = createOrUpdateBusiness("Phnom Penh Pharmacy", BusinessType.PHARMACY, "+855 11 222 333");
        Business cafe = createOrUpdateBusiness("Angkor Cafe", BusinessType.RESTAURANT_CAFE, "+855 10 111 222");
        Business workshop = createOrUpdateBusiness("Flare Authorized Workshop Battambang", BusinessType.OTHER, "+855 96 808 222");

        User sokha = createOrUpdateUser("Sokha Chan", "sokha@techshop.com", "Password123!", techShopMain, ownerRole, UserStatus.ACTIVE);
        User dara = createOrUpdateUser("Dara Kim", "dara@techshop.com", "Password123!", techShopMain, accountantRole, UserStatus.ACTIVE);
        User vanny = createOrUpdateUser("Vanny Lim", "vanny@techshop.com", "Password123!", techShopMain, staffRole, UserStatus.ACTIVE);
        User rith = createOrUpdateUser("Rith Phan", "rith@techshop.com", "Password123!", techShopMain, staffRole, UserStatus.INACTIVE);

        User salin = createOrUpdateUser("Salin Heng", "salin@siemreap-techshop.com", "Password123!", techShopSiemReap, ownerRole, UserStatus.ACTIVE);
        User mesa = createOrUpdateUser("Mesa Yin", "mesa@siemreap-techshop.com", "Password123!", techShopSiemReap, accountantRole, UserStatus.ACTIVE);
        User visal = createOrUpdateUser("Visal Nop", "visal@siemreap-techshop.com", "Password123!", techShopSiemReap, staffRole, UserStatus.ACTIVE);

        User maly = createOrUpdateUser("Maly Sok", "maly@pharmacy.com", "Password123!", pharmacy, ownerRole, UserStatus.ACTIVE);
        User sreyneang = createOrUpdateUser("Sreyneang Lim", "sreyneang@pharmacy.com", "Password123!", pharmacy, accountantRole, UserStatus.ACTIVE);
        User lida = createOrUpdateUser("Lida Touch", "lida@pharmacy.com", "Password123!", pharmacy, staffRole, UserStatus.ACTIVE);

        User phearun = createOrUpdateUser("Phearun Tep", "phearun@angkorcafe.com", "Password123!", cafe, ownerRole, UserStatus.ACTIVE);
        User kanha = createOrUpdateUser("Kanha Srun", "kanha@angkorcafe.com", "Password123!", cafe, accountantRole, UserStatus.ACTIVE);
        User chen = createOrUpdateUser("Chen Voeun", "chen@angkorcafe.com", "Password123!", cafe, staffRole, UserStatus.ACTIVE);

        User vibol = createOrUpdateUser("Vibol Chum", "vibol@workshop.com", "Password123!", workshop, ownerRole, UserStatus.ACTIVE);
        User sovan = createOrUpdateUser("Sovan Roeun", "sovan@workshop.com", "Password123!", workshop, staffRole, UserStatus.ACTIVE);

        User bunny = createOrUpdateUser("Bunny Chea", "bunny@wingbank.com", "Password123!", techShopMain, supportRole, UserStatus.ACTIVE);
        User admin = createOrUpdateUser("Admin Srey", "admin@wingbank.com", "Password123!", techShopMain, adminRole, UserStatus.ACTIVE);

        assignOwner(techShopMain, sokha);
        assignOwner(techShopSiemReap, salin);
        assignOwner(pharmacy, maly);
        assignOwner(cafe, phearun);
        assignOwner(workshop, vibol);

        createOrUpdateTransaction(techShopMain, "TXN-20260327-001", TransactionType.PAYMENT_COLLECTION, "450.00", TransactionStatus.COMPLETED, LocalDateTime.of(2026, 3, 27, 10, 15));
        createOrUpdateTransaction(techShopMain, "TXN-20260327-002", TransactionType.PAYROLL, "1200.00", TransactionStatus.COMPLETED, LocalDateTime.of(2026, 3, 27, 9, 0));
        createOrUpdateTransaction(techShopMain, "TXN-20260327-003", TransactionType.PAYMENT_COLLECTION, "89.50", TransactionStatus.PENDING, LocalDateTime.of(2026, 3, 27, 8, 30));
        createOrUpdateTransaction(techShopMain, "TXN-20260326-001", TransactionType.TRANSFER, "5000.00", TransactionStatus.COMPLETED, LocalDateTime.of(2026, 3, 26, 15, 0));
        createOrUpdateTransaction(techShopMain, "TXN-20260326-002", TransactionType.PAYMENT_COLLECTION, "2300.00", TransactionStatus.COMPLETED, LocalDateTime.of(2026, 3, 26, 14, 20));
        createOrUpdateTransaction(techShopMain, "TXN-20260326-003", TransactionType.PAYMENT_COLLECTION, "175.00", TransactionStatus.FAILED, LocalDateTime.of(2026, 3, 26, 12, 0));
        createOrUpdateTransaction(techShopMain, "TXN-20260325-001", TransactionType.PAYROLL, "1200.00", TransactionStatus.COMPLETED, LocalDateTime.of(2026, 3, 25, 9, 0));
        createOrUpdateTransaction(techShopMain, "TXN-20260325-002", TransactionType.PAYMENT_COLLECTION, "650.00", TransactionStatus.COMPLETED, LocalDateTime.of(2026, 3, 25, 11, 30));
        createOrUpdateTransaction(techShopMain, "TXN-20260324-001", TransactionType.PAYMENT_COLLECTION, "320.00", TransactionStatus.COMPLETED, LocalDateTime.of(2026, 3, 24, 10, 0));
        createOrUpdateTransaction(techShopMain, "TXN-20260324-002", TransactionType.TRANSFER, "3000.00", TransactionStatus.PENDING, LocalDateTime.of(2026, 3, 24, 16, 30));

        createOrUpdateTransaction(techShopSiemReap, "TXN-SR-20260327-001", TransactionType.PAYMENT_COLLECTION, "780.00", TransactionStatus.COMPLETED, LocalDateTime.of(2026, 3, 27, 11, 10));
        createOrUpdateTransaction(techShopSiemReap, "TXN-SR-20260327-002", TransactionType.DEPOSIT, "1500.00", TransactionStatus.COMPLETED, LocalDateTime.of(2026, 3, 27, 9, 45));
        createOrUpdateTransaction(techShopSiemReap, "TXN-SR-20260327-003", TransactionType.REFUND, "65.00", TransactionStatus.COMPLETED, LocalDateTime.of(2026, 3, 27, 13, 5));
        createOrUpdateTransaction(techShopSiemReap, "TXN-SR-20260326-001", TransactionType.PAYMENT_COLLECTION, "420.00", TransactionStatus.PENDING, LocalDateTime.of(2026, 3, 26, 16, 45));
        createOrUpdateTransaction(techShopSiemReap, "TXN-SR-20260326-002", TransactionType.TRANSFER, "900.00", TransactionStatus.COMPLETED, LocalDateTime.of(2026, 3, 26, 14, 30));

        createOrUpdateTransaction(pharmacy, "TXN-PH-20260327-001", TransactionType.PAYMENT_COLLECTION, "125.50", TransactionStatus.COMPLETED, LocalDateTime.of(2026, 3, 27, 10, 20));
        createOrUpdateTransaction(pharmacy, "TXN-PH-20260327-002", TransactionType.PAYMENT_COLLECTION, "98.00", TransactionStatus.COMPLETED, LocalDateTime.of(2026, 3, 27, 11, 0));
        createOrUpdateTransaction(pharmacy, "TXN-PH-20260326-001", TransactionType.WITHDRAWAL, "300.00", TransactionStatus.COMPLETED, LocalDateTime.of(2026, 3, 26, 17, 10));
        createOrUpdateTransaction(pharmacy, "TXN-PH-20260325-001", TransactionType.PAYROLL, "650.00", TransactionStatus.COMPLETED, LocalDateTime.of(2026, 3, 25, 8, 40));

        createOrUpdateTransaction(cafe, "TXN-CF-20260327-001", TransactionType.PAYMENT_COLLECTION, "240.00", TransactionStatus.COMPLETED, LocalDateTime.of(2026, 3, 27, 8, 15));
        createOrUpdateTransaction(cafe, "TXN-CF-20260327-002", TransactionType.PAYMENT_COLLECTION, "310.00", TransactionStatus.COMPLETED, LocalDateTime.of(2026, 3, 27, 12, 50));
        createOrUpdateTransaction(cafe, "TXN-CF-20260326-001", TransactionType.TRANSFER, "450.00", TransactionStatus.COMPLETED, LocalDateTime.of(2026, 3, 26, 18, 5));
        createOrUpdateTransaction(cafe, "TXN-CF-20260325-001", TransactionType.PAYROLL, "700.00", TransactionStatus.PENDING, LocalDateTime.of(2026, 3, 25, 9, 10));

        createOrUpdateTransaction(workshop, "TXN-WS-20260327-001", TransactionType.PAYMENT_COLLECTION, "560.00", TransactionStatus.COMPLETED, LocalDateTime.of(2026, 3, 27, 15, 30));
        createOrUpdateTransaction(workshop, "TXN-WS-20260326-001", TransactionType.DEPOSIT, "1200.00", TransactionStatus.COMPLETED, LocalDateTime.of(2026, 3, 26, 10, 0));
        createOrUpdateTransaction(workshop, "TXN-WS-20260325-001", TransactionType.REFUND, "80.00", TransactionStatus.FAILED, LocalDateTime.of(2026, 3, 25, 13, 40));

        createOrUpdateReport(techShopMain, ReportType.MONTHLY, LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 27), ExportFormat.PDF, sokha, LocalDateTime.of(2026, 3, 27, 10, 0));
        createOrUpdateReport(techShopMain, ReportType.TRANSACTION_SUMMARY, LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 28), ExportFormat.EXCEL, dara, LocalDateTime.of(2026, 3, 1, 8, 0));
        createOrUpdateReport(techShopMain, ReportType.PAYROLL_SUMMARY, LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 27), ExportFormat.CSV, dara, LocalDateTime.of(2026, 3, 15, 14, 0));
        createOrUpdateReport(techShopSiemReap, ReportType.MONTHLY, LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 27), ExportFormat.PDF, salin, LocalDateTime.of(2026, 3, 27, 11, 20));
        createOrUpdateReport(pharmacy, ReportType.TRANSACTION_SUMMARY, LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 27), ExportFormat.CSV, sreyneang, LocalDateTime.of(2026, 3, 27, 12, 10));
        createOrUpdateReport(cafe, ReportType.MONTHLY, LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 27), ExportFormat.EXCEL, kanha, LocalDateTime.of(2026, 3, 26, 17, 0));
        createOrUpdateReport(workshop, ReportType.CUSTOM_RANGE, LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 27), ExportFormat.PDF, vibol, LocalDateTime.of(2026, 3, 27, 16, 15));

        CustomerServiceRequest sr1 = createOrUpdateRequest(techShopMain, sokha, ServiceCategory.TRANSACTION_INQUIRY, ServiceModule.TRANSACTIONS, "REF-98765", "Missing payment from customer",
                "A customer paid via Flare Shop but the transaction is not showing in our account. Transaction reference: REF-98765.",
                ServiceStatus.IN_PROGRESS, PriorityLevel.HIGH, bunny, LocalDateTime.of(2026, 3, 26, 10, 0), LocalDateTime.of(2026, 3, 27, 9, 0));
        CustomerServiceRequest sr2 = createOrUpdateRequest(techShopMain, dara, ServiceCategory.REPORT_EXPORT_ISSUE, ServiceModule.REPORTS, "RPT-2026-02", "Cannot export February report",
                "When I try to export the February transaction report as Excel, the download fails.",
                ServiceStatus.NEW, PriorityLevel.MEDIUM, null, LocalDateTime.of(2026, 3, 27, 8, 30), LocalDateTime.of(2026, 3, 27, 8, 30));
        CustomerServiceRequest sr3 = createOrUpdateRequest(pharmacy, maly, ServiceCategory.ACCOUNT_ACCESS, ServiceModule.STAFF_ACCESS, "USR-STF-04", "Staff cannot login",
                "One of my staff members is unable to log in. The account was recently created.",
                ServiceStatus.REVIEWING, PriorityLevel.MEDIUM, bunny, LocalDateTime.of(2026, 3, 25, 14, 0), LocalDateTime.of(2026, 3, 26, 10, 0));
        CustomerServiceRequest sr4 = createOrUpdateRequest(cafe, phearun, ServiceCategory.MERCHANT_SERVICE, ServiceModule.MERCHANT_SERVICES, "QR-SETUP-01", "Request QR code for payment",
                "We would like to set up a QR code payment system for our cafe.",
                ServiceStatus.RESOLVED, PriorityLevel.LOW, bunny, LocalDateTime.of(2026, 3, 20, 9, 0), LocalDateTime.of(2026, 3, 24, 16, 0));
        CustomerServiceRequest sr5 = createOrUpdateRequest(techShopMain, sokha, ServiceCategory.PAYROLL_REQUEST, ServiceModule.PAYROLL, "PAY-APR-2026", "Payroll schedule change request",
                "We need to change our payroll schedule from monthly to bi-weekly starting April.",
                ServiceStatus.CLOSED, PriorityLevel.LOW, bunny, LocalDateTime.of(2026, 3, 10, 11, 0), LocalDateTime.of(2026, 3, 15, 9, 0));
        CustomerServiceRequest sr6 = createOrUpdateRequest(techShopSiemReap, salin, ServiceCategory.TECHNICAL_SUPPORT, ServiceModule.GENERAL_OPERATIONS, "TS-SR-001", "POS terminal sync issue",
                "The branch terminal is not syncing the latest payment collection totals.",
                ServiceStatus.WAITING_FOR_CUSTOMER, PriorityLevel.HIGH, bunny, LocalDateTime.of(2026, 3, 27, 9, 15), LocalDateTime.of(2026, 3, 28, 8, 45));
        CustomerServiceRequest sr7 = createOrUpdateRequest(workshop, vibol, ServiceCategory.MERCHANT_SERVICE, ServiceModule.MERCHANT_SERVICES, "WS-ONBOARD-01", "Workshop onboarding documents",
                "We need help uploading workshop compliance documents for approval.",
                ServiceStatus.NEW, PriorityLevel.MEDIUM, null, LocalDateTime.of(2026, 3, 28, 9, 5), LocalDateTime.of(2026, 3, 28, 9, 5));

        createOrUpdateMessage(sr1, sokha, "A customer paid via Flare Shop but the transaction is not showing in our account. Transaction reference: REF-98765. The payment was made yesterday around 2pm.", LocalDateTime.of(2026, 3, 26, 10, 0));
        createOrUpdateMessage(sr1, bunny, "Thank you for reporting this. I have escalated the issue to our transaction processing team. We are investigating the reference number REF-98765. I will update you within 24 hours.", LocalDateTime.of(2026, 3, 26, 14, 30));
        createOrUpdateMessage(sr1, bunny, "Update: We found the transaction. It was processed but delayed due to a system maintenance window. The amount should reflect in your account within the next 2 hours.", LocalDateTime.of(2026, 3, 27, 9, 0));
        createOrUpdateMessage(sr2, dara, "When I try to export the February transaction report as Excel, the download fails with a timeout error. I have tried multiple times.", LocalDateTime.of(2026, 3, 27, 8, 30));
        createOrUpdateMessage(sr3, maly, "The staff account exists, but the login screen keeps rejecting the credentials.", LocalDateTime.of(2026, 3, 25, 14, 0));
        createOrUpdateMessage(sr4, phearun, "We want a branch QR stand and merchant activation for weekend operations.", LocalDateTime.of(2026, 3, 20, 9, 0));
        createOrUpdateMessage(sr6, salin, "The branch terminal showed yesterday's totals only and did not update this morning.", LocalDateTime.of(2026, 3, 27, 9, 15));
        createOrUpdateMessage(sr6, bunny, "Please send a photo of the terminal sync screen and the last successful sync timestamp.", LocalDateTime.of(2026, 3, 28, 8, 45));
        createOrUpdateMessage(sr7, vibol, "We are ready to submit the workshop license and owner ID for verification.", LocalDateTime.of(2026, 3, 28, 9, 5));

        createOrUpdateNotification(sokha, "SUPPORT_REPLY", "Flare Shop support replied", "Flare Shop support posted an update on \"Missing payment from customer\".", "/support");
        createOrUpdateNotification(dara, "REPORT_CREATED", "Report ready", "Your February transaction summary report is available.", "/reports");
        createOrUpdateNotification(vanny, "TRANSACTION_CREATED", "New transaction recorded", "A new TechShop Cambodia transaction was recorded for your branch.", "/transactions");
        createOrUpdateNotification(salin, "BRANCH_ALERT", "Branch sync issue", "A branch support case was opened for the Siem Reap branch terminal sync issue.", "/support");
        createOrUpdateNotification(maly, "ACCOUNT_ALERT", "Staff login request updated", "Your account access request has moved to reviewing.", "/support");
        createOrUpdateNotification(phearun, "MERCHANT_UPDATE", "Merchant setup completed", "Your QR payment setup request was resolved.", "/support");
        createOrUpdateNotification(vibol, "WORKSHOP_ALERT", "Workshop onboarding pending", "Your authorized workshop onboarding request is waiting for review.", "/support");
        createOrUpdateNotification(bunny, "SUPPORT_ASSIGNED", "Assigned request", "You are assigned to review \"Missing payment from customer\".", "/officer");
        createOrUpdateNotification(admin, "SYSTEM", "Portal seeded", "Expanded demo users, branches, reports, transactions, and support requests are available.", "/admin");
    }

    private Business createOrUpdateBusiness(String name, BusinessType type, String contactInfo) {
        Business business = businessRepository.findAll().stream()
                .filter(item -> name.equalsIgnoreCase(item.getBusinessName()))
                .findFirst()
                .orElseGet(Business::new);
        business.setBusinessName(name);
        business.setBusinessType(type);
        business.setContactInfo(contactInfo);
        return businessRepository.save(business);
    }

    private User createOrUpdateUser(String name, String email, String password, Business business, Role role, UserStatus status) {
        User user = userRepository.findByEmail(email).orElseGet(User::new);
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setBusiness(business);
        user.setRoles(Set.of(role));
        user.setStatus(status);
        return userRepository.save(user);
    }

    private void assignOwner(Business business, User owner) {
        business.setOwner(owner);
        businessRepository.save(business);
    }

    private void createOrUpdateTransaction(Business business, String code, TransactionType type, String amount,
                                           TransactionStatus status, LocalDateTime createdAt) {
        Transaction transaction = transactionRepository.findAll().stream()
                .filter(item -> code.equals(item.getTransactionCode()))
                .findFirst()
                .orElseGet(Transaction::new);
        transaction.setBusiness(business);
        transaction.setTransactionCode(code);
        transaction.setType(type);
        transaction.setAmount(new BigDecimal(amount));
        transaction.setStatus(status);
        transaction.setCreatedAt(createdAt);
        transactionRepository.save(transaction);
    }

    private void createOrUpdateReport(Business business, ReportType type, LocalDate startDate, LocalDate endDate,
                                      ExportFormat format, User createdBy, LocalDateTime createdAt) {
        Report report = reportRepository.findAll().stream()
                .filter(item -> item.getBusiness().getId().equals(business.getId()))
                .filter(item -> item.getReportType() == type)
                .filter(item -> Objects.equals(item.getStartDate(), startDate) && Objects.equals(item.getEndDate(), endDate))
                .filter(item -> item.getExportFormat() == format)
                .filter(item -> item.getCreatedBy().getId().equals(createdBy.getId()))
                .findFirst()
                .orElseGet(Report::new);
        report.setBusiness(business);
        report.setReportType(type);
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setExportFormat(format);
        report.setCreatedBy(createdBy);
        report.setCreatedAt(createdAt);
        reportRepository.save(report);
    }

    private CustomerServiceRequest createOrUpdateRequest(Business business, User user, ServiceCategory category, ServiceModule sourceModule, String referenceCode, String subject,
                                                         String description, ServiceStatus status, PriorityLevel priority,
                                                         User assignedTo, LocalDateTime createdAt, LocalDateTime updatedAt) {
        CustomerServiceRequest request = customerServiceRequestRepository.findAll().stream()
                .filter(item -> item.getBusiness().getId().equals(business.getId()))
                .filter(item -> subject.equalsIgnoreCase(item.getSubject()))
                .findFirst()
                .orElseGet(CustomerServiceRequest::new);
        request.setBusiness(business);
        request.setUser(user);
        request.setCategory(category);
        request.setSourceModule(sourceModule);
        request.setReferenceCode(referenceCode);
        request.setSubject(subject);
        request.setDescription(description);
        request.setStatus(status);
        request.setPriority(priority);
        request.setAssignedTo(assignedTo);
        request.setCreatedAt(createdAt);
        request.setUpdatedAt(updatedAt);
        return customerServiceRequestRepository.save(request);
    }

    private void createOrUpdateMessage(CustomerServiceRequest request, User sender, String message, LocalDateTime createdAt) {
        boolean exists = customerServiceMessageRepository.findByRequestIdOrderByCreatedAtAsc(request.getId()).stream()
                .anyMatch(item -> item.getSender().getId().equals(sender.getId()) && item.getMessage().equals(message));
        if (exists) {
            return;
        }
        CustomerServiceMessage csrMessage = new CustomerServiceMessage();
        csrMessage.setRequest(request);
        csrMessage.setSender(sender);
        csrMessage.setMessage(message);
        csrMessage.setCreatedAt(createdAt);
        customerServiceMessageRepository.save(csrMessage);
    }

    private void createOrUpdateNotification(User recipient, String type, String title, String message, String link) {
        boolean exists = notificationRepository.findByRecipientIdOrderByCreatedAtDesc(recipient.getId()).stream()
                .anyMatch(item -> item.getType().equals(type)
                        && item.getTitle().equals(title)
                        && item.getMessage().equals(message)
                        && Objects.equals(item.getLink(), link));
        if (!exists) {
            notificationService.notifyUser(recipient, type, title, message, link);
        }
    }
}
