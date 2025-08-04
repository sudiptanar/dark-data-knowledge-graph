package com.sn.darkdata.repository;

import com.sn.darkdata.model.LogFileMetadata;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface LogFileRepository extends JpaRepository<LogFileMetadata, UUID> {
}
