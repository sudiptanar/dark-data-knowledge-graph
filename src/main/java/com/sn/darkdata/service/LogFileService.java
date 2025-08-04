package com.sn.darkdata.service;

import com.sn.darkdata.config.StorageConfig;
import com.sn.darkdata.model.ImageMetadata;
import com.sn.darkdata.model.LogFileMetadata;
import com.sn.darkdata.repository.LogFileRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class LogFileService {

    private final LogFileRepository repository;
    private final StorageConfig storageConfig;

    public LogFileService(LogFileRepository repository, StorageConfig storageConfig) {
        this.repository = repository;
        this.storageConfig = storageConfig;
    }

    public LogFileMetadata getLogMetadataById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Log file with ID " + id + " not found"));
    }

    public LogFileMetadata saveLogFile(MultipartFile file) throws IOException {
        String fileName = file.getOriginalFilename();
        String contentType = file.getContentType();
        long size = file.getSize();

        // Validate extension
        if (!fileName.endsWith(".log") && !fileName.endsWith(".txt")) {
            throw new IllegalArgumentException("Only .log and .txt files are supported");
        }

        // Infer log type
        String logType = fileName.toLowerCase().contains("apache") ? "apache" : "custom";

        // Save file to disk
        Path uploadPath = storageConfig.getUploadPath().resolve("logs");
        Files.createDirectories(uploadPath);

        UUID uuid = UUID.randomUUID();
        String storedName = uuid + "_" + fileName;
        Path filePath = uploadPath.resolve(storedName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Save metadata
        LogFileMetadata metadata = new LogFileMetadata();
        metadata.setId(uuid);
        metadata.setFileName(fileName);
        metadata.setStoredFileName(storedName);
        metadata.setFilePath(filePath.toString());
        metadata.setSize(size);
        metadata.setContentType(contentType);
        metadata.setLogType(logType);
        metadata.setUploadTime(LocalDateTime.now());

        return repository.save(metadata);
    }
}
