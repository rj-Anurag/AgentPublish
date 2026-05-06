package com.project.agent_content.repository;

import com.project.agent_content.model.entity.PlatformCredential;
import com.project.agent_content.model.enums.PlatformType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PlatformCredentialRepository extends JpaRepository<PlatformCredential, String> {

    Optional<PlatformCredential> findByUserIdAndPlatform(String userId, PlatformType platform);

    boolean existsByUserIdAndPlatform(String userId, PlatformType platform);

    void deleteByUserIdAndPlatform(String userId, PlatformType platform);
}
