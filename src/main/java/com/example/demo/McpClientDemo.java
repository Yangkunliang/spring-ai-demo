package com.example.demo;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.transport.HttpClientSseClientTransport;
import io.modelcontextprotocol.spec.McpSchema;

/**
 * MCP 客户端演示 —— 连接本地 MCP Server，验证 MCP 协议效果
 *
 * 运行方式：
 * 1. 先启动 Spring Boot: JAVA_HOME=/path/to/corretto-21 mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Dserver.port=9090"
 * 2. 运行本类: 在 IDE 中直接运行 main 方法
 */
public class McpClientDemo {

    public static void main(String[] args) {
        // 创建 SSE 传输，指向 MCP Server 的 /sse 端点
        var transport = HttpClientSseClientTransport.builder("http://localhost:9090/sse").build();

        try (var client = McpClient.sync(transport).build()) {
            // === 步骤1: 初始化 MCP 连接 ===
            System.out.println(">>> 正在连接 MCP Server...");
            var initResult = client.initialize();
            System.out.println(">>> 连接成功! 服务器: " + initResult.serverInfo().name()
                    + " v" + initResult.serverInfo().version());
            System.out.println(">>> 服务器能力: " + initResult.capabilities());
            System.out.println();

            // === 步骤2: 列出所有 MCP 工具 ===
            System.out.println("========== MCP 工具列表 ==========");
            var toolsResult = client.listTools();
            if (toolsResult != null && toolsResult.tools() != null) {
                for (McpSchema.Tool tool : toolsResult.tools()) {
                    System.out.println("  工具名: " + tool.name());
                    System.out.println("  描述:   " + tool.description());
                    System.out.println();
                }
            }
            System.out.println("共 " + (toolsResult != null && toolsResult.tools() != null
                    ? toolsResult.tools().size() : 0) + " 个工具\n");

            // === 步骤3: 调用 get_current_time ===
            System.out.println("========== 调用 get_current_time ==========");
            var timeRequest = McpSchema.CallToolRequest.builder()
                    .name("get_current_time")
                    .build();
            var timeResult = client.callTool(timeRequest);
            printToolResult(timeResult);

            // === 步骤4: 调用 get_weather ===
            System.out.println("\n========== 调用 get_weather('北京') ==========");
            var weatherRequest = McpSchema.CallToolRequest.builder()
                    .name("get_weather")
                    .arguments(java.util.Map.of("city", "北京"))
                    .build();
            var weatherResult = client.callTool(weatherRequest);
            printToolResult(weatherResult);

            // === 步骤5: 调用 search_info ===
            System.out.println("\n========== 调用 search_info('Spring AI MCP') ==========");
            var searchRequest = McpSchema.CallToolRequest.builder()
                    .name("search_info")
                    .arguments(java.util.Map.of("keyword", "Spring AI MCP"))
                    .build();
            var searchResult = client.callTool(searchRequest);
            printToolResult(searchResult);

            // === 关闭连接 ===
            client.closeGracefully();
            System.out.println("\n========== MCP 演示完成 ==========");

        } catch (Exception e) {
            System.err.println("MCP 客户端错误: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void printToolResult(McpSchema.CallToolResult result) {
        if (result == null) {
            System.out.println("  结果为空");
            return;
        }
        boolean isError = result.isError() != null && result.isError();
        if (isError) {
            System.out.println("  [错误]");
        }
        if (result.content() != null) {
            for (McpSchema.Content c : result.content()) {
                if (c instanceof McpSchema.TextContent tc) {
                    System.out.println("  " + (isError ? "[ERROR] " : "") + tc.text());
                }
            }
        }
    }
}
