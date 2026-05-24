package com.example.demo.service.impl;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class McpToolsService {

    @Tool(name = "search_info", description = "搜索信息，返回与关键词相关的内容摘要")
    public String searchInfo(
            @ToolParam(description = "搜索关键词") String keyword) {
        System.out.println("[MCP Tool] search_info called, keyword: " + keyword);
        return "关于「" + keyword + "」的搜索结果：这是通过 MCP 协议获取的模拟搜索信息。";
    }

    @Tool(name = "get_weather", description = "获取指定城市的天气预报")
    public String getWeather(
            @ToolParam(description = "城市名称") String city) {
        System.out.println("[MCP Tool] get_weather called, city: " + city);
        return city + "今天天气晴朗，温度15-25°C，湿度50%，适合外出活动。";
    }

    @Tool(name = "get_current_time", description = "获取当前系统时间")
    public String getCurrentTime() {
        System.out.println("[MCP Tool] get_current_time called");
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return "当前时间: " + now.format(formatter);
    }
}
