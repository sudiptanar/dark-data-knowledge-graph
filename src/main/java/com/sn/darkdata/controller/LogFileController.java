package com.sn.darkdata.controller;

import com.sn.darkdata.model.LogFileMetadata;
import com.sn.darkdata.service.LogFileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/logs")
public class LogFileController {

    private final LogFileService logFileService;

    public LogFileController(LogFileService logFileService) {
        this.logFileService = logFileService;
    }

    @PostMapping("/upload")
    public ResponseEntity<LogFileMetadata> uploadLogFile(@RequestParam("file") MultipartFile file) {
        try {
            LogFileMetadata saved = logFileService.saveLogFile(file);
            return ResponseEntity.ok(saved);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
