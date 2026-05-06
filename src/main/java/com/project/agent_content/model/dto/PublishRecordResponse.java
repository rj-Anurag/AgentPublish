package com.project.agent_content.model.dto;

import com.project.agent_content.model.enums.PlatformType;
import com.project.agent_content.model.enums.PublishStatus;
import java.time.Instant;

/**
 * Response for a single publish record entry.
 */
public record PublishRecordResponse(
    String id,
    PlatformType platform,
    PublishStatus status,
    String platformPostId,
    String platformUrl,
    String errorMessage,
    int attemptNumber,
    Instant queuedAt,
    Instant publishedAt
) {}
