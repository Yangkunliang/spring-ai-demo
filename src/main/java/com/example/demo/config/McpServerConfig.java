package com.example.demo.config;

import com.example.demo.service.impl.McpToolsService;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

@Configuration
public class McpServerConfig {

    @Bean
    List<ToolCallback> mcpToolCallbacks(McpToolsService tools) {
        return List.of(
                FunctionToolCallback.<Map<String, Object>, String>builder("search_info",
                                (Map<String, Object> params) ->
                                        tools.searchInfo((String) params.get("keyword")))
                        .description("搜索信息，返回与关键词相关的内容摘要")
                        .inputType(Map.class)
                        .build(),
                FunctionToolCallback.<Map<String, Object>, String>builder("get_weather",
                                (Map<String, Object> params) ->
                                        tools.getWeather((String) params.get("city")))
                        .description("获取指定城市的天气预报")
                        .inputType(Map.class)
                        .build(),
                FunctionToolCallback.builder("get_current_time", tools::getCurrentTime)
                        .description("获取当前系统时间")
                        .build()
        );
    }
}
