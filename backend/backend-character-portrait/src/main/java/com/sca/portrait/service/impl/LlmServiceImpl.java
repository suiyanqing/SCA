package com.sca.portrait.service.impl;

import com.sca.common.config.LlmConfig;
import com.sca.portrait.service.LlmService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * LLM（大语言模型）服务实现
 * 封装对本地部署AI模型的HTTP调用
 * 
 * TODO: 待LLM部署环境明确后实现具体调用逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LlmServiceImpl implements LlmService {

    private final LlmConfig llmConfig;

    @Override
    public String analyzeProfile(String textContent) {
        log.info("LLM画像分析 - 待实现: provider={}, url={}, model={}",
                llmConfig.getProvider(), llmConfig.getBaseUrl(), llmConfig.getModel());
        // TODO: 实现 Ollama API 调用
        if (llmConfig.getBaseUrl() == null || llmConfig.getModel() == null) {
            log.warn("LLM配置未完成，返回空结果");
            return "{}";
        }
        // 实际调用代码将在LLM部署后实现
        return "{}";
    }

    @Override
    public String analyzePersonality(String profileJson) {
        log.info("LLM性格分析 - 待实现");
        if (llmConfig.getBaseUrl() == null || llmConfig.getModel() == null) {
            log.warn("LLM配置未完成，返回空结果");
            return "{}";
        }
        // 实际调用代码将在LLM部署后实现
        return "{}";
    }

    @Override
    public boolean isAvailable() {
        boolean urlConfigured = llmConfig.getBaseUrl() != null && !llmConfig.getBaseUrl().isBlank();
        boolean modelConfigured = llmConfig.getModel() != null && !llmConfig.getModel().isBlank();
        boolean available = urlConfigured && modelConfigured;
        log.debug("LLM 可用性检查: urlConfigured={}, modelConfigured={}, available={}",
                urlConfigured, modelConfigured, available);
        return available;
    }
}
