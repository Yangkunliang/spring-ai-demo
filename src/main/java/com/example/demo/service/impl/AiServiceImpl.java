package com.example.demo.service.impl;

import com.example.demo.dto.ChatRequest;
import com.example.demo.dto.ChatResponse;
import com.example.demo.service.AiService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AiServiceImpl implements AiService {

    private final ChatClient chatClient;

    public AiServiceImpl(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @Override
    public ChatResponse chat(String message) {
        String content = chatClient.prompt()
                .user(message)
                .call()
                .content();

        return buildResponse(content);
    }

    @Override
    public ChatResponse chatWithOptions(ChatRequest request) {
        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .model(request.model() != null ? request.model() : "gpt-3.5-turbo")
                .temperature(request.temperature() != null ? request.temperature() : 0.7)
                .build();

        String content = chatClient.prompt()
                .user(request.message())
                .options(options)
                .call()
                .content();

        return buildResponse(content);
    }

    @Override
    public String summarize(String topic) {
        String promptText = "你是一个专业的内容摘要助手，擅长将复杂内容简化。\n\n" +
                           "请用简洁的语言总结关于" + topic + "的内容，要求不超过200字。";

        return chatClient.prompt()
                .user(promptText)
                .call()
                .content();
    }

    @Override
    public String multiTurnChat(String... messages) {
        StringBuilder conversation = new StringBuilder();
        for (int i = 0; i < messages.length; i++) {
            if (i % 2 == 0) {
                conversation.append("用户: ").append(messages[i]).append("\n");
            } else {
                conversation.append("助手: ").append(messages[i]).append("\n");
            }
        }
        conversation.append("\n助手: ");

        return chatClient.prompt()
                .user(conversation.toString())
                .call()
                .content();
    }

    private ChatResponse buildResponse(String content) {
        return new ChatResponse(
                content,
                "qwen-plus",
                null,
                null,
                LocalDateTime.now()
        );
    }
}
