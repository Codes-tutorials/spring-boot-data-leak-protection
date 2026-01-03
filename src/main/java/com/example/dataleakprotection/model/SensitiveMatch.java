package com.example.dataleakprotection.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SensitiveMatch {
    private String type;
    private String pattern;
    private String matchedValue;
    private int lineNumber;
    private String context;
}
