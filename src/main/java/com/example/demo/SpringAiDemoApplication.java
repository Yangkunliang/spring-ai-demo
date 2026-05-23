package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring AI Demo Application
 * Spring AI的核心注解说明：
 * - @SpringBootApplication: 组合注解，包含 @EnableAutoConfiguration，会自动配置Spring AI相关Bean
 * - Spring AI自动配置会检测openai-starter依赖并自动创建OpenAiChatClient等Bean
 */
@SpringBootApplication
public class SpringAiDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiDemoApplication.class, args);
    }
}