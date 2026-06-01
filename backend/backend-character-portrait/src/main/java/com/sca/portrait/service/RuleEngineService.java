package com.sca.portrait.service;

import com.sca.portrait.model.entity.AnalysisResult;
import com.sca.portrait.model.entity.PersonProfile;
import com.sca.portrait.model.vo.AnalysisResultVO;

/**
 * 规则引擎服务接口
 * <p>
 * 基于关键词评分 + 模板匹配 + 组合模式，在 LLM 不可用时提供降级分析。
 */
public interface RuleEngineService {

    /**
     * 基于规则分析文本，生成人物画像四个维度
     *
     * @param sourceText 用户输入的文字描述
     * @return 填充了四个维度的 PersonProfile（仅维度部分，不含基本字段）
     */
    PersonProfile generateProfileDimensions(String sourceText);

    /**
     * 基于规则分析人物画像，生成个性分析评价
     *
     * @param profile 人物画像（含四个维度数据）
     * @return 分析结果
     */
    AnalysisResult generateAnalysis(PersonProfile profile);

    /**
     * 检查规则引擎是否可用（规则配置是否已加载）
     */
    boolean isAvailable();
}
