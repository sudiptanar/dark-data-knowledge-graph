package com.sn.darkdata.controller;

import com.sn.darkdata.model.LogEvent;
import com.sn.darkdata.model.LogFileMetadata;
import com.sn.darkdata.service.LogFileService;
import com.sn.darkdata.service.LogPatternService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/logs")
public class LogEventController {

    private final LogPatternService logPatternService;
    private final LogFileService logFileService;
    public LogEventController(LogPatternService logPatternService, LogFileService logFileService) {
        this.logPatternService = logPatternService;
        this.logFileService = logFileService;
    }

    @PostMapping("/process/{fileId}")
    public ResponseEntity<List<LogEvent>> processLogs(
            @PathVariable UUID fileId
    ) {
        try {
            LogFileMetadata logMetadataById = logFileService.getLogMetadataById(fileId);
            String logType = logMetadataById.getLogType();

            List<String> lines = new ArrayList<>();
            List<LogEvent> events = new ArrayList<>();
            try (BufferedReader br = new BufferedReader(new FileReader(logMetadataById.getFilePath()))) {
                String line;
                while ((line = br.readLine()) != null) {
                    lines.add(line);
                    if (lines.size() == 1000) {
                        events.addAll(logPatternService.extractEvents(fileId, logType, lines));
                        lines.clear();
                    }
                }
                if (!lines.isEmpty()) {
                    events.addAll(logPatternService.extractEvents(fileId, logType, lines));
                    lines.clear();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            return ResponseEntity.ok(events);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
