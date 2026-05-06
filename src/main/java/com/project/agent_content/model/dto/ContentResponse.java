package com.project.agent_content.model.dto;

import com.project.agent_content.model.enums.ContentStatus;
import java.time.Instant;
import java.util.List;

/**
 * Response body returned when querying content.
 */
public record ContentResponse(
    String id,
    String title,
    String slug,
    String bodyMarkdown,
    String excerpt,
    String canonicalUrl,
    String coverImageUrl,
    List<String> tags,
    ContentStatus status,
    List<PublishRecordResponse> publishRecords,
    Instant createdAt,
    Instant updatedAt
) {}
