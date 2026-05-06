package com.project.agent_content.service;

import com.project.agent_content.model.dto.NotificationResponse;
import com.project.agent_content.model.entity.Notification;
import com.project.agent_content.repository.NotificationRepository;
import com.project.agent_content.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Transactional
    public void create(String userId, String message) {
        notificationRepository.save(Notification.builder()
                .user(userRepository.getReferenceById(userId))
                .message(message)
                .build());
    }

    public List<NotificationResponse> list(String userId) {
        return notificationRepository.findTop20ByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(n -> new NotificationResponse(n.getId(), n.getMessage(), n.isRead(), n.getCreatedAt()))
                .toList();
    }

    public long unreadCount(String userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    @Transactional
    public void markAllRead(String userId) {
        notificationRepository.findTop20ByUserIdOrderByCreatedAtDesc(userId).forEach(notification -> {
            notification.setRead(true);
            notificationRepository.save(notification);
        });
    }
}
