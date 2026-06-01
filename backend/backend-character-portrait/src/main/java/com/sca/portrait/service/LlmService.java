package com.sca.portrait.service;

/**
 * LLM（大语言模型）调用服务接口
 * 封装对本地部署AI模型的HTTP调用
 */
public interface LlmService {

    /**
     * 分析人物文本，生成结构化人物画像特征
     * @param textContent 人物相关文本描述
     * @return 结构化的人物特征JSON
     */
    String analyzeProfile(String textContent);

    /**
     * 分析人物性格特质
     * @param profileJson 人物画像数据JSON
     * @return 分析评价结果JSON
     */
    String analyzePersonality(String profileJson);

    /**
     * 检查LLM服务是否可用
     */
    boolean isAvailable();
}
