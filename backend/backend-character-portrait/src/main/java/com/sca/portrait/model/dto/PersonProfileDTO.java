package com.sca.portrait.model.dto;

import lombok.Data;

/**
 * 人物画像数据传输对象
 * 用于创建/更新人物画像时的请求参数
 */
@Data
public class PersonProfileDTO {

    /** 人物姓名 */
    private String name;

    /** 性别 */
    private String gender;

    /** 年龄段 */
    private String ageRange;

    /** 文字描述（用户输入的自由文本） */
    private String description;

    /** 关联的文档ID（如果从文档生成） */
    private String sourceDocumentId;

    /** 是否使用降级方案（规则引擎分析） */
    private boolean useFallback;
}
