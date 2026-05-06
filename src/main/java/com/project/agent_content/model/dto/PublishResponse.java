package com.project.agent_content.model.dto;

import com.project.agent_content.model.enums.PlatformType;
import java.util.List;
import java.util.Map;

/**
 * Aggregated response after triggering a multi-platform publish.
 */
public record PublishResponse(
    String contentId,
    String message,
    Map<PlatformType, String> jobStatuses
) {}
