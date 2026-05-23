package com.example.demo.controller;

import com.example.demo.dto.ChatRequest;
import com.example.demo.dto.ChatResponse;
import com.example.demo.service.AiService;
import com.example.demo.service.impl.AiToolService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.ai.chat.client.ChatClient;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/ai")
@Tag(name = "AI Chat", description = "AI对话相关接口")
public class AiController {

    private final AiService aiService;
    private final ChatClient chatClient;
    private final AiToolService aiToolService;

    public AiController(AiService aiService, ChatClient chatClient, AiToolService aiToolService) {
        this.aiService = aiService;
        this.chatClient = chatClient;
        this.aiToolService = aiToolService;
    }

    @Operation(summary = "简单对话", description = "发送消息给AI并获取回复")
    @ApiResponse(responseCode = "200", description = "成功", content = @Content(schema = @Schema(implementation = ChatResponse.class)))
    @GetMapping("/chat")
    public ChatResponse chat(@Parameter(description = "用户消息") @RequestParam String message) {
        return aiService.chat(message);
    }

    @Operation(summary = "带选项的对话", description = "发送消息并指定模型参数")
    @PostMapping("/chat/options")
    public ChatResponse chatWithOptions(@RequestBody ChatRequest request) {
        return aiService.chatWithOptions(request);
    }

    @Operation(summary = "流式对话", description = "使用SSE流式返回AI回复")
    @GetMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamChat(@Parameter(description = "用户消息") @RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .stream()
                .content();
    }

    @Operation(summary = "内容摘要", description = "对给定主题生成摘要")
    @GetMapping("/summarize")
    public String summarize(@Parameter(description = "摘要主题") @RequestParam String topic) {
        return aiService.summarize(topic);
    }

    @Operation(summary = "多轮对话", description = "进行多轮对话")
    @PostMapping("/chat/multi")
    public String multiTurnChat(@RequestBody MultiTurnRequest request) {
        return aiService.multiTurnChat(request.messages());
    }

    public record MultiTurnRequest(String[] messages) {}

    @Tag(name = "Tool工具", description = "@Tool注解演示接口")
    @Operation(summary = "计算器工具", description = "使用@Tool注解的数学计算功能")
    @GetMapping("/tool/calculator")
    public String calculatorTool(@Parameter(description = "数学表达式，如: 2+3*4") @RequestParam String expression) {
        return aiToolService.useCalculatorTool(expression);
    }

    @Operation(summary = "天气查询工具", description = "使用@Tool注解的天气查询功能")
    @GetMapping("/tool/weather")
    public String weatherTool(@Parameter(description = "城市名称") @RequestParam String city) {
        return aiToolService.useWeatherTool(city);
    }

    @Operation(summary = "当前时间工具", description = "使用@Tool注解获取当前时间")
    @GetMapping("/tool/time")
    public String timeTool() {
        return aiToolService.useCurrentTimeTool();
    }

    @Operation(summary = "综合工具演示", description = "让AI自动选择合适的工具进行回答")
    @PostMapping("/tool/demo")
    public String toolDemo(@RequestBody ToolDemoRequest request) {
        return aiToolService.useAllToolsDemo(request.question());
    }

    public record ToolDemoRequest(String question) {}
}
