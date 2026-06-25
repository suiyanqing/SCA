package com.sca.portrait.service.impl;

import com.sca.common.config.LlmConfig;
import com.sca.common.exception.BusinessException;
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
    public LlmResponse analyzeProfile(LlmRequest request) throws BusinessException {
        long startTime = System.currentTimeMillis();
        log.info("LLM画像分析 - provider={}, url={}, model={}",
                llmConfig.getProvider(), llmConfig.getBaseUrl(), llmConfig.getModel());
        
        // 检查配置
        if (llmConfig.getBaseUrl() == null || llmConfig.getModel() == null) {
            log.warn("LLM配置未完成");
            if (request.isEnableFallback()) {
                log.info("启用降级模式，使用规则引擎");
                return new LlmResponse("{}", true);
            } else {
                throw new BusinessException("LLM服务未配置，且禁用降级模式");
            }
        }
        
        // TODO: 实现 Ollama API 调用
        String jsonResult = "{}"; // 占位返回值
        
        long endTime = System.currentTimeMillis();
        LlmResponse response = new LlmResponse(jsonResult, false);
        response.setResponseTimeMs(endTime - startTime);
        return response;
    }

    @Override
    public LlmResponse analyzePersonality(LlmRequest request) throws BusinessException {
        long startTime = System.currentTimeMillis();
        log.info("LLM性格分析");
        
        // 检查配置
        if (llmConfig.getBaseUrl() == null || llmConfig.getModel() == null) {
            log.warn("LLM配置未完成");
            if (request.isEnableFallback()) {
                log.info("启用降级模式，使用规则引擎");
                return new LlmResponse("{}", true);
            } else {
                throw new BusinessException("LLM服务未配置，且禁用降级模式");
            }
        }
        
        // TODO: 实现 Ollama API 调用
        String jsonResult = "{}"; // 占位返回值
        
        long endTime = System.currentTimeMillis();
        LlmResponse response = new LlmResponse(jsonResult, false);
        response.setResponseTimeMs(endTime - startTime);
        return response;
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

    // 向后兼容方法（保留原String签名）
    public String analyzeProfile(String textContent) {
        try {
            LlmRequest request = new LlmRequest(textContent);
            return analyzeProfile(request).getJsonData();
        } catch (BusinessException e) {
            log.error("LLM画像分析失败", e);
            return "{}";
        }
    }

    public String analyzePersonality(String profileJson) {
        try {
            LlmRequest request = new LlmRequest(profileJson);
            return analyzePersonality(request).getJsonData();
        } catch (BusinessException e) {
            log.error("LLM性格分析失败", e);
            return "{}";
        }
    }
}