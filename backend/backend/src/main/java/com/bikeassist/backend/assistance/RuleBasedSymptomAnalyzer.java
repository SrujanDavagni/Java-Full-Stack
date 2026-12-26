package com.bikeassist.backend.assistance;

import org.springframework.stereotype.Component;
import com.bikeassist.backend.common.IssueSeverity;

import java.util.Arrays;
import java.util.List;

@Component("ruleBasedSymptomAnalyzer")
public class RuleBasedSymptomAnalyzer implements SymptomAnalyzer {
    private static final List<String> MAJOR_KEYWORDS = Arrays.asList(
            "accident", "crash", "seized", "smoke", "fire",
            "frame bent", "broken axle", "major leak", "engine dead",
            "blowout", "rim bent", "vibrated and stopped"
    );
    
    @Override
    public IssueSeverity analyzeSeverity(String issueDescription) {
        if(issueDescription == null || issueDescription.trim().isEmpty()) {
            return IssueSeverity.MINOR; // Default to MINOR if description is empty
        }
        
        String text = issueDescription.toLowerCase();
        for (String keyword : MAJOR_KEYWORDS) {
            if (text.contains(keyword)) {
                return IssueSeverity.MAJOR;
            }
        }
        return IssueSeverity.MINOR;
    }
}