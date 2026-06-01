package com.sca.portrait.model.vo;

import com.sca.portrait.model.entity.RuleConfig;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 规则配置视图对象（返回给前端）
 */
@Data
public class RuleConfigVO {

    private String version;
    private Map<String, List<RuleConfig.KeywordRule>> personalityKeywords;
    private Map<String, List<RuleConfig.KeywordRule>> profileKeywords;
    private Map<String, List<RuleConfig.ScoreTemplate>> scoreTemplates;
    private List<RuleConfig.CombinationTemplate> combinationTemplates;
    private List<RuleConfig.BehaviorTemplate> behaviorTemplates;
    private List<RuleConfig.ValueTemplate> valueTemplates;

    public static RuleConfigVO fromEntity(RuleConfig entity) {
        RuleConfigVO vo = new RuleConfigVO();
        vo.setVersion(entity.getVersion());
        vo.setPersonalityKeywords(entity.getPersonalityKeywords());
        vo.setProfileKeywords(entity.getProfileKeywords());
        vo.setScoreTemplates(entity.getScoreTemplates());
        vo.setCombinationTemplates(entity.getCombinationTemplates());
        vo.setBehaviorTemplates(entity.getBehaviorTemplates());
        vo.setValueTemplates(entity.getValueTemplates());
        return vo;
    }

    public RuleConfig toEntity() {
        RuleConfig entity = new RuleConfig();
        entity.setVersion(this.version);
        entity.setPersonalityKeywords(this.personalityKeywords);
        entity.setProfileKeywords(this.profileKeywords);
        entity.setScoreTemplates(this.scoreTemplates);
        entity.setCombinationTemplates(this.combinationTemplates);
        entity.setBehaviorTemplates(this.behaviorTemplates);
        entity.setValueTemplates(this.valueTemplates);
        return entity;
    }
}
