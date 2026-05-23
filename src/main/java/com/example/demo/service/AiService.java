package com.example.demo.service;

import com.example.demo.dto.ChatRequest;
import com.example.demo.dto.ChatResponse;

/**
 * AI服务接口
 */
public interface AiService {

    /**
     * 简单聊天
     * @param message 用户消息
     * @return 响应
     */
    ChatResponse chat(String message);

    /**
     * 带参数的聊天
     * @param request 聊天请求
     * @return 响应
     */
    ChatResponse chatWithOptions(ChatRequest request);

    /**
     * 使用Prompt Template
     * @param topic 主题
     * @return 响应
     */
    String summarize(String topic);

    /**
     * 多轮对话
     * @param messages 消息列表
     * @return 响应
     */
    String multiTurnChat(String... messages);
}