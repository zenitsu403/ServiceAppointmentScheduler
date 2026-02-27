package com.tekion.scheduler.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "ollama")
@Data
public class OllamaConfig {
    
    private String url = "http://localhost:11434/api/generate";
    private String model = "llama3.1:8b";
    private Double temperature = 0.7;
    private Integer maxTokens = 500;
}

