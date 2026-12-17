package com.example.textileMultiModalAgent.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * CORS 允许来源配置，绑定 {@code cors.allowed-origins}。
 *
 * <p>profile 未配置该值时（如 application-prod.yml）用本地开发地址兜底，避免构造器绑定失败。</p>
 */
@ConfigurationProperties(prefix = "cors")
public record CorsProperties(List<String> allowedOrigins) {

    public CorsProperties {
        if (allowedOrigins == null || allowedOrigins.isEmpty()) {
            allowedOrigins = List.of("http://localhost:3000", "http://localhost:8081");
        }
    }
}
