package com.project.agent_content.repository;

import com.project.agent_content.model.entity.PublishRecord;
import com.project.agent_content.model.enums.PlatformType;
import com.project.agent_content.model.enums.PublishStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface PublishRecordRepository extends JpaRepository<PublishRecord, String> {

    List<PublishRecord> findByContentId(String contentId);

    List<PublishRecord> findByContentUserId(String userId);

    Optional<PublishRecord> findByContentIdAndPlatform(String contentId, PlatformType platform);

    List<PublishRecord> findByStatus(PublishStatus status);

    List<PublishRecord> findByStatusAndUpdatedAtAfter(PublishStatus status, Instant since);
}
