package org.example.controller;

import org.example.dto.ExtractDataResponse;
import org.example.service.LlmService;
import org.example.service.RedditDataExtractionService;
import org.example.service.RedditProcessingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    private static final Logger log = LoggerFactory.getLogger(ApiController.class);

    private final RedditProcessingService processingService;

    public ApiController(
            RedditProcessingService processingService) {
        this.processingService = processingService;
    }

    @GetMapping("/extract")
    public ResponseEntity<ExtractDataResponse> extractData(){
        try {
            processingService.runPipeline();

            return ResponseEntity.ok(
                    ExtractDataResponse.builder().status(true).build()
            );
        } catch (Exception e) {
            log.error("Extraction failed", e);
            return ResponseEntity.internalServerError()
                    .body(ExtractDataResponse.builder().status(false).build());
        }
    }
}
