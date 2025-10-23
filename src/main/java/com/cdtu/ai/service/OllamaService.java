package com.cdtu.ai.service;

import org.springframework.ai.chat.ChatResponse;
import reactor.core.publisher.Flux;

public interface OllamaService {
    Object aiOllama(String msg);
    Flux<ChatResponse> aiOllamaStream1(String msg);
    Flux<ChatResponse> aiOllamaStream2(String msg);
}
