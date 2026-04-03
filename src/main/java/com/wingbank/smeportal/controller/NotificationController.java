package com.wingbank.smeportal.controller;

import com.wingbank.smeportal.dto.NotificationDtos;
import com.wingbank.smeportal.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/user/{userId}")
    public NotificationDtos.NotificationListResponse listForUser(@PathVariable Long userId) {
        return notificationService.listForUser(userId);
    }

    @PatchMapping("/{notificationId}/read")
    public NotificationDtos.NotificationListResponse markRead(@PathVariable Long notificationId,
                                                              @RequestParam Long userId) {
        return notificationService.markRead(notificationId, userId);
    }

    @PatchMapping("/read-all")
    public NotificationDtos.NotificationListResponse markAllRead(@RequestParam Long userId) {
        return notificationService.markAllRead(userId);
    }
}
