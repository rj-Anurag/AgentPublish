package com.project.agent_content.model.entity;

import com.project.agent_content.model.enums.ContentStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * The canonical content entity.
 * Stores the single source-of-truth Markdown content
 * that gets transformed and published to each platform.
 */
@Entity
@Table(name = "openflux_content")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Content {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String title;

    @Column(unique = true, nullable = false)
    private String slug;

    @Column(name = "body_markdown", columnDefinition = "TEXT", nullable = false)
    private String bodyMarkdown;

    @Column(columnDefinition = "TEXT")
    private String excerpt;

    @Column(name = "canonical_url")
    private String canonicalUrl;

    @Column(name = "cover_image_url")
    private String coverImageUrl;

    /** Comma-separated tags stored as a simple string. */
    @Column(name = "tags")
    private String tags;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ContentStatus status = ContentStatus.DRAFT;

    @OneToMany(mappedBy = "content", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<PublishRecord> publishRecords = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    /** Helper to get tags as a list. */
    public List<String> getTagList() {
        if (tags == null || tags.isBlank()) return List.of();
        return List.of(tags.split(","));
    }

    /** Helper to set tags from a list. */
    public void setTagList(List<String> tagList) {
        this.tags = (tagList == null || tagList.isEmpty()) ? null : String.join(",", tagList);
    }
}
