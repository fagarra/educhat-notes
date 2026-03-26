package com.tecnocomfenalco.educhatnotes.controller;

import com.tecnocomfenalco.educhatnotes.dto.ChatRequestDto;
import com.tecnocomfenalco.educhatnotes.dto.ChatResponseDto;
import com.tecnocomfenalco.educhatnotes.service.ChatbotService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/chat")
public class ChatController {

    private final ChatbotService chatbotService;

    public ChatController(ChatbotService chatbotService) {
        this.chatbotService = chatbotService;
    }

    @GetMapping
    public String chatPage() {
        return "chat/chat";
    }

    @PostMapping("/ask")
    @ResponseBody
    public ResponseEntity<ChatResponseDto> ask(@RequestBody ChatRequestDto request) {
        if (request == null || request.getQuestion() == null || request.getQuestion().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(new ChatResponseDto("La pregunta no puede estar vacía.", "DESCONOCIDA", false));
        }

        return ResponseEntity.ok(chatbotService.ask(request.getQuestion()));
    }
}