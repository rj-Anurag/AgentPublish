package com.project.agent_content.model.entity;

import com.project.agent_content.model.enums.PlatformType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

/**
 * Stores encrypted platform credentials (API keys, OAuth tokens).
 * The {@code credentialData} field is AES-256-GCM encrypted at rest.
 */
@Entity
@Table(name = "openflux_platform_credential", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "platform"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlatformCredential {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PlatformType platform;

    /**
     * Encrypted JSON blob containing the credential(s).
     * Structure varies per platform:
     *   Dev.to / Hashnode: {"apiKey": "..."}
     *   LinkedIn / Twitter: {"accessToken": "...", "refreshToken": "...", "expiresAt": "..."}
     */
    @Column(name = "credential_data", columnDefinition = "TEXT", nullable = false)
    private String credentialData;

    /** When the OAuth access token expires (null for API-key platforms). */
    @Column(name = "expires_at")
    private Instant expiresAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
}
