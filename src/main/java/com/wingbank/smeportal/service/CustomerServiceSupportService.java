package com.wingbank.smeportal.service;

import com.wingbank.smeportal.dto.CustomerServiceDtos;
import com.wingbank.smeportal.exception.ResourceNotFoundException;
import com.wingbank.smeportal.model.CustomerServiceMessage;
import com.wingbank.smeportal.model.CustomerServiceRequest;
import com.wingbank.smeportal.model.User;
import com.wingbank.smeportal.model.enums.ServiceModule;
import com.wingbank.smeportal.model.enums.ServiceStatus;
import com.wingbank.smeportal.repository.BusinessRepository;
import com.wingbank.smeportal.repository.CustomerServiceMessageRepository;
import com.wingbank.smeportal.repository.CustomerServiceRequestRepository;
import com.wingbank.smeportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerServiceSupportService {

    private final CustomerServiceRequestRepository requestRepository;
    private final CustomerServiceMessageRepository messageRepository;
    private final BusinessRepository businessRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Transactional
    public CustomerServiceDtos.CustomerServiceRequestResponse createRequest(CustomerServiceDtos.CreateRequest request) {
        var business = businessRepository.findById(request.businessId())
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));
        var user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getBusiness() == null || !user.getBusiness().getId().equals(request.businessId())) {
            throw new IllegalArgumentException("User does not belong to the selected business");
        }

        CustomerServiceRequest csr = new CustomerServiceRequest();
        csr.setBusiness(business);
        csr.setUser(user);
        csr.setCategory(request.category());
        csr.setSourceModule(request.sourceModule());
        csr.setSubject(request.subject());
        csr.setDescription(request.description());
        if (request.referenceCode() != null && !request.referenceCode().isBlank()) {
            csr.setReferenceCode(request.referenceCode().trim());
        }
        if (request.priority() != null) {
            csr.setPriority(request.priority());
        }
        CustomerServiceRequest savedRequest = requestRepository.save(csr);
        notificationService.notifySupportTeam(
                "SUPPORT_REQUEST_CREATED",
                "New customer service request",
                user.getName() + " opened \"" + savedRequest.getSubject() + "\" for " + business.getBusinessName() + ".",
                "/officer"
        );
        notificationService.notifyUser(
                user,
                "SUPPORT_REQUEST_CREATED",
                "Request submitted",
                "Your support request \"" + savedRequest.getSubject() + "\" has been submitted to Flare Shop support.",
                "/support"
        );
        return toResponse(savedRequest);
    }

    @Transactional(readOnly = true)
    public Page<CustomerServiceDtos.CustomerServiceRequestResponse> findBusinessRequests(Long businessId, int page, int size) {
        return requestRepository.findByBusinessId(businessId, PageRequest.of(page, size)).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<CustomerServiceDtos.CustomerServiceRequestResponse> findAllRequests(int page, int size) {
        return requestRepository.findAll(PageRequest.of(page, size)).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<CustomerServiceDtos.CustomerServiceRequestResponse> findAssignedRequests(Long userId, int page, int size) {
        return requestRepository.findByAssignedToId(userId, PageRequest.of(page, size)).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<CustomerServiceDtos.CustomerServiceRequestResponse> findUnassignedRequests(int page, int size) {
        return requestRepository.findByAssignedToIsNull(PageRequest.of(page, size)).map(this::toResponse);
    }

    @Transactional
    public CustomerServiceDtos.CustomerServiceRequestResponse addMessage(Long requestId, CustomerServiceDtos.AddMessageRequest request) {
        CustomerServiceRequest csr = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found"));
        var sender = userRepository.findById(request.senderId())
                .orElseThrow(() -> new ResourceNotFoundException("Sender not found"));

        boolean senderIsBusinessUser = sender.getBusiness() != null
                && sender.getBusiness().getId().equals(csr.getBusiness().getId());
        boolean senderIsManager = isManager(sender);
        boolean senderIsAssignedHandler = csr.getAssignedTo() != null && csr.getAssignedTo().getId().equals(sender.getId());
        boolean senderIsHandler = senderIsManager || senderIsAssignedHandler;

        if (!senderIsBusinessUser) {
            throw new IllegalArgumentException("Sender cannot reply to this request");
        }

        CustomerServiceMessage message = new CustomerServiceMessage();
        message.setRequest(csr);
        message.setSender(sender);
        message.setMessage(request.message());
        message.setAttachment(request.attachment());
        messageRepository.save(message);

        csr.setUpdatedAt(LocalDateTime.now());
        if (senderIsHandler && !csr.getStatus().equals(com.wingbank.smeportal.model.enums.ServiceStatus.CLOSED)) {
            csr.setStatus(com.wingbank.smeportal.model.enums.ServiceStatus.WAITING_FOR_CUSTOMER);
        }
        if (!senderIsHandler && !csr.getStatus().equals(com.wingbank.smeportal.model.enums.ServiceStatus.CLOSED)) {
            csr.setStatus(csr.getAssignedTo() != null
                    ? com.wingbank.smeportal.model.enums.ServiceStatus.REVIEWING
                    : com.wingbank.smeportal.model.enums.ServiceStatus.NEW);
        }
        requestRepository.save(csr);

        if (senderIsHandler) {
            notificationService.notifyUser(
                    csr.getUser(),
                    "CASE_REPLY",
                    "New case reply",
                    sender.getName() + " replied to \"" + csr.getSubject() + "\".",
                    "/support"
            );
        } else if (csr.getAssignedTo() != null) {
            notificationService.notifyUser(
                    csr.getAssignedTo(),
                    "CASE_REPLY",
                    "Case updated",
                    sender.getName() + " replied to \"" + csr.getSubject() + "\".",
                    "/support"
            );
        } else {
            notifyBusinessManagers(csr, sender.getName() + " replied to \"" + csr.getSubject() + "\".");
        }
        return toResponse(csr);
    }

    @Transactional
    public CustomerServiceDtos.CustomerServiceRequestResponse manageBusinessCase(Long requestId,
                                                                                 CustomerServiceDtos.UpdateSupportRequest request) {
        CustomerServiceRequest csr = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found"));
        User actingUser = userRepository.findById(request.actingUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Acting user not found"));

        if (actingUser.getBusiness() == null || !actingUser.getBusiness().getId().equals(csr.getBusiness().getId())) {
            throw new IllegalArgumentException("You cannot manage cases for another business");
        }
        if (!isManager(actingUser)) {
            throw new IllegalArgumentException("Only owners and admins can manage case assignments");
        }

        if (request.status() != null) {
            csr.setStatus(request.status());
        }
        if (request.priority() != null) {
            csr.setPriority(request.priority());
        }
        if (Boolean.TRUE.equals(request.clearAssignment())) {
            csr.setAssignedTo(null);
            if (request.status() == null && !List.of(ServiceStatus.CLOSED, ServiceStatus.RESOLVED).contains(csr.getStatus())) {
                csr.setStatus(ServiceStatus.NEW);
            }
        }
        if (request.assignedTo() != null) {
            var assignedUser = userRepository.findById(request.assignedTo())
                    .orElseThrow(() -> new ResourceNotFoundException("Assigned user not found"));
            if (assignedUser.getBusiness() == null || !assignedUser.getBusiness().getId().equals(csr.getBusiness().getId())) {
                throw new IllegalArgumentException("Assigned user must belong to the same business");
            }
            csr.setAssignedTo(assignedUser);
            if (csr.getStatus() == ServiceStatus.NEW) {
                csr.setStatus(ServiceStatus.ASSIGNED);
            }
            notificationService.notifyUser(
                    assignedUser,
                    "CASE_ASSIGNED",
                    "Case assigned to you",
                    actingUser.getName() + " assigned \"" + csr.getSubject() + "\" to you.",
                    "/support"
            );
        }

        csr.setUpdatedAt(LocalDateTime.now());
        CustomerServiceRequest savedRequest = requestRepository.save(csr);
        if (!savedRequest.getUser().getId().equals(actingUser.getId())) {
            notificationService.notifyUser(
                    savedRequest.getUser(),
                    "CASE_UPDATED",
                    "Case updated",
                    actingUser.getName() + " updated \"" + savedRequest.getSubject() + "\".",
                    "/support"
            );
        }
        return toResponse(savedRequest);
    }

    @Transactional
    public CustomerServiceDtos.CustomerServiceRequestResponse updateSupport(Long requestId,
                                                                            CustomerServiceDtos.UpdateSupportRequest request) {
        CustomerServiceRequest csr = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found"));
        if (request.status() != null) {
            csr.setStatus(request.status());
        }
        if (request.priority() != null) {
            csr.setPriority(request.priority());
        }
        if (Boolean.TRUE.equals(request.clearAssignment())) {
            csr.setAssignedTo(null);
            if (request.status() == null && !List.of(ServiceStatus.CLOSED, ServiceStatus.RESOLVED).contains(csr.getStatus())) {
                csr.setStatus(ServiceStatus.NEW);
            }
        }
        if (request.assignedTo() != null) {
            var assignedUser = userRepository.findById(request.assignedTo())
                    .orElseThrow(() -> new ResourceNotFoundException("Assigned user not found"));
            boolean canHandleSupport = assignedUser.getRoles().stream()
                    .anyMatch(role -> "SUPPORT_OFFICER".equals(role.getRoleName()) || "ADMIN".equals(role.getRoleName()));
            if (!canHandleSupport) {
                throw new IllegalArgumentException("Assigned user must be a support officer or admin");
            }
            csr.setAssignedTo(assignedUser);
            if (csr.getStatus() == com.wingbank.smeportal.model.enums.ServiceStatus.NEW) {
                csr.setStatus(com.wingbank.smeportal.model.enums.ServiceStatus.ASSIGNED);
            }
            notificationService.notifyUser(
                    assignedUser,
                    "SUPPORT_ASSIGNED",
                    "Support request assigned",
                    "You have been assigned to \"" + csr.getSubject() + "\".",
                    "/officer"
            );
        }
        csr.setUpdatedAt(LocalDateTime.now());
        CustomerServiceRequest savedRequest = requestRepository.save(csr);
        notificationService.notifyUser(
                savedRequest.getUser(),
                "SUPPORT_STATUS_UPDATED",
                "Support request updated",
                "\"" + savedRequest.getSubject() + "\" is now " + savedRequest.getStatus().name().replace('_', ' ').toLowerCase() + ".",
                "/support"
        );
        return toResponse(savedRequest);
    }

    private CustomerServiceDtos.CustomerServiceRequestResponse toResponse(CustomerServiceRequest request) {
        List<CustomerServiceDtos.CustomerServiceMessageResponse> messages = messageRepository.findByRequestIdOrderByCreatedAtAsc(request.getId())
                .stream()
                .map(message -> new CustomerServiceDtos.CustomerServiceMessageResponse(
                        message.getId(),
                        message.getSender().getId(),
                        message.getSender().getName(),
                        message.getSender().getRoles().stream().findFirst().map(role -> role.getRoleName()).orElse("STAFF"),
                        message.getMessage(),
                        message.getAttachment(),
                        message.getCreatedAt()
                )).toList();

        return new CustomerServiceDtos.CustomerServiceRequestResponse(
                request.getId(),
                request.getBusiness().getId(),
                request.getUser().getId(),
                request.getBusiness().getBusinessName(),
                request.getUser().getName(),
                request.getCategory(),
                request.getSourceModule() != null ? request.getSourceModule() : ServiceModule.GENERAL_OPERATIONS,
                request.getReferenceCode(),
                request.getSubject(),
                request.getDescription(),
                request.getStatus(),
                request.getPriority(),
                request.getAssignedTo() != null ? request.getAssignedTo().getId() : null,
                request.getAssignedTo() != null ? request.getAssignedTo().getName() : null,
                request.getCreatedAt(),
                request.getUpdatedAt(),
                messages
        );
    }

    private boolean isManager(User user) {
        return user.getRoles().stream().anyMatch(role -> "OWNER".equals(role.getRoleName()) || "ADMIN".equals(role.getRoleName()));
    }

    private void notifyBusinessManagers(CustomerServiceRequest request, String message) {
        userRepository.findAll().stream()
                .filter(user -> user.getBusiness() != null && user.getBusiness().getId().equals(request.getBusiness().getId()))
                .filter(this::isManager)
                .forEach(user -> notificationService.notifyUser(
                        user,
                        "CASE_REPLY",
                        "Case needs review",
                        message,
                        "/support"
                ));
    }
}
