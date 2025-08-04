package com.sn.darkdata.repository;

//package com.globalids.darkdata.repository;

import com.sn.darkdata.model.DocumentMetadata;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DocumentRepository extends JpaRepository<DocumentMetadata, UUID> {
}
