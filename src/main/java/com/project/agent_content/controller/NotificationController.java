package com.project.agent_content.controller;

import com.project.agent_content.model.dto.NotificationResponse;
import com.project.agent_content.service.NotificationService;
import com.project.agent_content.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final SecurityUtils securityUtils;

    @GetMapping
    public Map<String, Object> list() {
        String userId = securityUtils.getCurrentUserId();
        List<NotificationResponse> notifications = notificationService.list(userId);
        return Map.of(
                "unreadCount", notificationService.unreadCount(userId),
                "notifications", notifications
        );
    }

    @PostMapping("/read")
    public Map<String, Object> markAllRead() {
        notificationService.markAllRead(securityUtils.getCurrentUserId());
        return Map.of("status", "ok");
    }
}
