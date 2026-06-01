package com.sca.portrait.model.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 分析结果实体
 * 基于人物画像数据，生成性格特质、行为模式、价值观念等分析
 */
@Data
public class AnalysisResult {

    /** 分析记录唯一ID */
    private String id;

    /** 关联的人物画像ID */
    private String personId;

    /** 用户ID */
    private String userId;

    // ===== 分析维度 =====

    /** 性格特质分析 */
    private PersonalityTraits personalityTraits;

    /** 行为模式分析 */
    private BehaviorPatterns behaviorPatterns;

    /** 价值观念分析 */
    private ValueSystem valueSystem;

    /** 综合评分（可扩展为多维度雷达图数据） */
    private Map<String, Double> dimensionScores;

    /** 综合评语 */
    private String comprehensiveComment;

    /** 分析时间 */
    private LocalDateTime analysisTime;

    /** 分析模式：llm / rule */
    private String analysisMode;

    // ===== 内部类 =====

    @Data
    public static class PersonalityTraits {
        /** 外向性评分 (1-10) */
        private int extraversion;
        /** 宜人性评分 (1-10) */
        private int agreeableness;
        /** 尽责性评分 (1-10) */
        private int conscientiousness;
        /** 神经质评分 (1-10) */
        private int neuroticism;
        /** 开放性评分 (1-10) */
        private int openness;
        /** 综合性格描述 */
        private String description;
        /** 各维度的详细说明 */
        private Map<String, String> detailDescriptions;
    }

    @Data
    public static class BehaviorPatterns {
        /** 决策风格 */
        private String decisionStyle;
        /** 沟通风格 */
        private String communicationStyle;
        /** 领导风格 */
        private String leadershipStyle;
        /** 工作习惯 */
        private String workHabits;
        /** 综合描述 */
        private String description;
    }

    @Data
    public static class ValueSystem {
        /** 核心价值观列表 */
        private List<String> coreValues;
        /** 价值排序 */
        private Map<String, Integer> valueRanking;
        /** 动机分析 */
        private String motivation;
        /** 综合描述 */
        private String description;
    }
}
