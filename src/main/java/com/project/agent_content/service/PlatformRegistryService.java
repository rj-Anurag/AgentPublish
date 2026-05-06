package com.project.agent_content.service;

import com.project.agent_content.adapter.PlatformAdapter;
import com.project.agent_content.model.enums.PlatformType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Auto-discovers all {@link PlatformAdapter} beans and provides
 * a registry for looking them up by {@link PlatformType}.
 *
 * <p>Adding a new platform is zero-config: just create a new
 * {@code @Component} implementing {@link PlatformAdapter} and it
 * will be automatically registered here via Spring's dependency injection.</p>
 */
@Slf4j
@Service
public class PlatformRegistryService {

    private final Map<PlatformType, PlatformAdapter> adapters = new EnumMap<>(PlatformType.class);

    /**
     * Spring injects all PlatformAdapter beans via constructor injection.
     */
    public PlatformRegistryService(List<PlatformAdapter> adapterList) {
        for (PlatformAdapter adapter : adapterList) {
            adapters.put(adapter.getPlatformType(), adapter);
            log.info("Registered platform adapter: {}", adapter.getPlatformType().getDisplayName());
        }
        log.info("Total platform adapters registered: {}", adapters.size());
    }

    /**
     * Get the adapter for a specific platform.
     * @throws NoSuchElementException if no adapter is registered
     */
    public PlatformAdapter getAdapter(PlatformType platform) {
        PlatformAdapter adapter = adapters.get(platform);
        if (adapter == null) {
            throw new NoSuchElementException("No adapter registered for platform: " + platform);
        }
        return adapter;
    }

    /**
     * List all registered platform types.
     */
    public List<PlatformType> getRegisteredPlatforms() {
        return List.copyOf(adapters.keySet());
    }

    /**
     * Check if an adapter exists for a platform.
     */
    public boolean isSupported(PlatformType platform) {
        return adapters.containsKey(platform);
    }
}
