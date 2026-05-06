package com.project.agent_content.repository;

import com.project.agent_content.model.entity.Content;
import com.project.agent_content.model.enums.ContentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContentRepository extends JpaRepository<Content, String> {

    Optional<Content> findBySlug(String slug);

    Optional<Content> findByIdAndUserId(String id, String userId);

    List<Content> findByUserId(String userId);

    long countByUserId(String userId);

    List<Content> findByUserIdAndStatus(String userId, ContentStatus status);

    boolean existsBySlug(String slug);

    boolean existsByIdAndUserId(String id, String userId);
}
