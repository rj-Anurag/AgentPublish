package com.project.agent_content.model.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

/**
 * Request body for creating or updating a piece of content.
 */
public record ContentRequest(
    @NotBlank(message = "Title is required")
    String title,

    @NotBlank(message = "Markdown body is required")
    String bodyMarkdown,

    String excerpt,
    String canonicalUrl,
    String coverImageUrl,
    List<String> tags
) {}
