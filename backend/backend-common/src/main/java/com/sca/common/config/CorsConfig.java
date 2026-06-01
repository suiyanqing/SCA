package com.sca.common.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 跨域配置
 * <p>
 * 安全策略：
 * 1. 通过配置文件显式指定允许的来源，禁止生产环境使用通配符
 * 2. 当 allowCredentials=true 时，origin 必须精确匹配（禁止使用 *）
 * 3. 开发环境默认允许 localhost:5173
 */
@Slf4j
@Configuration
public class CorsConfig {

    /** 允许的来源列表，逗号分隔。开发环境默认允许 localhost:5173 */
    @Value("${app.cors.allowed-origins:http://localhost:5173}")
    private String allowedOrigins;

    /** 是否允许携带凭证（Cookie / Authorization header） */
    @Value("${app.cors.allow-credentials:true}")
    private boolean allowCredentials;

    @Bean
    public CorsFilter corsFilter() {
        List<String> origins = parseOrigins(allowedOrigins);

        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(origins);
        config.setAllowCredentials(allowCredentials);
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        log.info("CORS 配置: allowCredentials={}, allowedOrigins={}", allowCredentials, origins);
        return new CorsFilter(source);
    }

    /**
     * 解析来源配置字符串为列表
     *
     * @param originsConfig 逗号分隔的来源字符串
     * @return 来源列表
     */
    private List<String> parseOrigins(String originsConfig) {
        if (originsConfig == null || originsConfig.isBlank()) {
            return Collections.emptyList();
        }
        return Arrays.stream(originsConfig.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}
