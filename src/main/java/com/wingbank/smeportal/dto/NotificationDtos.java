package com.wingbank.smeportal.dto;

import java.time.LocalDateTime;
import java.util.List;

public class NotificationDtos {

    public record NotificationResponse(
            Long id,
            String type,
            String title,
            String message,
            String link,
            boolean read,
            LocalDateTime createdAt
    ) {}

    public record NotificationListResponse(
            long unreadCount,
            List<NotificationResponse> items
    ) {}
}
