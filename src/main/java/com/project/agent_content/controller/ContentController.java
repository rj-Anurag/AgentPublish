package com.project.agent_content.controller;

import com.project.agent_content.model.dto.ContentRequest;
import com.project.agent_content.model.dto.ContentResponse;
import com.project.agent_content.model.enums.ContentStatus;
import com.project.agent_content.service.ContentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST API for managing canonical content (CRUD).
 */
@RestController
@RequestMapping("/api/content")
@RequiredArgsConstructor
@Tag(name = "Content", description = "Create, read, update, delete content drafts")
public class ContentController {

    private final ContentService contentService;
    private final com.project.agent_content.util.SecurityUtils securityUtils;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new content draft")
    public ContentResponse create(@Valid @RequestBody ContentRequest request) {
        String userId = securityUtils.getCurrentUserId();
        return contentService.create(userId, request);
    }

    @GetMapping
    @Operation(summary = "List all content")
    public List<ContentResponse> listAll(
            @RequestParam(required = false) ContentStatus status) {
        String userId = securityUtils.getCurrentUserId();
        if (status != null) {
            return contentService.listByStatus(userId, status);
        }
        return contentService.listAll(userId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get content by ID")
    public ContentResponse getById(@PathVariable String id) {
        String userId = securityUtils.getCurrentUserId();
        return contentService.getById(id, userId);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update existing content")
    public ContentResponse update(
            @PathVariable String id,
            @Valid @RequestBody ContentRequest request) {
        String userId = securityUtils.getCurrentUserId();
        return contentService.update(id, userId, request);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update content status (DRAFT, READY, PUBLISHED, ARCHIVED)")
    public ContentResponse updateStatus(
            @PathVariable String id,
            @RequestParam ContentStatus status) {
        String userId = securityUtils.getCurrentUserId();
        return contentService.updateStatus(id, userId, status);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete content")
    public void delete(@PathVariable String id) {
        String userId = securityUtils.getCurrentUserId();
        contentService.delete(id, userId);
    }
}
