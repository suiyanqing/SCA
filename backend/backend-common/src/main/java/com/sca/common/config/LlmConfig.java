package com.sca.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * LLM（大语言模型）配置属性
 * 配置信息在 application.yml 中，部署环境明确后填充
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "llm")
public class LlmConfig {

    /** LLM 服务提供商 (ollama / vllm / lmstudio) */
    private String provider;

    /** LLM 服务地址 (如: http://192.168.x.x:11434) */
    private String baseUrl;

    /** 模型名称 (如: qwen2.5 / llama3 / chatglm3) */
    private String model;

    /** 请求超时时间（秒） */
    private int timeout = 60;

    /** 最大重试次数 */
    private int maxRetries = 3;
}
