package com.sca.portrait.model.entity;

import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * 规则引擎配置实体
 * <p>
 * 存储所有降级分析所需的规则：关键词评分、模板描述、组合模式。
 * 序列化为 rules-config.json 文件。
 */
@Data
public class RuleConfig {

    /** 配置版本号 */
    private String version = "1.0.0";

    /** 大五人格各维度的关键词评分规则 */
    private Map<String, List<KeywordRule>> personalityKeywords;

    /** 人物画像四个维度的关键词分类规则 */
    private Map<String, List<KeywordRule>> profileKeywords;

    /** 各维度分数区间对应的描述模板 */
    private Map<String, List<ScoreTemplate>> scoreTemplates;

    /** 维度交叉组合模式对应的综合评语模板 */
    private List<CombinationTemplate> combinationTemplates;

    /** 行为模式模板 */
    private List<BehaviorTemplate> behaviorTemplates;

    /** 价值观念模板 */
    private List<ValueTemplate> valueTemplates;

    // ===== 内部类 =====

    /**
     * 关键词评分规则
     */
    @Data
    public static class KeywordRule {
        /** 关键词或短语 */
        private String keyword;
        /** 权重（正值加分、负值减分） */
        private int weight;
        /** 程度修饰：包含此修饰词时权重翻倍，如 "非常"、"极其" */
        private List<String> intensifiers;
        /** 否定前缀：包含此前缀时反转权重，如 "不"、"没" */
        private List<String> negators;
        /** 所属维度 */
        private String dimension;
    }

    /**
     * 分数区间 → 描述模板
     */
    @Data
    public static class ScoreTemplate {
        /** 最低分（含） */
        private int minScore;
        /** 最高分（含） */
        private int maxScore;
        /** 档位标签：低/中/高 */
        private String label;
        /** 该档位对应的描述文本 */
        private String description;
        /** 该档位对应的详细说明 */
        private Map<String, String> detailDescriptions;
    }

    /**
     * 维度交叉组合模式 → 综合评语
     */
    @Data
    public static class CombinationTemplate {
        /** 组合名称 */
        private String name;
        /** 组合条件：维度名 → 值范围 "high"/"mid"/"low" */
        private Map<String, String> conditions;
        /** 该组合对应的综合评语 */
        private String comment;
    }

    /**
     * 行为模式模板
     */
    @Data
    public static class BehaviorTemplate {
        /** 匹配条件：维度名 → 值范围 "high"/"mid"/"low" */
        private Map<String, String> conditions;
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

    /**
     * 价值观念模板
     */
    @Data
    public static class ValueTemplate {
        /** 匹配条件：维度名 → 值范围 "high"/"mid"/"low" */
        private Map<String, String> conditions;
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
