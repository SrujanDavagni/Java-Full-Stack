package com.bikeassist.backend.assistance;

import com.bikeassist.backend.common.IssueSeverity;

public interface SymptomAnalyzer {
    IssueSeverity analyzeSeverity(String issueDescription);
}