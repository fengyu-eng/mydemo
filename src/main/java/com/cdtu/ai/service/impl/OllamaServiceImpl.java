package com.cdtu.ai.service.impl;

import com.cdtu.ai.service.OllamaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.ChatResponse;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.time.Duration;

@Service
@Slf4j
public class OllamaServiceImpl implements OllamaService {
    @Autowired
    private OllamaChatClient ollamaChatClient;
    @Override
    public Object aiOllama(String msg) {
        return ollamaChatClient.call(msg);
    }

    @Override
    public Flux<ChatResponse> aiOllamaStream1(String msg) {
        Prompt prompt = new Prompt(new UserMessage(msg));
        Flux<ChatResponse> streamResponse = ollamaChatClient.stream(prompt);
        return streamResponse;
    }

//    @Override
//    public List<String> aiOllamaStream2(String msg) {
//        Prompt prompt = new Prompt(new UserMessage(msg));
//        Flux<ChatResponse> streamResponse = ollamaChatClient.stream(prompt);
//        List<String> list = streamResponse.toStream().map(chatResponse -> {
//            String content = chatResponse.getResult().getOutput().getContent();
//            log.info(content);
//            return content;
//        }).collect(Collectors.toList());
//        return list;
//    }

    @Override
    public Flux<ChatResponse> aiOllamaStream2(String msg) {
        Prompt prompt = new Prompt(new UserMessage(msg));

        // 1. 获取模型的流式响应
        Flux<ChatResponse> streamResponse = ollamaChatClient.stream(prompt);

        // 2. 转换为文本内容流，并包装为SSE格式
        return ollamaChatClient.stream(prompt)
                .delayElements(Duration.ofMillis(50))
                .doOnNext(chatResponse -> {
                    String content = chatResponse.getResult().getOutput().getContent();
                    if(content != null && !content.isEmpty()){
                        log.info("AI响应片段：{}",content);
                    }
                });
    }


}
