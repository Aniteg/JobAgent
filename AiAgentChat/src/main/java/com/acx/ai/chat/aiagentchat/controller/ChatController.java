package com.acx.ai.chat.aiagentchat.controller;


import com.acx.ai.chat.aiagentchat.service.DeepSeekQAService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final DeepSeekQAService chatService;

    public ChatController(DeepSeekQAService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/ask")
    public String ask(@RequestParam String question) {
        return chatService.ask(question);
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@RequestParam String question) {
        return chatService.askStream(question);
    }
}