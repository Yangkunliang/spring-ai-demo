package com.example.demo.service.impl;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class AiToolService {

    private final ChatClient chatClient;
    private final Tools tools;

    public AiToolService(ChatClient chatClient) {
        this.chatClient = chatClient;
        this.tools = new Tools();
    }

    public String useCalculatorTool(String expression) {
        return chatClient.prompt()
                .user("请计算这个数学表达式: " + expression)
                .tools(tools)
                .call()
                .content();
    }

    public String useWeatherTool(String city) {
        return chatClient.prompt()
                .user("查询" + city + "的天气")
                .tools(tools)
                .call()
                .content();
    }

    public String useCurrentTimeTool() {
        return chatClient.prompt()
                .user("现在几点了？")
                .tools(tools)
                .call()
                .content();
    }

    public String useAllToolsDemo(String question) {
        return chatClient.prompt()
                .user(question)
                .tools(tools)
                .call()
                .content();
    }

    @org.springframework.stereotype.Component
    public static class Tools {

        @Tool(name = "calculator", description = "执行数学计算，支持加减乘除和复杂表达式")
        public String calculate(
                @ToolParam(description = "数学表达式，例如: 2+3*4, 100/5, (10+20)*3") String expression) {
            System.out.println("[Tool] calculator 被调用，参数: " + expression);
            try {
                double result = evaluateExpression(expression);
                return String.valueOf(result);
            } catch (Exception e) {
                return "计算错误: " + e.getMessage();
            }
        }

        @Tool(name = "get_weather", description = "查询城市天气信息")
        public String getWeather(
                @ToolParam(description = "城市名称，例如: 北京、上海、东京") String city) {
            System.out.println("[Tool] get_weather 被调用，参数: " + city);
            return city + "今天天气晴朗，温度25°C，湿度60%，适合出行";
        }

        @Tool(name = "get_current_time", description = "获取当前系统时间")
        public String getCurrentTime() {
            System.out.println("[Tool] get_current_time 被调用");
            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日 HH:mm:ss");
            return now.format(formatter);
        }

        private double evaluateExpression(String expression) {
            expression = expression.replaceAll("\\s+", "");
            return evalSimpleExpression(expression);
        }

        private double evalSimpleExpression(String expr) {
            expr = expr.replaceAll("\\s+", "");

            if (expr.isEmpty()) {
                return 0;
            }

            int lastPlus = expr.lastIndexOf('+');
            int lastMinus = -1;

            if (!expr.startsWith("-")) {
                lastMinus = expr.lastIndexOf('-');
            }

            if (lastPlus > 0 && lastPlus > lastMinus) {
                return evalSimpleExpression(expr.substring(0, lastPlus)) +
                       evalSimpleExpression(expr.substring(lastPlus + 1));
            }
            if (lastMinus > 0) {
                return evalSimpleExpression(expr.substring(0, lastMinus)) -
                       evalSimpleExpression(expr.substring(lastMinus + 1));
            }

            int lastMult = expr.lastIndexOf('*');
            int lastDiv = expr.lastIndexOf('/');

            if (lastMult > 0 && lastMult > lastDiv) {
                return evalSimpleExpression(expr.substring(0, lastMult)) *
                       evalSimpleExpression(expr.substring(lastMult + 1));
            }
            if (lastDiv > 0) {
                double divisor = evalSimpleExpression(expr.substring(lastDiv + 1));
                if (divisor == 0) throw new ArithmeticException("Division by zero");
                return evalSimpleExpression(expr.substring(0, lastDiv)) / divisor;
            }

            if (expr.startsWith("(") && expr.endsWith(")")) {
                return evalSimpleExpression(expr.substring(1, expr.length() - 1));
            }

            try {
                return Double.parseDouble(expr);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid expression: " + expr);
            }
        }
    }
}
