package com.example.dataleakprotection.controller;

import com.example.dataleakprotection.model.ScanResult;
import com.example.dataleakprotection.service.SensitiveInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Slf4j
@RestController
@RequestMapping("/api/scan")
@CrossOrigin(origins = "*")
public class FileController {

    private final SensitiveInfoService sensitiveInfoService;
    private final List<ScanResult> scanHistory = Collections.synchronizedList(new ArrayList<>());

    @Autowired
    public FileController(SensitiveInfoService sensitiveInfoService) {
        this.sensitiveInfoService = sensitiveInfoService;
    }

    @PostMapping("/file")
    public ResponseEntity<ScanResult> scanFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        try {
            log.info("Scanning file: {}", file.getOriginalFilename());
            ScanResult result = sensitiveInfoService.scanFile(file);
            scanHistory.add(result);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error processing file: {}", file.getOriginalFilename(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/files")
    public ResponseEntity<List<ScanResult>> scanMultipleFiles(@RequestParam("files") MultipartFile[] files) {
        if (files.length == 0) {
            return ResponseEntity.badRequest().build();
        }

        List<ScanResult> results = new ArrayList<>();
        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                try {
                    log.info("Scanning file: {}", file.getOriginalFilename());
                    ScanResult result = sensitiveInfoService.scanFile(file);
                    results.add(result);
                    scanHistory.add(result);
                } catch (Exception e) {
                    log.error("Error processing file: {}", file.getOriginalFilename(), e);
                }
            }
        }

        return ResponseEntity.ok(results);
    }

    @GetMapping("/history")
    public ResponseEntity<List<ScanResult>> getScanHistory() {
        return ResponseEntity.ok(scanHistory);
    }

    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Long>> getStatistics() {
        Map<String, Long> stats = sensitiveInfoService.getStatistics(scanHistory);
        return ResponseEntity.ok(stats);
    }

    @DeleteMapping("/history")
    public ResponseEntity<Void> clearHistory() {
        scanHistory.clear();
        log.info("Scan history cleared");
        return ResponseEntity.ok().build();
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Data Leak Protection System");
        response.put("version", "1.0.0");
        return ResponseEntity.ok(response);
    }
}
