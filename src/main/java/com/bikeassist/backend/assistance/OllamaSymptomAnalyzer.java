package com.bikeassist.backend.assistance;

import com.bikeassist.backend.common.IssueSeverity;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestClient;
import org.springframework.beans.factory.annotation.Value;
import java.util.Map;

@Component("ollamaSymptomAnalyzer")
@Primary
public class OllamaSymptomAnalyzer implements SymptomAnalyzer {
    private final RuleBasedSymptomAnalyzer fallbackAnalyzer;
    private final RestClient restClient;
    private final String model;
    private final String promptTemplate;
    
    public OllamaSymptomAnalyzer(@Qualifier("ruleBasedSymptomAnalyzer") RuleBasedSymptomAnalyzer fallbackAnalyzer,
                                 @Value("${ollama.base-url}") String baseUrl,
                                 @Value("${ollama.model}") String model,
                                 @Value("${ollama.triage.prompt-template}") String promptTemplate) {
        this.fallbackAnalyzer = fallbackAnalyzer;
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
        this.model = model;
        this.promptTemplate = promptTemplate;
    }
    @Override
    public IssueSeverity analyzeSeverity(String issueDescription) {
        if(issueDescription == null || issueDescription.trim().isEmpty()) {
            return IssueSeverity.MINOR; // Default to MINOR if description is empty
        }
        String prompt = String.format(promptTemplate, issueDescription);
        try{
            Map<String, Object> requestBody = Map.of(
                "model", model,
                "prompt", prompt,
                "stream", false
            );
            
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restClient.post().uri("/api/generate").body(requestBody).retrieve().body(Map.class);
            if (response != null && response.get("response") != null) {
                String severity = response.get("response").toString().trim().toUpperCase();
                System.out.println("Ollama raw reply: " + severity);
                if (severity.contains("MAJOR")) {
                    return IssueSeverity.MAJOR;
                }
                if (severity.contains("MINOR")) {
                    return IssueSeverity.MINOR;
                }
            }
        }
        catch(Exception e){
            System.out.println("Error calling Ollama API: " + e.getMessage());
        }
        return fallbackAnalyzer.analyzeSeverity(issueDescription);
    }
    
}