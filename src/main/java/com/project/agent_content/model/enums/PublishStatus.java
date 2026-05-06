package com.project.agent_content.model.enums;

/**
 * Status of a single publish attempt to a platform.
 */
public enum PublishStatus {
    QUEUED,
    PUBLISHING,
    PUBLISHED,
    FAILED,
    RETRYING
}
