package com.bikeassist.backend.chat;

import org.springframework.stereotype.Service;
import com.bikeassist.backend.assistance.ServiceRequestRepository;
import org.springframework.web.client.RestClient;
import org.springframework.beans.factory.annotation.Value;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;
@Service
public class ChatService {
    private final ServiceRequestRepository serviceRequestRepository;
    private final RestClient restClient;
    private final String model;
    private final String systemPrompt;
    
    public ChatService(ServiceRequestRepository serviceRequestRepository,
                       @Value("${ollama.base-url}") String baseUrl,
                       @Value("${ollama.model}") String model,
                       @Value("${ollama.chat.system-prompt}") String systemPrompt) {
        this.serviceRequestRepository = serviceRequestRepository;
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
        this.model = model;
        this.systemPrompt = systemPrompt;
    }
    
    public String chat(Long requestId, String userMessage){
        if(requestId == null || userMessage == null || userMessage.trim().isEmpty()){
            throw new RuntimeException("Request ID and user message must not be null or empty.");
        }
        
        StringBuilder fullSystemPrompt = new StringBuilder(systemPrompt);
        if(requestId != null){
            serviceRequestRepository.findById(requestId).ifPresent(request -> {
                fullSystemPrompt.append("\n\nActive Breakdown Request Context:")
                        .append("\n- Rider: ").append(request.getRiderName())
                        .append("\n- Issue: ").append(request.getIssueDescription())
                        .append("\n- Severity: ").append(request.getIssueSeverity())
                        .append("\n- Service Mode: ").append(request.getServiceMode())
                        .append("\n- Status: ").append(request.getStatus())
                        .append("\n- Extra Charge: ").append(request.getExtraCharge());
            });
        }
        
        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", fullSystemPrompt.toString()));
        messages.add(Map.of("role", "user", "content", userMessage));
        Map<String, Object> requestBody = Map.of(
                "model", model,
                "messages", messages,
                "stream", false
        );
        
        try{
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restClient.post().uri("/api/chat").body(requestBody).retrieve().body(Map.class);
            if(response != null && response.get("message") instanceof Map<?, ?> messageMap){
                Object content = messageMap.get("content");
                if(content != null){
                    return content.toString().trim();
                }
            }
        }
        catch(Exception e){
            System.out.println("Error calling Ollama Chat API: " + e.getMessage());
        }
        return "Sorry, I couldn't process your request at the moment. Please try again later.";
    }
}