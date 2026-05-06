package com.project.agent_content.model.dto;

import java.time.Instant;

public record NotificationResponse(
    String id,
    String message,
    boolean read,
    Instant createdAt
) {}
