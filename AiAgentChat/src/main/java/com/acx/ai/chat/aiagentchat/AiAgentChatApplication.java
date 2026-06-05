package com.acx.ai.chat.aiagentchat;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
@MapperScan("com.acx.ai.chat.aiagentchat.mapper")
public class AiAgentChatApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiAgentChatApplication.class, args);
    }

}
