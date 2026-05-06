package com.project.agent_content.model.enums;

/**
 * Supported publishing platforms.
 * Each value maps to a registered {@link com.project.agent_content.adapter.PlatformAdapter}.
 */
public enum PlatformType {
    DEVTO("Dev.to"),
    HASHNODE("Hashnode"),
    LINKEDIN("LinkedIn"),
    TWITTER("X / Twitter"),
    MEDIUM("Medium"),
    SUBSTACK("Substack"),
    WORDPRESS("WordPress"),
    GHOST("Ghost");

    private final String displayName;

    PlatformType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
