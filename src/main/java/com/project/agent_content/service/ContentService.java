package com.project.agent_content.service;

import com.project.agent_content.model.dto.ContentRequest;
import com.project.agent_content.model.dto.ContentResponse;
import com.project.agent_content.model.dto.PublishRecordResponse;
import com.project.agent_content.model.entity.Content;
import com.project.agent_content.model.enums.ContentStatus;
import com.project.agent_content.repository.ContentRepository;
import com.project.agent_content.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * CRUD service for canonical content management.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContentService {

    private final ContentRepository contentRepository;
    private final UserRepository userRepository;
    private final ContentTransformerService transformerService;

    @Transactional
    public ContentResponse create(String userId, ContentRequest request) {
        String slug = transformerService.generateSlug(request.title());

        // Ensure unique slug
        String uniqueSlug = slug;
        int counter = 1;
        while (contentRepository.existsBySlug(uniqueSlug)) {
            uniqueSlug = slug + "-" + counter++;
        }

        Content content = Content.builder()
                .user(userRepository.getReferenceById(userId))
                .title(request.title())
                .slug(uniqueSlug)
                .bodyMarkdown(request.bodyMarkdown())
                .excerpt(request.excerpt() != null
                        ? request.excerpt()
                        : transformerService.extractExcerpt(request.bodyMarkdown(), 200))
                .canonicalUrl(request.canonicalUrl())
                .coverImageUrl(request.coverImageUrl())
                .status(ContentStatus.DRAFT)
                .build();
        content.setTagList(request.tags());

        Content saved = contentRepository.save(content);
        log.info("Created content: {} (slug: {}) for User: {}", saved.getTitle(), saved.getSlug(), userId);
        return toResponse(saved);
    }

    @Transactional
    public ContentResponse update(String id, String userId, ContentRequest request) {
        Content content = contentRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NoSuchElementException("Content not found: " + id));

        content.setTitle(request.title());
        content.setBodyMarkdown(request.bodyMarkdown());
        content.setExcerpt(request.excerpt() != null
                ? request.excerpt()
                : transformerService.extractExcerpt(request.bodyMarkdown(), 200));
        content.setCanonicalUrl(request.canonicalUrl());
        content.setCoverImageUrl(request.coverImageUrl());
        content.setTagList(request.tags());

        Content saved = contentRepository.save(content);
        log.info("Updated content: {} for User: {}", saved.getTitle(), userId);
        return toResponse(saved);
    }

    @Transactional
    public ContentResponse updateStatus(String id, String userId, ContentStatus status) {
        Content content = contentRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NoSuchElementException("Content not found: " + id));
        content.setStatus(status);
        return toResponse(contentRepository.save(content));
    }

    public ContentResponse getById(String id, String userId) {
        Content content = contentRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NoSuchElementException("Content not found: " + id));
        return toResponse(content);
    }

    public List<ContentResponse> listAll(String userId) {
        return contentRepository.findByUserId(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<ContentResponse> listByStatus(String userId, ContentStatus status) {
        return contentRepository.findByUserIdAndStatus(userId, status).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void delete(String id, String userId) {
        if (!contentRepository.existsByIdAndUserId(id, userId)) {
            throw new NoSuchElementException("Content not found: " + id);
        }
        contentRepository.deleteById(id);
        log.info("Deleted content: {} for User: {}", id, userId);
    }

    // ── Mapping ────────────────────────────────────────────────

    private ContentResponse toResponse(Content content) {
        List<PublishRecordResponse> records = content.getPublishRecords().stream()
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

        return new ContentResponse(
                content.getId(),
                content.getTitle(),
                content.getSlug(),
                content.getBodyMarkdown(),
                content.getExcerpt(),
                content.getCanonicalUrl(),
                content.getCoverImageUrl(),
                content.getTagList(),
                content.getStatus(),
                records,
                content.getCreatedAt(),
                content.getUpdatedAt()
        );
    }
}
