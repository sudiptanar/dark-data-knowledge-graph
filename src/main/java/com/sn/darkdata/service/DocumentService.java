package com.sn.darkdata.service;

import com.sn.darkdata.config.StorageConfig;
import com.sn.darkdata.model.DocumentMetadata;
import com.sn.darkdata.repository.DocumentRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final StorageConfig storageConfig;

    public DocumentService(DocumentRepository documentRepository, StorageConfig storageConfig) {
        this.documentRepository = documentRepository;
        this.storageConfig = storageConfig;
    }

    public DocumentMetadata getDocumentMetadataById(UUID id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Document with ID " + id + " not found"));
    }


    public DocumentMetadata storeFile(MultipartFile file) throws IOException {
        String originalFileName = file.getOriginalFilename();
        String contentType = file.getContentType();
        long size = file.getSize();

        // Create target directory
        Path uploadPath = storageConfig.getUploadPath().resolve("documents");
        Files.createDirectories(uploadPath);

        // Unique file name to avoid collisions
        UUID uuid = UUID.randomUUID();
        String savedFileName = uuid + "_" + originalFileName;
        Path filePath = uploadPath.resolve(savedFileName);

        // Save file to disk
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Save metadata to DB
        DocumentMetadata metadata = new DocumentMetadata();
        metadata.setId(uuid);
        metadata.setFileName(originalFileName);
        metadata.setStoredFileName(savedFileName);
        metadata.setFilePath(filePath.toString());
        metadata.setContentType(contentType);
        metadata.setSize(size);
        metadata.setUploadTime(LocalDateTime.now());


        return documentRepository.save(metadata);
    }
}
