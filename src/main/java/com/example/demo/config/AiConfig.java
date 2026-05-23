package com.example.demo.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * AI配置类
 * 展示Spring AI的常用配置方式
 */
@Configuration
public class AiConfig {

    /**
     * 创建ChatClient Bean
     * ChatClient是Spring AI 1.0引入的新API，提供更流畅的API体验
     * @param chatModel 自动注入的ChatModel（由Spring AI自动配置）
     */
    @Bean
    @Primary
    public ChatClient chatClient(ChatModel chatModel) {
        return ChatClient.create(chatModel);
    }
}