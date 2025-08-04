package com.sn.darkdata.repository;

import com.sn.darkdata.model.ImageMetadata;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ImageRepository extends JpaRepository<ImageMetadata, UUID> {
}
