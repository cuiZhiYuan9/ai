package com.xs.ai;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * @author xushu
 * @version 1.0.0
 * @description
 */
@SpringBootApplication
public class SpringAiDemoApplication {


    public static void main(String[] args) {
        SpringApplication.run(SpringAiDemoApplication.class, args);
    }
    //在启动类声明存储记忆类，记录聊天内容到内存也可以通过redis进行持久化
    @Bean
    public ChatMemory chatMemory() {
        return new InMemoryChatMemory();
    }
}
