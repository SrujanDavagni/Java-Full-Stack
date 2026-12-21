package com.bikeassist.backend.chat;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    private final ChatService chatService;
    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }
    
    @PostMapping
    public Map<String, String> chat(@RequestBody Map<String, String> body) {
        Long requestId = null;
        if(body.get("requestId") != null){
            requestId = Long.valueOf(body.get("requestId").toString());
        }
        String userMessage = body.get("message") != null ? body.get("message").toString() : "";
        String aiResponse = chatService.chat(requestId, userMessage);
        return Map.of("response", aiResponse);
    }
}