package com.sn.darkdata.repository;

import com.sn.darkdata.model.NlpEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface NlpEntityRepository extends JpaRepository<NlpEntity, UUID> {
    List<NlpEntity> findByFileId(UUID fileId);
}
