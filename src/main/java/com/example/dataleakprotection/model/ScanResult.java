package com.example.dataleakprotection.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScanResult {
    private String fileName;
    private boolean hasSensitiveInfo;
    private List<SensitiveMatch> matches;
    private String extractedText;
    private long scanDurationMs;
    private String status;
}
