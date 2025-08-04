package com.sn.darkdata.controller;

import com.sn.darkdata.dto.NlpResult;
import com.sn.darkdata.service.NlpService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/nlp")
public class NlpController {

    private final NlpService nlpService;

    public NlpController(NlpService nlpService) {
        this.nlpService = nlpService;
    }

    // Sample OCR integration: fileId is used to look up raw OCR text (to be implemented)
    @PostMapping("/analyze/{fileId}")
    public ResponseEntity<NlpResult> analyzeText(@PathVariable UUID fileId, @RequestBody String text) {
        try {
            NlpResult result = nlpService.processText(fileId, text);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/from-ocr/{fileId}")
    public ResponseEntity<NlpResult> analyzeFromOcr(@PathVariable UUID fileId) {
        try {
            NlpResult result = nlpService.processFromOcr(fileId);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

}
