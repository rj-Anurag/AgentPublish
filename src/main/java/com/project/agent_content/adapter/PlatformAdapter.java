package com.project.agent_content.adapter;

import com.project.agent_content.model.dto.AdapterPublishResult;
import com.project.agent_content.model.dto.PlatformCapabilities;
import com.project.agent_content.model.entity.Content;
import com.project.agent_content.model.enums.PlatformType;

import java.util.Map;

/**
 * Contract that every platform adapter must implement.
 *
 * <p>Adding a new platform is as simple as creating a new Spring
 * {@code @Component} implementing this interface — the
 * {@link com.project.agent_content.service.PlatformRegistryService}
 * auto-discovers all implementations.</p>
 */
public interface PlatformAdapter {

    /** The platform this adapter handles. */
    PlatformType getPlatformType();

    /** Describe this platform's content capabilities/limits. */
    PlatformCapabilities getCapabilities();

    /**
     * Validate that the provided credentials are functional.
     * @param decryptedCredentials the decrypted JSON map of credential fields
     * @return true if the platform accepted the credentials
     */
    boolean validateCredentials(Map<String, String> decryptedCredentials);

    /**
     * Publish content to the platform.
     * @param content the canonical content entity
     * @param decryptedCredentials the decrypted credentials for this platform
     * @return the result of the publish attempt
     */
    AdapterPublishResult publish(Content content, Map<String, String> decryptedCredentials);
}
