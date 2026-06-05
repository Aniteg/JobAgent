package com.acx.ai.chat.aijobreport.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")          // 所有路径
                .allowedOriginPatterns("*") // 允许所有来源（Spring Boot 2.4+ 推荐）
                .allowedMethods("*")        // 允许所有 HTTP 方法
                .allowedHeaders("*")        // 允许所有请求头
                .allowCredentials(true)     // 允许携带凭证（如 Cookie）
                .maxAge(3600);              // 预检请求缓存时间（秒）
    }
}