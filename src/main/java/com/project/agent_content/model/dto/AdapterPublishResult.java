package com.project.agent_content.model.dto;

/**
 * Internal result object returned by a platform adapter after a publish attempt.
 * Not exposed via the REST API directly.
 */
public record AdapterPublishResult(
    boolean success,
    String platformPostId,
    String platformUrl,
    String error
) {
    public static AdapterPublishResult success(String postId, String url) {
        return new AdapterPublishResult(true, postId, url, null);
    }

    public static AdapterPublishResult failure(String error) {
        return new AdapterPublishResult(false, null, null, error);
    }
}
