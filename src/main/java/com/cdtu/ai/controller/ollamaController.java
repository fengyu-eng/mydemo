package com.cdtu.ai.controller;

import com.cdtu.ai.service.OllamaService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.ChatResponse;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/ollama")
public class ollamaController {
    @Autowired
    private OllamaService ollamaService;


    @GetMapping("/ai/chat")
    public Object chat(String msg){
        return ollamaService.aiOllama(msg);
    }

    @GetMapping("/ai/stream1")
    public Flux<ChatResponse> stream1(String msg){
        return ollamaService.aiOllamaStream1(msg);
    }

    @GetMapping("/ai/stream2")
    public Flux<ChatResponse> stream2(String msg){
        return ollamaService.aiOllamaStream2(msg);
    }
}
