package com.project.agent_content.model.dto;

/**
 * Describes what a platform supports, used for content validation
 * before publish attempts.
 */
public record PlatformCapabilities(
    boolean supportsMarkdown,
    boolean supportsHtml,
    boolean supportsCanonicalUrl,
    boolean supportsTags,
    int maxTags,
    boolean supportsUpdate,
    boolean supportsDelete,
    boolean supportsCoverImage,
    int maxTitleLength,
    int maxBodyLength
) {}
