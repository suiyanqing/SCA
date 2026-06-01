package com.sca.portrait.model.vo;

import com.sca.portrait.model.entity.AnalysisResult;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 分析结果视图对象
 */
@Data
public class AnalysisResultVO {

    private String id;
    private String personId;
    private String userId;

    private AnalysisResult.PersonalityTraits personalityTraits;
    private AnalysisResult.BehaviorPatterns behaviorPatterns;
    private AnalysisResult.ValueSystem valueSystem;

    private Map<String, Double> dimensionScores;
    private String comprehensiveComment;
    private LocalDateTime analysisTime;

    /** 分析模式：llm / rule */
    private String analysisMode;

    /**
     * 从实体转换为VO
     */
    public static AnalysisResultVO fromEntity(AnalysisResult entity) {
        AnalysisResultVO vo = new AnalysisResultVO();
        vo.setId(entity.getId());
        vo.setPersonId(entity.getPersonId());
        vo.setUserId(entity.getUserId());
        vo.setPersonalityTraits(entity.getPersonalityTraits());
        vo.setBehaviorPatterns(entity.getBehaviorPatterns());
        vo.setValueSystem(entity.getValueSystem());
        vo.setDimensionScores(entity.getDimensionScores());
        vo.setComprehensiveComment(entity.getComprehensiveComment());
        vo.setAnalysisTime(entity.getAnalysisTime());
        vo.setAnalysisMode(entity.getAnalysisMode());
        return vo;
    }
}
