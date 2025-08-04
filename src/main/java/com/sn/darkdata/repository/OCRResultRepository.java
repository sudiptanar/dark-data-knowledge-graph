package com.sn.darkdata.repository;

import com.sn.darkdata.model.OCRResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OCRResultRepository extends JpaRepository<OCRResult, UUID> {
    List<OCRResult> findByFileIdOrderBySourceTypeAscYAscXAsc(UUID fileId);

}
