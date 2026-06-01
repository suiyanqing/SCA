package com.sca.portrait.model.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 人物画像实体
 * 包含人物四个维度的特征：语言表达、肢体动作、身份背景、个人经历
 */
@Data
public class PersonProfile {

    /** 唯一标识 */
    private String id;

    /** 用户ID（MVP阶段固定为 "default-user"） */
    private String userId;

    /** 人物姓名 */
    private String name;

    /** 性别 */
    private String gender;

    /** 年龄段 */
    private String ageRange;

    /** 原始输入文本（用户输入的文字描述） */
    private String sourceText;

    /** 关联的源文档ID（如果从文档生成） */
    private String sourceDocumentId;

    // ===== 四个分析维度 =====

    /** 语言表达特征 */
    private LanguageExpression languageExpression;

    /** 肢体动作特征 */
    private List<BodyLanguage> bodyLanguages;

    /** 身份背景 */
    private IdentityBackground identityBackground;

    /** 个人经历 */
    private List<PersonalExperience> personalExperiences;

    /** 综合概述 */
    private String summary;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 分析模式：llm / rule */
    private String analysisMode;

    // ===== 内部类：四个维度 =====

    @Data
    public static class LanguageExpression {
        /** 语言风格（正式/随意/幽默等） */
        private String style;
        /** 用词特点 */
        private String vocabulary;
        /** 逻辑表达特点 */
        private String logicPattern;
        /** 沟通偏好 */
        private String communicationPreference;
        /** 综合描述 */
        private String description;
    }

    @Data
    public static class BodyLanguage {
        /** 分类（面部表情/姿态/手势等） */
        private String category;
        /** 描述 */
        private String description;
        /** 实例列举 */
        private List<String> examples;
        /** 置信度：direct(直接提取) / inferred(推断存疑) */
        private String confidence;
    }

    @Data
    public static class IdentityBackground {
        /** 职业/行业 */
        private String occupation;
        /** 学历 */
        private String education;
        /** 组织/公司 */
        private String organization;
        /** 角色定位 */
        private String role;
        /** 社会地位 */
        private String socialStatus;
        /** 综合描述 */
        private String description;
    }

    @Data
    public static class PersonalExperience {
        /** 经历类型（教育/职业/生活等） */
        private String type;
        /** 时间段 */
        private String timeRange;
        /** 描述 */
        private String description;
        /** 关键事件 */
        private List<String> keyEvents;
    }
}
