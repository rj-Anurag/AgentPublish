package com.project.agent_content.model.entity;

import com.project.agent_content.model.enums.PlatformType;
import com.project.agent_content.model.enums.PublishStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

/**
 * Tracks every publish attempt to every platform.
 * This is the "publish ledger" — the single source of truth
 * for what was published where, when, and whether it succeeded.
 */
@Entity
@Table(
    name = "openflux_publish_record",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"content_id", "platform"},
        name = "uq_content_platform"
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PublishRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "content_id", nullable = false)
    private Content content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PlatformType platform;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PublishStatus status = PublishStatus.QUEUED;

    /** The ID returned by the platform after successful publish. */
    @Column(name = "platform_post_id")
    private String platformPostId;

    /** The live URL on the platform. */
    @Column(name = "platform_url")
    private String platformUrl;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "attempt_number")
    @Builder.Default
    private int attemptNumber = 1;

    @CreationTimestamp
    @Column(name = "queued_at", updatable = false)
    private Instant queuedAt;

    @Column(name = "published_at")
    private Instant publishedAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
}
