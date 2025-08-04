package com.sn.darkdata.service;

import com.sn.darkdata.config.StorageConfig;
import com.sn.darkdata.model.DocumentMetadata;
import com.sn.darkdata.model.ImageMetadata;
import com.sn.darkdata.repository.ImageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ImageService {

    private final ImageRepository imageRepository;
    private final StorageConfig storageConfig;

    public ImageService(ImageRepository imageRepository, StorageConfig storageConfig) {
        this.imageRepository = imageRepository;
        this.storageConfig = storageConfig;
    }

    public ImageMetadata getImageMetadataById(UUID id) {
        return imageRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Image with with ID " + id + " not found"));
    }

    private static final List<String> ALLOWED_TYPES = List.of("image/jpeg", "image/png", "image/tiff");

    public ImageMetadata saveImage(MultipartFile file) throws IOException {
        String originalName = file.getOriginalFilename();
        String contentType = file.getContentType();
        long size = file.getSize();

        // Validate type
        if (!ALLOWED_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("Only JPG, PNG, and TIFF images are allowed");
        }

        // Save image in bucket
        Path bucketPath = storageConfig.getUploadPath().resolve("images");
        Files.createDirectories(bucketPath);

        UUID uuid = UUID.randomUUID();
        String storedFileName = uuid + "_" + originalName;

        Path targetPath = bucketPath.resolve(storedFileName);
        Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

        // Save metadata
        ImageMetadata metadata = new ImageMetadata();
        metadata.setId(uuid);
        metadata.setOriginalFileName(originalName);
        metadata.setStoredFileName(storedFileName);
        metadata.setFilePath(targetPath.toString());
        metadata.setContentType(contentType);
        metadata.setSize(size);
        metadata.setUploadTime(LocalDateTime.now());

        return imageRepository.save(metadata);
    }

//    private String getExtension(String fileName) {
//        int index = fileName.lastIndexOf(".");
//        return (index > 0) ? fileName.substring(index) : "";
//    }
}
