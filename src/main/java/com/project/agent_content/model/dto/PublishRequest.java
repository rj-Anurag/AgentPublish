package com.project.agent_content.model.dto;

import com.project.agent_content.model.enums.PlatformType;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.Set;

/**
 * Request to publish content to one or more platforms.
 */
public record PublishRequest(
    @NotNull(message = "Content ID is required")
    String contentId,

    @NotEmpty(message = "At least one target platform is required")
    Set<PlatformType> platforms
) {}
