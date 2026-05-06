package com.project.agent_content.service;

import com.project.agent_content.adapter.PlatformAdapter;
import com.project.agent_content.model.dto.AdapterPublishResult;
import com.project.agent_content.model.dto.PublishResponse;
import com.project.agent_content.model.entity.Content;
import com.project.agent_content.model.entity.PublishRecord;
import com.project.agent_content.model.enums.ContentStatus;
import com.project.agent_content.model.enums.PlatformType;
import com.project.agent_content.model.enums.PublishStatus;
import com.project.agent_content.repository.ContentRepository;
import com.project.agent_content.repository.PublishRecordRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

/**
 * Orchestrates publishing content to multiple platforms.
 *
 * <p>For each target platform, the orchestrator:</p>
 * <ol>
 *   <li>Creates a {@link PublishRecord} in QUEUED state</li>
 *   <li>Dispatches an async task to the publish executor pool</li>
 *   <li>The async task resolves credentials, calls the adapter, and updates the ledger</li>
 *   <li>On failure, retries with exponential backoff up to {@code app.publish.max-retries}</li>
 * </ol>
 */
@Slf4j
@Service
public class PublishOrchestrator {

    private final ContentRepository contentRepository;
    private final PublishRecordRepository publishRecordRepository;
    private final PlatformRegistryService registryService;
    private final CredentialVaultService vaultService;
    private final NotificationService notificationService;

    @Value("${app.publish.max-retries:3}")
    private int maxRetries;

    @Value("${app.publish.retry-delay-ms:2000}")
    private long retryDelayMs;

    public PublishOrchestrator(
            ContentRepository contentRepository,
            PublishRecordRepository publishRecordRepository,
            PlatformRegistryService registryService,
            CredentialVaultService vaultService,
            NotificationService notificationService) {
        this.contentRepository = contentRepository;
        this.publishRecordRepository = publishRecordRepository;
        this.registryService = registryService;
        this.vaultService = vaultService;
        this.notificationService = notificationService;
    }

    /**
     * Trigger publishing to multiple platforms.
     * Creates ledger entries and dispatches async tasks.
     */
    @Transactional
    public PublishResponse publishToAll(String contentId, Set<PlatformType> platforms) {
        Content content = contentRepository.findById(contentId)
                .orElseThrow(() -> new NoSuchElementException("Content not found: " + contentId));

        String userId = content.getUser().getId();
        
        // Validate content is ready
        if (content.getStatus() == ContentStatus.ARCHIVED) {
            throw new IllegalArgumentException("Cannot publish archived content");
        }

        Map<PlatformType, String> jobStatuses = new EnumMap<>(PlatformType.class);

        for (PlatformType platform : platforms) {
            // Check adapter exists
            if (!registryService.isSupported(platform)) {
                jobStatuses.put(platform, "UNSUPPORTED — no adapter registered");
                continue;
            }

            // Check credentials exist
            if (!vaultService.hasCredentials(userId, platform)) {
                jobStatuses.put(platform, "NO_CREDENTIALS — configure via POST /api/credentials");
                continue;
            }

            // Check if already published
            Optional<PublishRecord> existing = publishRecordRepository
                    .findByContentIdAndPlatform(contentId, platform);
            if (existing.isPresent() && existing.get().getStatus() == PublishStatus.PUBLISHED) {
                jobStatuses.put(platform, "ALREADY_PUBLISHED — " + existing.get().getPlatformUrl());
                continue;
            }

            // Create or reset ledger entry
            PublishRecord record = existing.orElse(PublishRecord.builder()
                    .content(content)
                    .platform(platform)
                    .build());
            record.setStatus(PublishStatus.QUEUED);
            record.setErrorMessage(null);
            record.setAttemptNumber(1);
            publishRecordRepository.save(record);

            // Dispatch async publish
            publishAsync(record.getId());

            jobStatuses.put(platform, "QUEUED");
        }

        // Update content status
        content.setStatus(ContentStatus.PUBLISHED);
        contentRepository.save(content);

        return new PublishResponse(contentId,
                "Publish jobs dispatched for " + platforms.size() + " platform(s)",
                jobStatuses);
    }

    /**
     * Async publish task — runs in the "publishExecutor" thread pool.
     * Implements retry with exponential backoff.
     */
    @Async("publishExecutor")
    public void publishAsync(String recordId) {
        PublishRecord record = publishRecordRepository.findById(recordId).orElse(null);
        if (record == null) {
            log.error("PublishRecord not found: {}", recordId);
            return;
        }

        PlatformType platform = record.getPlatform();
        Content content = record.getContent();

        log.info("Publishing '{}' to {} (attempt {})",
                content.getTitle(), platform.getDisplayName(), record.getAttemptNumber());

        // Update status to PUBLISHING
        record.setStatus(PublishStatus.PUBLISHING);
        publishRecordRepository.save(record);

        try {
            PlatformAdapter adapter = registryService.getAdapter(platform);
            String userId = content.getUser().getId();
            Map<String, String> creds = vaultService.getCredentials(userId, platform);

            AdapterPublishResult result = adapter.publish(content, creds);

            if (result.success()) {
                record.setStatus(PublishStatus.PUBLISHED);
                record.setPlatformPostId(result.platformPostId());
                record.setPlatformUrl(result.platformUrl());
                record.setPublishedAt(Instant.now());
                record.setErrorMessage(null);
                publishRecordRepository.save(record);
                notificationService.create(userId, "Post published on " + platform.getDisplayName());

                log.info("✓ Published '{}' to {} → {}",
                        content.getTitle(), platform.getDisplayName(), result.platformUrl());
            } else {
                handleFailure(record, result.error());
            }

        } catch (Exception e) {
            handleFailure(record, e.getMessage());
        }
    }

    /**
     * Handle a failed publish attempt — retry or mark as permanently failed.
     */
    private void handleFailure(PublishRecord record, String error) {
        int attempt = record.getAttemptNumber();
        log.warn("✗ Publish failed for '{}' on {} (attempt {}): {}",
                record.getContent().getTitle(),
                record.getPlatform().getDisplayName(),
                attempt, error);

        if (attempt < maxRetries) {
            record.setStatus(PublishStatus.RETRYING);
            record.setErrorMessage(error);
            record.setAttemptNumber(attempt + 1);
            publishRecordRepository.save(record);

            // Exponential backoff: delay * 2^(attempt-1)
            long delay = retryDelayMs * (1L << (attempt - 1));
            log.info("Retrying {} in {}ms (attempt {})",
                    record.getPlatform().getDisplayName(), delay, attempt + 1);

            try {
                Thread.sleep(delay);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                return;
            }

            publishAsync(record.getId());
        } else {
            record.setStatus(PublishStatus.FAILED);
            record.setErrorMessage(error);
            publishRecordRepository.save(record);
            notificationService.create(record.getContent().getUser().getId(),
                    "Publish failed on " + record.getPlatform().getDisplayName());

            log.error("✗ Permanently failed publishing '{}' to {} after {} attempts",
                    record.getContent().getTitle(),
                    record.getPlatform().getDisplayName(),
                    attempt);
        }
    }
}
