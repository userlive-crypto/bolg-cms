package com.blog.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "ai")
public class AiProperties {

    private boolean enabled = false;
    private String apiUrl;
    private String apiKey;
    private String model = "gpt-4o-mini";
    private int timeoutSeconds = 30;
}
