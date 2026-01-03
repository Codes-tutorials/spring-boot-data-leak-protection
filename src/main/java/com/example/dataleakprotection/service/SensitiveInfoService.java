package com.example.dataleakprotection.service;

import com.example.dataleakprotection.model.SensitiveMatch;
import com.example.dataleakprotection.model.ScanResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
public class SensitiveInfoService {

    private final Tika tika = new Tika();
    private final Map<String, Pattern> sensitivePatterns;

    public SensitiveInfoService() {
        this.sensitivePatterns = initializeSensitivePatterns();
    }

    private Map<String, Pattern> initializeSensitivePatterns() {
        Map<String, Pattern> patterns = new LinkedHashMap<>();

        // ID Card patterns (Chinese format: 18 digits)
        patterns.put("ID_CARD", Pattern.compile("\\b\\d{17}[\\dXx]\\b"));

        // Credit Card patterns (16 digits)
        patterns.put("CREDIT_CARD", Pattern.compile("\\b(?:\\d{4}[-\\s]?){3}\\d{4}\\b"));

        // Phone Number patterns (various formats)
        patterns.put("PHONE_NUMBER", Pattern.compile("\\b(?:\\+?86)?1[3-9]\\d{9}\\b"));

        // Email patterns
        patterns.put("EMAIL", Pattern.compile("\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Z|a-z]{2,}\\b"));

        // Bank Account patterns (10-20 digits)
        patterns.put("BANK_ACCOUNT", Pattern.compile("\\b\\d{10,20}\\b"));

        // Social Security Number patterns
        patterns.put("SSN", Pattern.compile("\\b\\d{3}-\\d{2}-\\d{4}\\b"));

        // Passport patterns
        patterns.put("PASSPORT", Pattern.compile("\\b[A-Z]{1,2}\\d{6,9}\\b"));

        // API Key patterns
        patterns.put("API_KEY", Pattern.compile("(?i)(api[_-]?key|apikey|access[_-]?token)\\s*[:=]\\s*[\\w-]{20,}"));

        // Password patterns (common keywords)
        patterns.put("PASSWORD", Pattern.compile("(?i)(password|passwd|pwd)\\s*[:=]\\s*[^\\s]+"));

        // IP Address patterns
        patterns.put("IP_ADDRESS", Pattern.compile("\\b(?:\\d{1,3}\\.){3}\\d{1,3}\\b"));

        return patterns;
    }

    public ScanResult scanFile(MultipartFile file) {
        long startTime = System.currentTimeMillis();
        ScanResult.ScanResultBuilder resultBuilder = ScanResult.builder()
                .fileName(file.getOriginalFilename());

        try {
            String extractedText = extractTextFromFile(file);
            List<SensitiveMatch> matches = detectSensitiveInfo(extractedText);

            long duration = System.currentTimeMillis() - startTime;

            return resultBuilder
                    .extractedText(extractedText)
                    .matches(matches)
                    .hasSensitiveInfo(!matches.isEmpty())
                    .scanDurationMs(duration)
                    .status(matches.isEmpty() ? "SAFE" : "SENSITIVE_INFO_DETECTED")
                    .build();

        } catch (IOException | TikaException e) {
            log.error("Error scanning file: {}", file.getOriginalFilename(), e);
            long duration = System.currentTimeMillis() - startTime;
            return resultBuilder
                    .matches(new ArrayList<>())
                    .hasSensitiveInfo(false)
                    .scanDurationMs(duration)
                    .status("ERROR: " + e.getMessage())
                    .build();
        }
    }

    private String extractTextFromFile(MultipartFile file) throws IOException, TikaException {
        try (InputStream inputStream = file.getInputStream()) {
            String text = tika.parseToString(inputStream);
            log.info("Successfully extracted text from file: {}", file.getOriginalFilename());
            return text;
        }
    }

    private List<SensitiveMatch> detectSensitiveInfo(String text) {
        List<SensitiveMatch> matches = new ArrayList<>();
        String[] lines = text.split("\n");

        for (int lineNum = 0; lineNum < lines.length; lineNum++) {
            String line = lines[lineNum];

            for (Map.Entry<String, Pattern> entry : sensitivePatterns.entrySet()) {
                String patternType = entry.getKey();
                Pattern pattern = entry.getValue();
                Matcher matcher = pattern.matcher(line);

                while (matcher.find()) {
                    String matchedValue = matcher.group();
                    String context = getContext(line, matcher.start(), matcher.end());

                    SensitiveMatch match = SensitiveMatch.builder()
                            .type(patternType)
                            .pattern(pattern.pattern())
                            .matchedValue(maskSensitiveValue(matchedValue, patternType))
                            .lineNumber(lineNum + 1)
                            .context(context)
                            .build();

                    matches.add(match);
                    log.warn("Detected {} at line {}: {}", patternType, lineNum + 1, maskSensitiveValue(matchedValue, patternType));
                }
            }
        }

        return matches;
    }

    private String getContext(String line, int start, int end) {
        int contextStart = Math.max(0, start - 20);
        int contextEnd = Math.min(line.length(), end + 20);
        return line.substring(contextStart, contextEnd).trim();
    }

    private String maskSensitiveValue(String value, String type) {
        if (value == null || value.isEmpty()) {
            return value;
        }

        return switch (type) {
            case "ID_CARD" -> value.substring(0, 6) + "****" + value.substring(value.length() - 4);
            case "CREDIT_CARD" -> "****-****-****-" + value.substring(value.length() - 4);
            case "PHONE_NUMBER" -> value.substring(0, 3) + "****" + value.substring(value.length() - 4);
            case "EMAIL" -> {
                int atIndex = value.indexOf('@');
                yield value.substring(0, 1) + "****" + value.substring(atIndex);
            }
            case "BANK_ACCOUNT" -> "****" + value.substring(value.length() - 4);
            case "SSN" -> "***-**-" + value.substring(value.length() - 4);
            case "PASSPORT" -> value.substring(0, 2) + "****" + value.substring(value.length() - 2);
            case "API_KEY", "PASSWORD" -> "****[REDACTED]****";
            default -> "****[REDACTED]****";
        };
    }

    public Map<String, Long> getStatistics(List<ScanResult> results) {
        Map<String, Long> stats = new HashMap<>();

        long totalScans = results.size();
        long safeFiles = results.stream().filter(r -> !r.isHasSensitiveInfo()).count();
        long riskyFiles = totalScans - safeFiles;

        stats.put("totalScans", totalScans);
        stats.put("safeFiles", safeFiles);
        stats.put("riskyFiles", riskyFiles);
        stats.put("avgScanTime", results.stream().mapToLong(ScanResult::getScanDurationMs).average().orElse(0));

        return stats;
    }
}
