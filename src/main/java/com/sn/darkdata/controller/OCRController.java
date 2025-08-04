package com.sn.darkdata.controller;

import com.sn.darkdata.model.DocumentMetadata;
import com.sn.darkdata.model.ImageMetadata;
import com.sn.darkdata.model.OCRResult;
import com.sn.darkdata.service.DocumentService;
import com.sn.darkdata.service.ImageService;
import com.sn.darkdata.service.OCRService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/ocr")
public class OCRController {
    private final OCRService ocrService;
    private final DocumentService documentService;
    private final ImageService imageService;

    public OCRController(OCRService ocrService, DocumentService documentService, ImageService imageService) {
        this.ocrService = ocrService;
        this.documentService = documentService;
        this.imageService = imageService;
    }

    @PostMapping("/image/{id}")
    public ResponseEntity<List<OCRResult>> processImage(@PathVariable UUID id) {
        // This assumes you already have the image stored locally
        ImageMetadata imageMetadataById = imageService.getImageMetadataById(id);
        File imageFile = new File(imageMetadataById.getFilePath()); // or retrieve from metadata
        if (!imageFile.exists()) return ResponseEntity.notFound().build();

        List<OCRResult> results = ocrService.processImage(id, imageFile);
        return ResponseEntity.ok(results);
    }

    @PostMapping("/pdf/{id}")
    public ResponseEntity<List<OCRResult>> processPdf(@PathVariable UUID id) {
        DocumentMetadata documentById = documentService.getDocumentMetadataById(id);
        File pdfFile = new File(documentById.getFilePath()); // or lookup from metadata
        if (!pdfFile.exists()) return ResponseEntity.notFound().build();

        List<OCRResult> results = ocrService.processPdf(id, pdfFile);
        return ResponseEntity.ok(results);
    }

}
