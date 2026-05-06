package com.project.agent_content.controller;

import com.project.agent_content.model.dto.PublishRecordResponse;
import com.project.agent_content.model.dto.PublishRequest;
import com.project.agent_content.model.dto.PublishResponse;
import com.project.agent_content.model.enums.PlatformType;
import com.project.agent_content.model.enums.PublishStatus;
import com.project.agent_content.repository.PublishRecordRepository;
import com.project.agent_content.service.PlatformRegistryService;
import com.project.agent_content.service.PublishOrchestrator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST API for triggering and tracking multi-platform publishing.
 */
@RestController
@RequestMapping("/api/publish")
@RequiredArgsConstructor
@Tag(name = "Publish", description = "Publish content to platforms and track status")
public class PublishController {

    private final PublishOrchestrator orchestrator;
    private final PublishRecordRepository publishRecordRepository;
    private final PlatformRegistryService registryService;

    @PostMapping
    @Operation(summary = "Publish content to one or more platforms",
               description = "Dispatches async publish jobs. Returns immediately with job statuses.")
    public PublishResponse publish(@Valid @RequestBody PublishRequest request) {
        return orchestrator.publishToAll(request.contentId(), request.platforms());
    }

    @GetMapping("/status/{contentId}")
    @Operation(summary = "Get publish status for a content item across all platforms")
    public List<PublishRecordResponse> getStatus(@PathVariable String contentId) {
        return publishRecordRepository.findByContentId(contentId).stream()
                .map(r -> new PublishRecordResponse(
                        r.getId(),
                        r.getPlatform(),
                        r.getStatus(),
                        r.getPlatformPostId(),
                        r.getPlatformUrl(),
                        r.getErrorMessage(),
                        r.getAttemptNumber(),
                        r.getQueuedAt(),
                        r.getPublishedAt()
                ))
                .toList();
    }

    @GetMapping("/failures")
    @Operation(summary = "List all failed publish attempts")
    public List<PublishRecordResponse> getFailures() {
        return publishRecordRepository.findByStatus(PublishStatus.FAILED).stream()
                .map(r -> new PublishRecordResponse(
                        r.getId(),
                        r.getPlatform(),
                        r.getStatus(),
                        r.getPlatformPostId(),
                        r.getPlatformUrl(),
                        r.getErrorMessage(),
                        r.getAttemptNumber(),
                        r.getQueuedAt(),
                        r.getPublishedAt()
                ))
                .toList();
    }

    @PostMapping("/retry/{contentId}/{platform}")
    @Operation(summary = "Retry a failed publish for a specific platform")
    public PublishResponse retry(
            @PathVariable String contentId,
            @PathVariable PlatformType platform) {
        return orchestrator.publishToAll(contentId, java.util.Set.of(platform));
    }

    @GetMapping("/platforms")
    @Operation(summary = "List all registered platform adapters")
    public Map<String, List<String>> listPlatforms() {
        List<String> platforms = registryService.getRegisteredPlatforms().stream()
                .map(PlatformType::getDisplayName)
                .toList();
        return Map.of("registeredPlatforms", platforms);
    }
}
