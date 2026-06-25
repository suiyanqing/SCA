package com.sca.portrait.service;

import com.sca.common.exception.BusinessException;

/**
 * LLM（大语言模型）调用服务接口
 * 封装对本地部署AI模型的HTTP调用
 */
public interface LlmService {

    /**
     * 分析人物文本，生成结构化人物画像特征
     * @param request LLM请求参数（包含文本内容、超时时间等）
     * @return LLM响应结果（包含JSON数据和状态标识）
     * @throws BusinessException 当LLM调用失败时抛出
     */
    LlmResponse analyzeProfile(LlmRequest request) throws BusinessException;

    /**
     * 分析人物性格特质
     * @param request LLM请求参数（包含画像JSON、超时时间等）
     * @return LLM响应结果（包含JSON数据和状态标识）
     * @throws BusinessException 当LLM调用失败时抛出
     */
    LlmResponse analyzePersonality(LlmRequest request) throws BusinessException;

    /**
     * 检查LLM服务是否可用
     * @return true-可用，false-不可用
     */
    boolean isAvailable();

    // ========== 向后兼容默认方法 ==========

    /**
     * 兼容方法：分析人物文本（旧API签名）
     * @param textContent 人物相关文本描述
     * @return 结构化的人物特征JSON
     */
    default String analyzeProfile(String textContent) {
        try {
            LlmRequest request = new LlmRequest(textContent);
            return analyzeProfile(request).getJsonData();
        } catch (BusinessException e) {
            // 与旧实现行为一致：返回空JSON
            return "{}";
        }
    }

    /**
     * 兼容方法：分析人物性格特质（旧API签名）
     * @param profileJson 人物画像数据JSON
     * @return 分析评价结果JSON
     */
    default String analyzePersonality(String profileJson) {
        try {
            LlmRequest request = new LlmRequest(profileJson);
            return analyzePersonality(request).getJsonData();
        } catch (BusinessException e) {
            // 与旧实现行为一致：返回空JSON
            return "{}";
        }
    }

    // ========== 内部类定义 ==========

    /**
     * LLM请求参数对象
     */
    class LlmRequest implements java.io.Serializable {
        private static final long serialVersionUID = 1L;

        /** 文本内容（人物描述或画像JSON） */
        private String content;
        /** 请求超时时间（秒），默认使用配置文件值 */
        private Integer timeoutSeconds;
        /** 是否启用降级模式（当LLM不可用时使用规则引擎） */
        private boolean enableFallback;
        /** 模型参数（可选，如temperature、maxTokens等） */
        private ModelParams modelParams;

        // 构造函数
        public LlmRequest() {}

        public LlmRequest(String content) {
            this.content = content;
            this.enableFallback = true;
        }

        public LlmRequest(String content, boolean enableFallback) {
            this.content = content;
            this.enableFallback = enableFallback;
        }

        // Getters and Setters
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public Integer getTimeoutSeconds() { return timeoutSeconds; }
        public void setTimeoutSeconds(Integer timeoutSeconds) { this.timeoutSeconds = timeoutSeconds; }
        public boolean isEnableFallback() { return enableFallback; }
        public void setEnableFallback(boolean enableFallback) { this.enableFallback = enableFallback; }
        public ModelParams getModelParams() { return modelParams; }
        public void setModelParams(ModelParams modelParams) { this.modelParams = modelParams; }
    }

    /**
     * LLM响应结果对象
     */
    class LlmResponse implements java.io.Serializable {
        private static final long serialVersionUID = 1L;

        /** 响应JSON数据 */
        private String jsonData;
        /** 是否来自降级模式（规则引擎） */
        private boolean fromFallback;
        /** 响应时间（毫秒） */
        private long responseTimeMs;
        /** 提示词token数（可选） */
        private Integer promptTokens;
        /** 生成token数（可选） */
        private Integer completionTokens;

        // 构造函数
        public LlmResponse() {}

        public LlmResponse(String jsonData, boolean fromFallback) {
            this.jsonData = jsonData;
            this.fromFallback = fromFallback;
        }

        // Getters and Setters
        public String getJsonData() { return jsonData; }
        public void setJsonData(String jsonData) { this.jsonData = jsonData; }
        public boolean isFromFallback() { return fromFallback; }
        public void setFromFallback(boolean fromFallback) { this.fromFallback = fromFallback; }
        public long getResponseTimeMs() { return responseTimeMs; }
        public void setResponseTimeMs(long responseTimeMs) { this.responseTimeMs = responseTimeMs; }
        public Integer getPromptTokens() { return promptTokens; }
        public void setPromptTokens(Integer promptTokens) { this.promptTokens = promptTokens; }
        public Integer getCompletionTokens() { return completionTokens; }
        public void setCompletionTokens(Integer completionTokens) { this.completionTokens = completionTokens; }
    }

    /**
     * 模型参数（可选配置）
     */
    class ModelParams implements java.io.Serializable {
        private static final long serialVersionUID = 1L;

        private Double temperature = 0.7;
        private Integer maxTokens = 2048;
        private Double topP = 0.9;

        // 构造函数
        public ModelParams() {}

        public ModelParams(Double temperature, Integer maxTokens, Double topP) {
            this.temperature = temperature;
            this.maxTokens = maxTokens;
            this.topP = topP;
        }

        // Getters and Setters
        public Double getTemperature() { return temperature; }
        public void setTemperature(Double temperature) { this.temperature = temperature; }
        public Integer getMaxTokens() { return maxTokens; }
        public void setMaxTokens(Integer maxTokens) { this.maxTokens = maxTokens; }
        public Double getTopP() { return topP; }
        public void setTopP(Double topP) { this.topP = topP; }
    }
}