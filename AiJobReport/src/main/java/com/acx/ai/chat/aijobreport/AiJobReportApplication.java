package com.acx.ai.chat.aijobreport;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.acx.ai.chat.aijobreport.mapper")
public class AiJobReportApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiJobReportApplication.class, args);
    }

}
