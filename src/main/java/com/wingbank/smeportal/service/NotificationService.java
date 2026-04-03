package com.wingbank.smeportal.service;

import com.wingbank.smeportal.dto.NotificationDtos;
import com.wingbank.smeportal.exception.ResourceNotFoundException;
import com.wingbank.smeportal.model.Business;
import com.wingbank.smeportal.model.Notification;
import com.wingbank.smeportal.model.User;
import com.wingbank.smeportal.repository.NotificationRepository;
import com.wingbank.smeportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public NotificationDtos.NotificationListResponse listForUser(Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return new NotificationDtos.NotificationListResponse(
                notificationRepository.countByRecipientIdAndIsReadFalse(userId),
                notificationRepository.findTop20ByRecipientIdOrderByCreatedAtDesc(userId).stream()
                        .map(this::toResponse)
                        .toList()
        );
    }

    @Transactional
    public NotificationDtos.NotificationListResponse markRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));

        if (!notification.getRecipient().getId().equals(userId)) {
            throw new IllegalArgumentException("Notification does not belong to the selected user");
        }

        notification.setRead(true);
        notificationRepository.save(notification);
        return listForUser(userId);
    }

    @Transactional
    public NotificationDtos.NotificationListResponse markAllRead(Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<Notification> notifications = notificationRepository.findByRecipientIdOrderByCreatedAtDesc(userId);
        notifications.forEach(notification -> notification.setRead(true));
        notificationRepository.saveAll(notifications);
        return listForUser(userId);
    }

    @Transactional
    public void notifyUser(User user, String type, String title, String message, String link) {
        Notification notification = new Notification();
        notification.setRecipient(user);
        notification.setType(type);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setLink(link);
        notificationRepository.save(notification);
    }

    @Transactional
    public void notifyUsers(Collection<User> users, String type, String title, String message, String link) {
        users.forEach(user -> notifyUser(user, type, title, message, link));
    }

    @Transactional
    public void notifyBusinessUsers(Business business, String type, String title, String message, String link) {
        List<User> users = userRepository.findByBusinessId(business.getId()).stream()
                .filter(this::isBusinessPortalUser)
                .toList();
        notifyUsers(users, type, title, message, link);
    }

    @Transactional
    public void notifySupportTeam(String type, String title, String message, String link) {
        List<User> supportUsers = userRepository.findAll().stream()
                .filter(this::isSupportUser)
                .toList();
        notifyUsers(supportUsers, type, title, message, link);
    }

    private boolean isBusinessPortalUser(User user) {
        return user.getRoles().stream().anyMatch(role -> {
            String roleName = role.getRoleName();
            return "OWNER".equals(roleName) || "ACCOUNTANT".equals(roleName) || "STAFF".equals(roleName);
        });
    }

    private boolean isSupportUser(User user) {
        return user.getRoles().stream().anyMatch(role -> {
            String roleName = role.getRoleName();
            return "SUPPORT_OFFICER".equals(roleName) || "ADMIN".equals(roleName);
        });
    }

    private NotificationDtos.NotificationResponse toResponse(Notification notification) {
        return new NotificationDtos.NotificationResponse(
                notification.getId(),
                notification.getType(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getLink(),
                notification.isRead(),
                notification.getCreatedAt()
        );
    }
}
