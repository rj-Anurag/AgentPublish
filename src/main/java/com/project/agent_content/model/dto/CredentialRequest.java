package com.project.agent_content.model.dto;

import com.project.agent_content.model.enums.PlatformType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Request to store credentials for a platform.
 * For API-key platforms (Dev.to, Hashnode): provide {@code apiKey}.
 * For OAuth platforms (LinkedIn, Twitter): provide {@code accessToken} and {@code refreshToken}.
 */
public record CredentialRequest(
    @NotNull(message = "Platform is required")
    PlatformType platform,

    /** API key for platforms that use static keys (Dev.to, Hashnode). */
    String apiKey,

    /** OAuth access token (LinkedIn, Twitter). */
    String accessToken,

    /** OAuth refresh token (LinkedIn, Twitter). */
    String refreshToken,

    /** Token expiry in seconds from now (OAuth platforms). */
    Long expiresInSeconds,

    /** Hashnode or Medium publication ID (if applicable). */
    String publicationId,

    /** Site URL for WordPress/Ghost/Substack integrations. */
    String siteUrl,

    /** Username for WordPress application-password authentication. */
    String username,

    /** Webhook URL for platforms that require an automation bridge, such as Substack. */
    String webhookUrl,

    /** Publication URL for handoff/bridge platforms such as Substack. */
    String publicationUrl
) {}
