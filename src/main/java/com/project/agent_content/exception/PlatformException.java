package com.project.agent_content.exception;

import com.project.agent_content.model.enums.PlatformType;

/**
 * Thrown when a platform adapter encounters an error during publish,
 * credential validation, or content transformation.
 */
public class PlatformException extends RuntimeException {

    private final PlatformType platform;

    public PlatformException(PlatformType platform, String message) {
        super("[" + platform.getDisplayName() + "] " + message);
        this.platform = platform;
    }

    public PlatformException(PlatformType platform, String message, Throwable cause) {
        super("[" + platform.getDisplayName() + "] " + message, cause);
        this.platform = platform;
    }

    public PlatformType getPlatform() {
        return platform;
    }
}
