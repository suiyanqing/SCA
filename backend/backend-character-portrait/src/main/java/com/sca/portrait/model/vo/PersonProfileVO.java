package com.sca.portrait.model.vo;

import com.sca.portrait.model.entity.PersonProfile;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 人物画像视图对象
 * 返回给前端的格式化数据
 */
@Data
public class PersonProfileVO {

    private String id;
    private String userId;
    private String name;
    private String gender;
    private String ageRange;
    private String sourceText;
    private String sourceDocumentId;

    private PersonProfile.LanguageExpression languageExpression;
    private List<PersonProfile.BodyLanguage> bodyLanguages;
    private PersonProfile.IdentityBackground identityBackground;
    private List<PersonProfile.PersonalExperience> personalExperiences;

    private String summary;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /** 分析模式：llm / rule */
    private String analysisMode;

    /**
     * 从实体转换为VO
     */
    public static PersonProfileVO fromEntity(PersonProfile entity) {
        PersonProfileVO vo = new PersonProfileVO();
        vo.setId(entity.getId());
        vo.setUserId(entity.getUserId());
        vo.setName(entity.getName());
        vo.setGender(entity.getGender());
        vo.setAgeRange(entity.getAgeRange());
        vo.setSourceText(entity.getSourceText());
        vo.setSourceDocumentId(entity.getSourceDocumentId());
        vo.setLanguageExpression(entity.getLanguageExpression());
        vo.setBodyLanguages(entity.getBodyLanguages());
        vo.setIdentityBackground(entity.getIdentityBackground());
        vo.setPersonalExperiences(entity.getPersonalExperiences());
        vo.setSummary(entity.getSummary());
        vo.setCreateTime(entity.getCreateTime());
        vo.setUpdateTime(entity.getUpdateTime());
        vo.setAnalysisMode(entity.getAnalysisMode());
        return vo;
    }
}
