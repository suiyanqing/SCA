package com.sca.portrait.service.impl;

import com.sca.portrait.model.entity.AnalysisResult;
import com.sca.portrait.model.entity.PersonProfile;
import com.sca.portrait.model.entity.RuleConfig;
import com.sca.portrait.repository.RuleConfigRepository;
import com.sca.portrait.service.RuleEngineService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 规则引擎服务实现
 * <p>
 * 基于关键词评分 + 模板匹配 + 组合模式，在 LLM 不可用时提供降级分析。
 * <p>
 * 工作流程：
 * 1. 人物画像：对输入文本进行关键词匹配，提取四个维度的特征信息
 * 2. 个性分析：基于人物画像数据，通过关键词评分计算大五人格分数，
 *    匹配分数区间模板生成描述，再通过组合模式生成综合评语
 */
@Slf4j
@Service
public class RuleEngineServiceImpl implements RuleEngineService {

    private final RuleConfigRepository ruleConfigRepository;

    private RuleConfig ruleConfig;

    public RuleEngineServiceImpl(RuleConfigRepository ruleConfigRepository) {
        this.ruleConfigRepository = ruleConfigRepository;
    }

    @PostConstruct
    public void init() {
        this.ruleConfig = ruleConfigRepository.load();
        if (this.ruleConfig == null) {
            log.warn("规则配置未加载，将使用内置默认规则");
            this.ruleConfig = createDefaultConfig();
            ruleConfigRepository.save(this.ruleConfig);
            log.info("默认规则配置已初始化");
        } else {
            log.info("规则配置已加载，版本: {}", ruleConfig.getVersion());
        }
    }

    @Override
    public boolean isAvailable() {
        return ruleConfig != null;
    }

    // ========== 人物画像生成 ==========

    @Override
    public PersonProfile generateProfileDimensions(String sourceText) {
        if (sourceText == null || sourceText.isBlank()) {
            return new PersonProfile();
        }

        PersonProfile profile = new PersonProfile();
        String text = sourceText.trim();

        // 四个维度分类提取
        profile.setLanguageExpression(extractLanguageExpression(text));
        profile.setBodyLanguages(extractBodyLanguages(text));
        profile.setIdentityBackground(extractIdentityBackground(text));
        profile.setPersonalExperiences(extractPersonalExperiences(text));
        profile.setSummary(generateProfileSummary(text, profile));

        return profile;
    }

    private PersonProfile.LanguageExpression extractLanguageExpression(String text) {
        PersonProfile.LanguageExpression expr = new PersonProfile.LanguageExpression();
        Map<String, Integer> scores = scoreByDimension(text, "languageExpression");

        // 语言风格判断
        if (scores.getOrDefault("formal", 0) > scores.getOrDefault("casual", 0)) {
            expr.setStyle("正式严谨");
        } else if (scores.getOrDefault("casual", 0) > scores.getOrDefault("formal", 0)) {
            expr.setStyle("轻松随意");
        } else if (scores.getOrDefault("humor", 0) > 2) {
            expr.setStyle("幽默风趣");
        } else {
            expr.setStyle("自然得体");
        }

        // 用词特点
        if (scores.getOrDefault("technical", 0) > 2) {
            expr.setVocabulary("偏好使用专业术语，表达精准");
        } else if (scores.getOrDefault("simple", 0) > 2) {
            expr.setVocabulary("用词简洁明了，通俗易懂");
        } else if (scores.getOrDefault("emotional", 0) > 2) {
            expr.setVocabulary("富含感情色彩，用词生动");
        } else {
            expr.setVocabulary("用词平实自然，注重沟通效果");
        }

        // 逻辑表达
        if (scores.getOrDefault("logical", 0) > 2) {
            expr.setLogicPattern("逻辑清晰，善于结构化表达");
        } else if (scores.getOrDefault("intuitive", 0) > 2) {
            expr.setLogicPattern("偏重直觉和感受，表达自由流动");
        } else {
            expr.setLogicPattern("表达自然，条理基本清晰");
        }

        // 沟通偏好
        if (scores.getOrDefault("direct", 0) > scores.getOrDefault("indirect", 0)) {
            expr.setCommunicationPreference("倾向于直接沟通，表达明确");
        } else if (scores.getOrDefault("indirect", 0) > scores.getOrDefault("direct", 0)) {
            expr.setCommunicationPreference("偏好间接沟通，注重语境和关系");
        } else {
            expr.setCommunicationPreference("沟通风格灵活，根据情境调整");
        }

        expr.setDescription(String.format(
                "该人物的语言风格偏向%s，%s。%s，%s。",
                expr.getStyle(), expr.getVocabulary(),
                expr.getLogicPattern(), expr.getCommunicationPreference()
        ));

        return expr;
    }

    private List<PersonProfile.BodyLanguage> extractBodyLanguages(String text) {
        List<PersonProfile.BodyLanguage> result = new ArrayList<>();
        Map<String, Integer> scores = scoreByDimension(text, "bodyLanguage");

        if (scores.getOrDefault("gesture", 0) > 0) {
            PersonProfile.BodyLanguage bl = new PersonProfile.BodyLanguage();
            bl.setCategory("手势动作");
            bl.setDescription("在沟通中会配合手势表达，增强表达的感染力");
            bl.setExamples(List.of("配合语言做手势", "用肢体辅助表达观点"));
            bl.setConfidence("inferred");
            result.add(bl);
        }
        if (scores.getOrDefault("expression", 0) > 0) {
            PersonProfile.BodyLanguage bl = new PersonProfile.BodyLanguage();
            bl.setCategory("面部表情");
            bl.setDescription("面部表情丰富，情绪外显程度较高");
            bl.setExamples(List.of("表情随情绪变化", "面部表达丰富"));
            bl.setConfidence("inferred");
            result.add(bl);
        }
        if (scores.getOrDefault("posture", 0) > 0) {
            PersonProfile.BodyLanguage bl = new PersonProfile.BodyLanguage();
            bl.setCategory("身体姿态");
            bl.setDescription("身体姿态传递出一定的个性特征");
            bl.setExamples(List.of("姿态自然放松", "身体语言与言语一致"));
            bl.setConfidence("inferred");
            result.add(bl);
        }

        // 如果没有任何肢体动作描述，提供一个通用条目
        if (result.isEmpty()) {
            PersonProfile.BodyLanguage bl = new PersonProfile.BodyLanguage();
            bl.setCategory("整体表现");
            bl.setDescription("根据文本描述推断，该人物在社交场合中肢体语言自然得体");
            bl.setExamples(List.of("言行举止自然"));
            bl.setConfidence("inferred");
            result.add(bl);
        }

        return result;
    }

    private PersonProfile.IdentityBackground extractIdentityBackground(String text) {
        PersonProfile.IdentityBackground bg = new PersonProfile.IdentityBackground();
        Map<String, Integer> scores = scoreByDimension(text, "identityBackground");

        // 职业
        bg.setOccupation(detectFirstMatch(text,
                List.of("工程师", "教师", "医生", "设计师", "产品经理", "程序员",
                        "销售", "市场", "运营", "管理", "经理", "总监", "总裁",
                        "学生", "研究员", "分析师", "顾问")));
        if (bg.getOccupation() == null) bg.setOccupation("待确认");

        // 学历
        bg.setEducation(detectFirstMatch(text,
                List.of("博士", "硕士", "本科", "大专", "高中")));
        if (bg.getEducation() == null) bg.setEducation("待确认");

        // 组织
        bg.setOrganization(detectOrganization(text));
        if (bg.getOrganization() == null) bg.setOrganization("待确认");

        // 角色
        bg.setRole(detectFirstMatch(text,
                List.of("团队负责人", "项目负责人", "核心成员", "独立贡献者",
                        "创业者", "自由职业者")));
        if (bg.getRole() == null) bg.setRole("待确认");

        // 社会地位
        if (scores.getOrDefault("leader", 0) > 2) {
            bg.setSocialStatus("具有一定社会影响力");
        } else if (scores.getOrDefault("professional", 0) > 2) {
            bg.setSocialStatus("专业领域内有一定认可度");
        } else {
            bg.setSocialStatus("正常社会参与");
        }

        bg.setDescription(String.format("职业%s，学历%s，角色%s，%s。",
                bg.getOccupation(), bg.getEducation(),
                bg.getRole(), bg.getSocialStatus()));

        return bg;
    }

    private List<PersonProfile.PersonalExperience> extractPersonalExperiences(String text) {
        List<PersonProfile.PersonalExperience> result = new ArrayList<>();

        // 检测教育经历
        String education = detectSentenceContaining(text, List.of("大学", "毕业", "学位", "学习", "专业", "学院"));
        if (education != null) {
            PersonProfile.PersonalExperience exp = new PersonProfile.PersonalExperience();
            exp.setType("教育经历");
            exp.setTimeRange("待确认");
            exp.setDescription(education);
            exp.setKeyEvents(extractKeyEvents(education));
            result.add(exp);
        }

        // 检测职业经历
        String career = detectSentenceContaining(text, List.of("工作", "任职", "加入", "入职", "公司", "负责", "担任"));
        if (career != null) {
            PersonProfile.PersonalExperience exp = new PersonProfile.PersonalExperience();
            exp.setType("职业经历");
            exp.setTimeRange("待确认");
            exp.setDescription(career);
            exp.setKeyEvents(extractKeyEvents(career));
            result.add(exp);
        }

        // 检测生活经历
        String life = detectSentenceContaining(text, List.of("生活", "家庭", "爱好", "兴趣", "旅行", "成长", "经历"));
        if (life != null) {
            PersonProfile.PersonalExperience exp = new PersonProfile.PersonalExperience();
            exp.setType("生活经历");
            exp.setTimeRange("待确认");
            exp.setDescription(life);
            exp.setKeyEvents(extractKeyEvents(life));
            result.add(exp);
        }

        // 如果没有任何经历，提供一个通用条目
        if (result.isEmpty()) {
            PersonProfile.PersonalExperience exp = new PersonProfile.PersonalExperience();
            exp.setType("综合经历");
            exp.setTimeRange("待确认");
            exp.setDescription("根据文本描述，该人物具有一定的个人经历背景");
            exp.setKeyEvents(List.of("细节待进一步了解"));
            result.add(exp);
        }

        return result;
    }

    private String generateProfileSummary(String text, PersonProfile profile) {
        StringBuilder sb = new StringBuilder();
        sb.append("该人物");
        if (profile.getLanguageExpression() != null) {
            sb.append("语言表达").append(profile.getLanguageExpression().getStyle());
        }
        if (profile.getIdentityBackground() != null && !"待确认".equals(profile.getIdentityBackground().getOccupation())) {
            sb.append("，职业为").append(profile.getIdentityBackground().getOccupation());
        }
        if (profile.getPersonalExperiences() != null && !profile.getPersonalExperiences().isEmpty()) {
            sb.append("，具有").append(profile.getPersonalExperiences().size()).append("类主要经历");
        }
        sb.append("。以上分析基于文本内容规则匹配生成，仅供参考。");
        return sb.toString();
    }

    // ========== 个性分析生成 ==========

    @Override
    public AnalysisResult generateAnalysis(PersonProfile profile) {
        AnalysisResult result = new AnalysisResult();
        result.setPersonId(profile.getId());

        // 获取可分析的文本
        String text = buildAnalysisText(profile);

        // 1. 计算大五人格评分
        AnalysisResult.PersonalityTraits traits = calculatePersonalityScores(text);
        result.setPersonalityTraits(traits);

        // 2. 匹配行为模式
        result.setBehaviorPatterns(matchBehaviorPatterns(traits));

        // 3. 匹配价值观念
        result.setValueSystem(matchValueSystem(traits));

        // 4. 生成维度评分
        result.setDimensionScores(generateDimensionScores(traits));

        // 5. 生成综合评语
        result.setComprehensiveComment(generateComprehensiveComment(traits, result));

        return result;
    }

    private String buildAnalysisText(PersonProfile profile) {
        StringBuilder sb = new StringBuilder();
        if (profile.getSourceText() != null) sb.append(profile.getSourceText()).append(" ");
        if (profile.getSummary() != null) sb.append(profile.getSummary()).append(" ");
        if (profile.getLanguageExpression() != null && profile.getLanguageExpression().getDescription() != null) {
            sb.append(profile.getLanguageExpression().getDescription()).append(" ");
        }
        if (profile.getIdentityBackground() != null && profile.getIdentityBackground().getDescription() != null) {
            sb.append(profile.getIdentityBackground().getDescription()).append(" ");
        }
        return sb.toString().toLowerCase();
    }

    /**
     * 计算大五人格各维度评分 (1-10)
     */
    private AnalysisResult.PersonalityTraits calculatePersonalityScores(String text) {
        AnalysisResult.PersonalityTraits traits = new AnalysisResult.PersonalityTraits();

        Map<String, Map<String, Integer>> allScores = new HashMap<>();
        String[] dimensions = {"extraversion", "agreeableness", "conscientiousness", "neuroticism", "openness"};

        for (String dim : dimensions) {
            allScores.put(dim, scoreByDimension(text, dim));
        }

        // 基础分 5 分，根据关键词加减分，限制在 1-10 之间
        traits.setExtraversion(clamp(5 + allScores.get("extraversion").values().stream().mapToInt(Integer::intValue).sum(), 1, 10));
        traits.setAgreeableness(clamp(5 + allScores.get("agreeableness").values().stream().mapToInt(Integer::intValue).sum(), 1, 10));
        traits.setConscientiousness(clamp(5 + allScores.get("conscientiousness").values().stream().mapToInt(Integer::intValue).sum(), 1, 10));
        traits.setNeuroticism(clamp(5 + allScores.get("neuroticism").values().stream().mapToInt(Integer::intValue).sum(), 1, 10));
        traits.setOpenness(clamp(5 + allScores.get("openness").values().stream().mapToInt(Integer::intValue).sum(), 1, 10));

        // 生成描述
        traits.setDescription(generatePersonalityDescription(traits));
        traits.setDetailDescriptions(generateDetailDescriptions(traits));

        return traits;
    }

    private String generatePersonalityDescription(AnalysisResult.PersonalityTraits traits) {
        StringBuilder sb = new StringBuilder();
        sb.append(getScoreLabel("extraversion", traits.getExtraversion())).append("外向性，");
        sb.append(getScoreLabel("agreeableness", traits.getAgreeableness())).append("宜人性，");
        sb.append(getScoreLabel("conscientiousness", traits.getConscientiousness())).append("尽责性，");
        sb.append(getScoreLabel("neuroticism", traits.getNeuroticism())).append("情绪稳定性，");
        sb.append(getScoreLabel("openness", traits.getOpenness())).append("开放性。");
        return sb.toString();
    }

    private Map<String, String> generateDetailDescriptions(AnalysisResult.PersonalityTraits traits) {
        Map<String, String> details = new LinkedHashMap<>();
        details.put("外向性", getDimensionDetail("extraversion", traits.getExtraversion()));
        details.put("宜人性", getDimensionDetail("agreeableness", traits.getAgreeableness()));
        details.put("尽责性", getDimensionDetail("conscientiousness", traits.getConscientiousness()));
        details.put("情绪稳定性", getDimensionDetail("neuroticism", traits.getNeuroticism()));
        details.put("开放性", getDimensionDetail("openness", traits.getOpenness()));
        return details;
    }

    private String getDimensionDetail(String dimension, int score) {
        if (ruleConfig == null || ruleConfig.getScoreTemplates() == null) {
            return getDefaultDetail(dimension, score);
        }
        List<RuleConfig.ScoreTemplate> templates = ruleConfig.getScoreTemplates().get(dimension);
        if (templates == null) return getDefaultDetail(dimension, score);

        for (RuleConfig.ScoreTemplate t : templates) {
            if (score >= t.getMinScore() && score <= t.getMaxScore()) {
                if (t.getDetailDescriptions() != null && t.getDetailDescriptions().containsKey(dimension)) {
                    return t.getDetailDescriptions().get(dimension);
                }
                return t.getDescription();
            }
        }
        return getDefaultDetail(dimension, score);
    }

    private String getDefaultDetail(String dimension, int score) {
        String label = score <= 3 ? "偏低" : (score <= 7 ? "中等" : "偏高");
        return dimension + "水平" + label + "（评分：" + score + "/10）";
    }

    private String getScoreLabel(String dimension, int score) {
        if (ruleConfig == null || ruleConfig.getScoreTemplates() == null) {
            return score <= 3 ? "较低" : (score <= 7 ? "中等" : "较高");
        }
        List<RuleConfig.ScoreTemplate> templates = ruleConfig.getScoreTemplates().get(dimension);
        if (templates == null) return score <= 3 ? "较低" : (score <= 7 ? "中等" : "较高");

        for (RuleConfig.ScoreTemplate t : templates) {
            if (score >= t.getMinScore() && score <= t.getMaxScore()) {
                return t.getLabel();
            }
        }
        return score <= 3 ? "较低" : (score <= 7 ? "中等" : "较高");
    }

    /**
     * 匹配行为模式
     */
    private AnalysisResult.BehaviorPatterns matchBehaviorPatterns(AnalysisResult.PersonalityTraits traits) {
        AnalysisResult.BehaviorPatterns bp = new AnalysisResult.BehaviorPatterns();

        if (ruleConfig != null && ruleConfig.getBehaviorTemplates() != null) {
            for (RuleConfig.BehaviorTemplate t : ruleConfig.getBehaviorTemplates()) {
                if (matchesConditions(t.getConditions(), traits)) {
                    bp.setDecisionStyle(t.getDecisionStyle());
                    bp.setCommunicationStyle(t.getCommunicationStyle());
                    bp.setLeadershipStyle(t.getLeadershipStyle());
                    bp.setWorkHabits(t.getWorkHabits());
                    bp.setDescription(t.getDescription());
                    return bp;
                }
            }
        }

        // 默认行为模式
        bp.setDecisionStyle(inferDecisionStyle(traits));
        bp.setCommunicationStyle(inferCommunicationStyle(traits));
        bp.setLeadershipStyle(inferLeadershipStyle(traits));
        bp.setWorkHabits(inferWorkHabits(traits));
        bp.setDescription(String.format("决策风格偏向%s，沟通方式偏向%s。",
                bp.getDecisionStyle(), bp.getCommunicationStyle()));
        return bp;
    }

    /**
     * 匹配价值观念
     */
    private AnalysisResult.ValueSystem matchValueSystem(AnalysisResult.PersonalityTraits traits) {
        AnalysisResult.ValueSystem vs = new AnalysisResult.ValueSystem();

        if (ruleConfig != null && ruleConfig.getValueTemplates() != null) {
            for (RuleConfig.ValueTemplate t : ruleConfig.getValueTemplates()) {
                if (matchesConditions(t.getConditions(), traits)) {
                    vs.setCoreValues(t.getCoreValues());
                    vs.setValueRanking(t.getValueRanking());
                    vs.setMotivation(t.getMotivation());
                    vs.setDescription(t.getDescription());
                    return vs;
                }
            }
        }

        // 默认价值观念
        vs.setCoreValues(inferCoreValues(traits));
        vs.setValueRanking(new LinkedHashMap<>());
        vs.setMotivation(inferMotivation(traits));
        vs.setDescription(String.format("核心价值倾向为%s，驱动力主要来源于%s。",
                String.join("、", vs.getCoreValues()), vs.getMotivation()));
        return vs;
    }

    /**
     * 生成综合维度评分
     */
    private Map<String, Double> generateDimensionScores(AnalysisResult.PersonalityTraits traits) {
        Map<String, Double> scores = new LinkedHashMap<>();
        scores.put("外向性", traits.getExtraversion() / 10.0);
        scores.put("宜人性", traits.getAgreeableness() / 10.0);
        scores.put("尽责性", traits.getConscientiousness() / 10.0);
        scores.put("情绪稳定性", (10 - traits.getNeuroticism()) / 10.0);
        scores.put("开放性", traits.getOpenness() / 10.0);
        return scores;
    }

    /**
     * 生成综合评语（含组合模式）
     */
    private String generateComprehensiveComment(AnalysisResult.PersonalityTraits traits,
                                                  AnalysisResult result) {
        // 先尝试匹配组合模板
        if (ruleConfig != null && ruleConfig.getCombinationTemplates() != null) {
            for (RuleConfig.CombinationTemplate ct : ruleConfig.getCombinationTemplates()) {
                if (matchesConditions(ct.getConditions(), traits)) {
                    return ct.getComment();
                }
            }
        }

        // 默认综合评语
        StringBuilder sb = new StringBuilder();
        sb.append("【基于规则分析】");
        sb.append("该人物");
        sb.append(traits.getExtraversion() >= 7 ? "外向活跃" : (traits.getExtraversion() <= 3 ? "内向安静" : "外向性适中"));
        sb.append("，");
        sb.append(traits.getAgreeableness() >= 7 ? "待人友善" : (traits.getAgreeableness() <= 3 ? "较为独立" : "宜人性适中"));
        sb.append("，");
        sb.append(traits.getConscientiousness() >= 7 ? "做事认真负责" : (traits.getConscientiousness() <= 3 ? "较为随性" : "尽责性适中"));
        sb.append("，");
        sb.append(traits.getNeuroticism() >= 7 ? "情绪较为敏感" : (traits.getNeuroticism() <= 3 ? "情绪稳定平和" : "情绪稳定性适中"));
        sb.append("，");
        sb.append(traits.getOpenness() >= 7 ? "对新事物充满好奇" : (traits.getOpenness() <= 3 ? "偏好熟悉和稳定" : "开放性适中"));
        sb.append("。");
        if (result.getBehaviorPatterns() != null) {
            sb.append("在行为模式上，").append(result.getBehaviorPatterns().getDescription());
        }
        sb.append(" 本分析基于关键词规则生成，可能存在偏差，仅供初步参考。");
        return sb.toString();
    }

    // ========== 通用工具方法 ==========

    /**
     * 对指定维度的文本进行关键词评分
     */
    private Map<String, Integer> scoreByDimension(String text, String dimension) {
        Map<String, Integer> scores = new LinkedHashMap<>();
        if (ruleConfig == null) return scores;

        Map<String, List<RuleConfig.KeywordRule>> keywordsMap = null;
        if (ruleConfig.getPersonalityKeywords() != null) {
            keywordsMap = ruleConfig.getPersonalityKeywords();
        }
        if (ruleConfig.getProfileKeywords() != null && ruleConfig.getProfileKeywords().containsKey(dimension)) {
            // 画像维度的规则在 profileKeywords 下
            List<RuleConfig.KeywordRule> rules = ruleConfig.getProfileKeywords().get(dimension);
            if (rules != null) {
                for (RuleConfig.KeywordRule rule : rules) {
                    int score = computeKeywordScore(text, rule);
                    if (score != 0) {
                        scores.merge(rule.getKeyword(), score, Integer::sum);
                    }
                }
            }
        }
        // 也检查 personalityKeywords 下的维度
        if (keywordsMap != null && keywordsMap.containsKey(dimension)) {
            List<RuleConfig.KeywordRule> rules = keywordsMap.get(dimension);
            if (rules != null) {
                for (RuleConfig.KeywordRule rule : rules) {
                    int score = computeKeywordScore(text, rule);
                    if (score != 0) {
                        scores.merge(rule.getKeyword(), score, Integer::sum);
                    }
                }
            }
        }
        return scores;
    }

    /**
     * 计算单个关键词在文本中的得分
     */
    private int computeKeywordScore(String text, RuleConfig.KeywordRule rule) {
        String lowerText = text.toLowerCase();
        String keyword = rule.getKeyword().toLowerCase();

        if (!lowerText.contains(keyword)) {
            return 0;
        }

        int baseWeight = rule.getWeight();

        // 检查是否有程度修饰词（翻倍权重）
        if (rule.getIntensifiers() != null) {
            for (String intensifier : rule.getIntensifiers()) {
                // 检查修饰词是否在关键词附近（前 3 个字符内）
                int idx = lowerText.indexOf(keyword);
                if (idx >= 3) {
                    String prefix = lowerText.substring(Math.max(0, idx - 3), idx);
                    if (prefix.contains(intensifier.toLowerCase())) {
                        baseWeight *= 2;
                        break;
                    }
                }
            }
        }

        // 检查是否有否定前缀（反转权重）
        if (rule.getNegators() != null) {
            for (String negator : rule.getNegators()) {
                int idx = lowerText.indexOf(keyword);
                if (idx >= 2) {
                    String prefix = lowerText.substring(Math.max(0, idx - 2), idx);
                    if (prefix.contains(negator.toLowerCase())) {
                        baseWeight = -baseWeight;
                        break;
                    }
                }
            }
        }

        return baseWeight;
    }

    /**
     * 检查条件是否匹配当前人格特征
     */
    private boolean matchesConditions(Map<String, String> conditions,
                                       AnalysisResult.PersonalityTraits traits) {
        if (conditions == null) return false;
        for (Map.Entry<String, String> entry : conditions.entrySet()) {
            int score = getTraitScore(traits, entry.getKey());
            String expected = entry.getValue();
            if ("high".equals(expected) && score < 7) return false;
            if ("low".equals(expected) && score > 3) return false;
            if ("mid".equals(expected) && (score < 4 || score > 6)) return false;
        }
        return true;
    }

    private int getTraitScore(AnalysisResult.PersonalityTraits traits, String dimension) {
        return switch (dimension) {
            case "extraversion" -> traits.getExtraversion();
            case "agreeableness" -> traits.getAgreeableness();
            case "conscientiousness" -> traits.getConscientiousness();
            case "neuroticism" -> traits.getNeuroticism();
            case "openness" -> traits.getOpenness();
            default -> 5;
        };
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    // ========== 文本检测辅助方法 ==========

    private String detectFirstMatch(String text, List<String> candidates) {
        for (String candidate : candidates) {
            if (text.contains(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private String detectOrganization(String text) {
        // 检测常见组织类型
        String[] keywords = {"公司", "集团", "研究院", "大学", "学院", "医院", "政府", "局", "所", "中心", "团队"};
        for (String kw : keywords) {
            int idx = text.indexOf(kw);
            if (idx > 0) {
                // 尝试提取前面的词作为组织名
                int start = Math.max(0, idx - 6);
                return text.substring(start, idx + kw.length()).trim();
            }
        }
        return null;
    }

    private String detectSentenceContaining(String text, List<String> keywords) {
        // 简单按句号、换行分句
        String[] sentences = text.split("[。\\n]");
        for (String sentence : sentences) {
            for (String kw : keywords) {
                if (sentence.contains(kw)) {
                    return sentence.trim();
                }
            }
        }
        // 如果没找到句子，尝试直接返回包含关键词的片段
        for (String kw : keywords) {
            int idx = text.indexOf(kw);
            if (idx >= 0) {
                int start = Math.max(0, idx - 20);
                int end = Math.min(text.length(), idx + 50);
                return text.substring(start, end).trim() + "...";
            }
        }
        return null;
    }

    private List<String> extractKeyEvents(String text) {
        List<String> events = new ArrayList<>();
        // 简单的关键事件提取
        String[] indicators = {"获得", "完成", "参与", "组织", "领导", "创建", "达成", "取得", "荣获", "经历"};
        for (String indicator : indicators) {
            int idx = text.indexOf(indicator);
            if (idx >= 0) {
                int end = Math.min(text.length(), idx + 15);
                String event = text.substring(idx, end).trim();
                if (event.length() > 3) {
                    events.add(event);
                }
            }
        }
        if (events.isEmpty()) {
            events.add("相关信息待补充");
        }
        return events;
    }

    // ========== 默认推理方法 ==========

    private String inferDecisionStyle(String text) {
        if (text.contains("分析") || text.contains("数据") || text.contains("逻辑")) return "分析型";
        if (text.contains("果断") || text.contains("快速") || text.contains("立即")) return "果断型";
        if (text.contains("团队") || text.contains("商量") || text.contains("讨论")) return "协商型";
        return "综合型";
    }

    private String inferDecisionStyle(AnalysisResult.PersonalityTraits traits) {
        if (traits.getConscientiousness() >= 7 && traits.getOpenness() >= 7) return "分析创新型";
        if (traits.getConscientiousness() >= 7) return "审慎规划型";
        if (traits.getOpenness() >= 7 && traits.getExtraversion() >= 7) return "灵活适应型";
        return "稳健平衡型";
    }

    private String inferCommunicationStyle(String text) {
        if (text.contains("直接") || text.contains("坦诚")) return "直接坦诚型";
        if (text.contains("委婉") || text.contains("温和")) return "委婉温和型";
        if (text.contains("幽默") || text.contains("风趣")) return "轻松幽默型";
        return "自然平和型";
    }

    private String inferCommunicationStyle(AnalysisResult.PersonalityTraits traits) {
        if (traits.getExtraversion() >= 7 && traits.getAgreeableness() >= 7) return "热情开放型";
        if (traits.getExtraversion() >= 7) return "主动表达型";
        if (traits.getAgreeableness() >= 7) return "温和倾听型";
        return "含蓄内敛型";
    }

    private String inferLeadershipStyle(String text) {
        if (text.contains("授权") || text.contains("信任")) return "授权型";
        if (text.contains("指导") || text.contains("教练")) return "指导型";
        if (text.contains("民主") || text.contains("参与")) return "民主参与型";
        return "支持型";
    }

    private String inferLeadershipStyle(AnalysisResult.PersonalityTraits traits) {
        if (traits.getExtraversion() >= 7 && traits.getConscientiousness() >= 7) return "引领示范型";
        if (traits.getAgreeableness() >= 7) return "服务支持型";
        if (traits.getConscientiousness() >= 7) return "规范管理型";
        return "灵活协调型";
    }

    private String inferWorkHabits(String text) {
        if (text.contains("计划") || text.contains("规划") || text.contains("条理")) return "计划导向";
        if (text.contains("灵活") || text.contains("适应")) return "灵活适应";
        if (text.contains("高效") || text.contains("效率")) return "效率优先";
        return "习惯稳定";
    }

    private String inferWorkHabits(AnalysisResult.PersonalityTraits traits) {
        if (traits.getConscientiousness() >= 7) return "条理有序，注重计划";
        if (traits.getOpenness() >= 7) return "灵活多变，喜欢尝试新方法";
        return "按部就班，稳定输出";
    }

    private List<String> inferCoreValues(String text) {
        List<String> values = new ArrayList<>();
        if (text.contains("成就") || text.contains("成功") || text.contains("目标")) values.add("成就");
        if (text.contains("关系") || text.contains("朋友") || text.contains("家人")) values.add("关系");
        if (text.contains("成长") || text.contains("学习") || text.contains("进步")) values.add("成长");
        if (text.contains("自由") || text.contains("独立") || text.contains("自主")) values.add("自主");
        if (text.contains("安全") || text.contains("稳定") || text.contains("保障")) values.add("安全");
        if (text.contains("创新") || text.contains("创造") || text.contains("改变")) values.add("创新");
        if (values.isEmpty()) {
            values.addAll(List.of("成长", "关系", "成就"));
        }
        return values;
    }

    private List<String> inferCoreValues(AnalysisResult.PersonalityTraits traits) {
        List<String> values = new ArrayList<>();
        if (traits.getOpenness() >= 7) values.add("创新");
        if (traits.getAgreeableness() >= 7) values.add("关系");
        if (traits.getConscientiousness() >= 7) values.add("成就");
        if (traits.getExtraversion() >= 7) values.add("社交");
        if (traits.getNeuroticism() <= 3) values.add("稳定");
        if (values.isEmpty()) values.add("平衡");
        return values;
    }

    private String inferMotivation(String text) {
        if (text.contains("成就") || text.contains("目标")) return "成就驱动";
        if (text.contains("关系") || text.contains("认可")) return "关系驱动";
        if (text.contains("成长") || text.contains("学习")) return "成长驱动";
        return "内在驱动";
    }

    private String inferMotivation(AnalysisResult.PersonalityTraits traits) {
        if (traits.getConscientiousness() >= 7 && traits.getOpenness() >= 7) return "自我实现与成长";
        if (traits.getExtraversion() >= 7 && traits.getAgreeableness() >= 7) return "社会连接与认可";
        if (traits.getConscientiousness() >= 7) return "目标达成与成就感";
        if (traits.getAgreeableness() >= 7) return "和谐关系与归属感";
        return "多元内在驱动";
    }

    // ========== 默认规则配置生成 ==========

    private RuleConfig createDefaultConfig() {
        RuleConfig config = new RuleConfig();
        config.setVersion("1.0.0");

        // === 大五人格关键词 ===
        Map<String, List<RuleConfig.KeywordRule>> personalityKeywords = new LinkedHashMap<>();

        // 外向性
        personalityKeywords.put("extraversion", List.of(
                kw("外向", 2, List.of("非常", "极其"), List.of("不", "不太")),
                kw("开朗", 2, List.of("非常", "很"), List.of("不")),
                kw("活泼", 2, List.of("很", "非常"), List.of("不")),
                kw("健谈", 2, null, null),
                kw("善于交际", 2, null, null),
                kw("热情", 1, List.of("非常"), null),
                kw("喜欢社交", 2, null, null),
                kw("乐于交流", 2, null, null),
                kw("活跃", 1, List.of("非常"), null),
                kw("合群", 1, null, null),
                kw("内向", -2, List.of("非常", "极其"), List.of("不")),
                kw("安静", -1, List.of("很", "非常"), null),
                kw("害羞", -2, null, null),
                kw("不善言辞", -2, null, null),
                kw("喜欢独处", -2, null, null),
                kw("沉默", -2, List.of("很"), null),
                kw("保守", -1, null, null),
                kw("不喜欢社交", -2, null, null),
                kw("回避人群", -2, null, null),
                kw("低调", -1, null, null)
        ));

        // 宜人性
        personalityKeywords.put("agreeableness", List.of(
                kw("友善", 2, List.of("非常", "极其"), null),
                kw("善良", 2, List.of("很", "非常"), null),
                kw("乐于助人", 2, null, null),
                kw("体贴", 2, null, null),
                kw("温和", 1, List.of("非常"), null),
                kw("善解人意", 2, null, null),
                kw("合作", 1, null, null),
                kw("信任他人", 2, null, null),
                kw("包容", 1, List.of("很"), null),
                kw("宽容", 1, null, null),
                kw("好斗", -2, null, null),
                kw("冷漠", -2, List.of("很"), null),
                kw("自私", -2, null, null),
                kw("好胜", -1, List.of("过于"), null),
                kw("不信任", -2, null, null),
                kw("固执", -1, List.of("非常"), null),
                kw("苛刻", -2, null, null),
                kw("多疑", -1, null, null),
                kw("冷漠无情", -2, null, null),
                kw("竞争性强", -1, null, null)
        ));

        // 尽责性
        personalityKeywords.put("conscientiousness", List.of(
                kw("认真", 2, List.of("非常", "很"), null),
                kw("负责", 2, List.of("非常"), null),
                kw("勤奋", 2, null, null),
                kw("自律", 2, null, null),
                kw("有条理", 2, null, null),
                kw("严谨", 2, List.of("非常"), null),
                kw("可靠", 2, null, null),
                kw("细心", 1, List.of("很"), null),
                kw("追求完美", 2, null, null),
                kw("按时完成", 2, null, null),
                kw("拖延", -2, null, null),
                kw("马虎", -2, List.of("很"), null),
                kw("懒散", -2, null, null),
                kw("随意", -1, List.of("过于"), null),
                kw("不靠谱", -2, null, null),
                kw("粗心", -2, null, null),
                kw("没有计划", -2, null, null),
                kw("不守时", -2, null, null),
                kw("随性", -1, null, null),
                kw("三分钟热度", -2, null, null)
        ));

        // 神经质（情绪稳定性，高神经质 = 情绪不稳定）
        personalityKeywords.put("neuroticism", List.of(
                kw("焦虑", 2, List.of("非常", "容易"), null),
                kw("敏感", 2, List.of("非常", "过于"), null),
                kw("情绪化", 2, List.of("很"), null),
                kw("易怒", 2, null, null),
                kw("紧张", 2, List.of("容易"), null),
                kw("脆弱", 2, null, null),
                kw("悲观", 2, null, null),
                kw("容易不安", 2, null, null),
                kw("多愁善感", 2, null, null),
                kw("烦躁", 1, List.of("容易"), null),
                kw("淡定", -2, List.of("非常"), null),
                kw("冷静", -2, List.of("很", "非常"), null),
                kw("情绪稳定", -2, null, null),
                kw("平和", -2, List.of("很"), null),
                kw("乐观", -2, List.of("非常"), null),
                kw("坚韧", -2, null, null),
                kw("不易动摇", -2, null, null),
                kw("从容", -1, null, null),
                kw("镇定", -2, null, null),
                kw("波澜不惊", -2, null, null)
        ));

        // 开放性
        personalityKeywords.put("openness", List.of(
                kw("好奇", 2, List.of("非常", "充满"), null),
                kw("创新", 2, null, null),
                kw("喜欢新事物", 2, null, null),
                kw("开放", 2, List.of("非常"), null),
                kw("富有想象力", 2, null, null),
                kw("爱冒险", 2, null, null),
                kw("艺术", 2, null, null),
                kw("有创意", 2, null, null),
                kw("多元", 1, null, null),
                kw("喜欢变化", 2, null, null),
                kw("传统", -2, List.of("非常"), null),
                kw("保守", -2, List.of("很"), null),
                kw("不喜欢变化", -2, null, null),
                kw("循规蹈矩", -2, null, null),
                kw("墨守成规", -2, null, null),
                kw("固执己见", -1, null, null),
                kw("安于现状", -2, null, null),
                kw("习惯", -1, null, null),
                kw("务实", -1, List.of("过于"), null),
                kw("一成不变", -2, null, null)
        ));

        config.setPersonalityKeywords(personalityKeywords);

        // === 人物画像四个维度的关键词分类 ===
        Map<String, List<RuleConfig.KeywordRule>> profileKeywords = new LinkedHashMap<>();

        profileKeywords.put("languageExpression", List.of(
                kw("正式", 1, null, null),
                kw("随意", 1, null, null),
                kw("幽默", 1, List.of("很"), null),
                kw("技术", 1, null, null),
                kw("专业", 1, null, null),
                kw("简洁", 1, null, null),
                kw("情感", 1, null, null),
                kw("逻辑", 1, List.of("有"), null),
                kw("直觉", 1, null, null),
                kw("直接", 1, null, null),
                kw("间接", 1, null, null),
                kw("感性", 1, null, null),
                kw("理性", 1, null, null),
                kw("情绪", 1, null, null),
                kw("简洁明了", 1, null, null)
        ));

        profileKeywords.put("bodyLanguage", List.of(
                kw("手势", 1, null, null),
                kw("表情", 1, List.of("丰富"), null),
                kw("姿态", 1, null, null),
                kw("肢体", 1, null, null),
                kw("动作", 1, null, null),
                kw("眼神", 1, null, null),
                kw("微笑", 1, null, null),
                kw("身体语言", 2, null, null),
                kw("面部", 1, null, null),
                kw("放松", 1, null, null)
        ));

        profileKeywords.put("identityBackground", List.of(
                kw("经理", 1, null, null),
                kw("总监", 2, null, null),
                kw("领导", 2, null, null),
                kw("负责", 1, null, null),
                kw("管理", 1, null, null),
                kw("专业", 1, null, null),
                kw("创始人", 2, null, null),
                kw("CEO", 2, null, null),
                kw("主管", 1, null, null),
                kw("首席", 2, null, null)
        ));

        config.setProfileKeywords(profileKeywords);

        // === 分数区间模板（每维度 3 档） ===
        Map<String, List<RuleConfig.ScoreTemplate>> scoreTemplates = new LinkedHashMap<>();

        for (String dim : new String[]{"extraversion", "agreeableness", "conscientiousness", "neuroticism", "openness"}) {
            List<RuleConfig.ScoreTemplate> templates = new ArrayList<>();
            templates.add(createTemplate(1, 3, "较低",
                    dim + "水平较低，在人群中处于偏低位置", Map.of()));
            templates.add(createTemplate(4, 7, "中等",
                    dim + "水平适中，处于人群平均水平", Map.of()));
            templates.add(createTemplate(8, 10, "较高",
                    dim + "水平较高，在人群中较为突出", Map.of()));
            scoreTemplates.put(dim, templates);
        }

        // 详细的描述
        scoreTemplates.get("extraversion").get(0).setDescription("内向安静，偏好独处或小范围社交，不追求成为注意力的焦点");
        scoreTemplates.get("extraversion").get(1).setDescription("社交活跃度适中，既能享受独处也能参与群体活动");
        scoreTemplates.get("extraversion").get(2).setDescription("外向活跃，喜欢与人交往，善于在社交场合中表达自己");

        scoreTemplates.get("agreeableness").get(0).setDescription("独立自主，有时显得直言不讳，更关注事情而非人际关系");
        scoreTemplates.get("agreeableness").get(1).setDescription("待人友善，能在合作与独立之间取得平衡");
        scoreTemplates.get("agreeableness").get(2).setDescription("非常友善体贴，乐于助人，注重人际关系和谐");

        scoreTemplates.get("conscientiousness").get(0).setDescription("随性灵活，有时显得缺乏规划，但适应力强");
        scoreTemplates.get("conscientiousness").get(1).setDescription("做事有条理，能在计划性和灵活性之间找到平衡");
        scoreTemplates.get("conscientiousness").get(2).setDescription("严谨认真，做事有条不紊，注重细节和质量");

        scoreTemplates.get("neuroticism").get(0).setDescription("情绪稳定平和，不易受外界干扰，心理韧性较强");
        scoreTemplates.get("neuroticism").get(1).setDescription("情绪状态基本稳定，偶尔会有波动，整体应对能力良好");
        scoreTemplates.get("neuroticism").get(2).setDescription("情绪较为敏感，容易感到焦虑或压力，需要关注情绪管理");

        scoreTemplates.get("openness").get(0).setDescription("偏好熟悉和稳定，注重传统和已有经验");
        scoreTemplates.get("openness").get(1).setDescription("对新事物持开放态度，能在传统与创新之间取得平衡");
        scoreTemplates.get("openness").get(2).setDescription("充满好奇心，乐于尝试新事物，富有想象力和创造力");

        // 详细说明
        scoreTemplates.get("extraversion").get(0).setDetailDescriptions(Map.of("外向性", "内向安静，偏好独处或小范围社交，不追求成为注意力的焦点。在人群中可能显得低调，但往往有深入的思考。"));
        scoreTemplates.get("extraversion").get(1).setDetailDescriptions(Map.of("外向性", "社交活跃度适中，既能享受独处也能参与群体活动。在不同社交场合中能灵活调整自己的表现。"));
        scoreTemplates.get("extraversion").get(2).setDetailDescriptions(Map.of("外向性", "外向活跃，喜欢与人交往，善于在社交场合中表达自己。在团队中往往能成为活跃气氛的关键人物。"));

        scoreTemplates.get("agreeableness").get(0).setDetailDescriptions(Map.of("宜人性", "独立自主，有时显得直言不讳，更关注事情而非人际关系。在决策时倾向于客观理性，不轻易被情感左右。"));
        scoreTemplates.get("agreeableness").get(1).setDetailDescriptions(Map.of("宜人性", "待人友善，能在合作与独立之间取得平衡。懂得照顾他人感受，同时也能坚持自己的立场。"));
        scoreTemplates.get("agreeableness").get(2).setDetailDescriptions(Map.of("宜人性", "非常友善体贴，乐于助人，注重人际关系和谐。在团队中往往是润滑剂，善于化解冲突。"));

        scoreTemplates.get("conscientiousness").get(0).setDetailDescriptions(Map.of("尽责性", "随性灵活，有时显得缺乏规划，但适应力强。面对突发情况能快速调整，不拘泥于既定计划。"));
        scoreTemplates.get("conscientiousness").get(1).setDetailDescriptions(Map.of("尽责性", "做事有条理，能在计划性和灵活性之间找到平衡。既能按计划推进工作，也能根据实际情况调整。"));
        scoreTemplates.get("conscientiousness").get(2).setDetailDescriptions(Map.of("尽责性", "严谨认真，做事有条不紊，注重细节和质量。在团队中是可靠的中坚力量，值得信赖。"));

        scoreTemplates.get("neuroticism").get(0).setDetailDescriptions(Map.of("情绪稳定性", "情绪稳定平和，不易受外界干扰，心理韧性较强。面对压力时能保持冷静，是团队中的稳定器。"));
        scoreTemplates.get("neuroticism").get(1).setDetailDescriptions(Map.of("情绪稳定性", "情绪状态基本稳定，偶尔会有波动，整体应对能力良好。能感知情绪变化但不会被情绪控制。"));
        scoreTemplates.get("neuroticism").get(2).setDetailDescriptions(Map.of("情绪稳定性", "情绪较为敏感，容易感到焦虑或压力，需要关注情绪管理。但敏感也可能带来更强的同理心和洞察力。"));

        scoreTemplates.get("openness").get(0).setDetailDescriptions(Map.of("开放性", "偏好熟悉和稳定，注重传统和已有经验。在熟悉的领域内表现稳健可靠。"));
        scoreTemplates.get("openness").get(1).setDetailDescriptions(Map.of("开放性", "对新事物持开放态度，能在传统与创新之间取得平衡。愿意尝试新方法但不会盲目追求变化。"));
        scoreTemplates.get("openness").get(2).setDetailDescriptions(Map.of("开放性", "充满好奇心，乐于尝试新事物，富有想象力和创造力。在创新和变革中能找到乐趣和动力。"));

        config.setScoreTemplates(scoreTemplates);

        // === 组合模板（10 个组合模式） ===
        List<RuleConfig.CombinationTemplate> combinations = new ArrayList<>();

        combinations.add(createCombination("外向稳定型",
                Map.of("extraversion", "high", "neuroticism", "low"),
                "该人物属于【外向稳定型】人格，社交积极且情绪稳定。在团队中通常是活跃分子，同时又能保持理性冷静。适合从事需要大量人际互动且要求情绪稳定的工作。本分析基于关键词规则生成，可能存在偏差，仅供初步参考。"));

        combinations.add(createCombination("外向敏感型",
                Map.of("extraversion", "high", "neuroticism", "high"),
                "该人物属于【外向敏感型】人格，热情外向但情绪波动较大。他们渴望社交连接，同时也容易受到外界反馈的影响。建议关注情绪管理能力的提升。本分析基于关键词规则生成，可能存在偏差，仅供初步参考。"));

        combinations.add(createCombination("内向稳定型",
                Map.of("extraversion", "low", "neuroticism", "low"),
                "该人物属于【内向稳定型】人格，安静沉稳且内心平和。他们不追求喧闹的社交场合，但在需要时能稳定发挥。适合需要深度思考和独立完成的工作。本分析基于关键词规则生成，可能存在偏差，仅供初步参考。"));

        combinations.add(createCombination("内向敏感型",
                Map.of("extraversion", "low", "neuroticism", "high"),
                "该人物属于【内向敏感型】人格，偏好独处且情绪较为敏感。他们可能容易感到焦虑，在社交场合中需要更多能量来应对。但也可能因此拥有细腻的观察力和深刻的思考能力。本分析基于关键词规则生成，可能存在偏差，仅供初步参考。"));

        combinations.add(createCombination("进取实干型",
                Map.of("conscientiousness", "high", "openness", "high"),
                "该人物属于【进取实干型】人格，既有条理又勇于创新。他们既能高效完成既定任务，又乐于尝试新方法。是团队中推动变革和落地的核心力量。本分析基于关键词规则生成，可能存在偏差，仅供初步参考。"));

        combinations.add(createCombination("保守谨慎型",
                Map.of("conscientiousness", "high", "openness", "low"),
                "该人物属于【保守谨慎型】人格，严谨守规矩但可能缺乏变通。他们做事可靠、值得信赖，适合需要高标准和规范的工作环境。本分析基于关键词规则生成，可能存在偏差，仅供初步参考。"));

        combinations.add(createCombination("随性创新型",
                Map.of("conscientiousness", "low", "openness", "high"),
                "该人物属于【随性创新型】人格，创意丰富但可能缺乏条理。他们充满灵感，但需要配合执行型伙伴来将想法落地。本分析基于关键词规则生成，可能存在偏差，仅供初步参考。"));

        combinations.add(createCombination("随性散漫型",
                Map.of("conscientiousness", "low", "openness", "low"),
                "该人物属于【随性散漫型】人格，缺乏规划且安于现状。他们可能不喜欢被约束，但也可能因此缺乏进取动力。建议建立基本的目标管理系统。本分析基于关键词规则生成，可能存在偏差，仅供初步参考。"));

        combinations.add(createCombination("社交领导者",
                Map.of("extraversion", "high", "conscientiousness", "high"),
                "该人物属于【社交领导者】人格，善于组织且有号召力。他们既能活跃团队氛围，又能确保目标达成。是天生的团队领导或项目经理。本分析基于关键词规则生成，可能存在偏差，仅供初步参考。"));

        combinations.add(createCombination("独立探索者",
                Map.of("extraversion", "low", "openness", "high"),
                "该人物属于【独立探索者】人格，喜欢独自钻研新事物。他们不依赖外部刺激，内在驱动力强，适合研究型或创意型工作。本分析基于关键词规则生成，可能存在偏差，仅供初步参考。"));

        config.setCombinationTemplates(combinations);

        // === 行为模式模板 ===
        List<RuleConfig.BehaviorTemplate> behaviorTemplates = new ArrayList<>();

        behaviorTemplates.add(createBehavior(
                Map.of("extraversion", "high", "conscientiousness", "high"),
                "主动规划型", "开放表达型", "引领型", "计划驱动，高效执行",
                "该人物行为模式偏向主动和高效，善于规划并推动执行。在团队中自然承担组织者和推动者的角色。"));

        behaviorTemplates.add(createBehavior(
                Map.of("extraversion", "high", "agreeableness", "high"),
                "协商共识型", "热情感染型", "凝聚型", "团队协作，氛围导向",
                "该人物善于通过沟通和协作推动事务，注重团队氛围和人际关系。适合需要高度协作的工作环境。"));

        behaviorTemplates.add(createBehavior(
                Map.of("conscientiousness", "high", "openness", "low"),
                "稳健保守型", "规范严谨型", "制度型", "按部就班，注重质量",
                "该人物行为模式偏向稳健和规范，重视规则和流程。在需要高标准和一致性的环境中表现优异。"));

        behaviorTemplates.add(createBehavior(
                Map.of("extraversion", "low", "conscientiousness", "high"),
                "独立深思型", "简洁精准型", "专业指导型", "专注深入，独立完成",
                "该人物偏好独立工作，注重质量和深度。在专业领域内能产出高质量成果。"));

        behaviorTemplates.add(createBehavior(
                Map.of("openness", "high", "neuroticism", "low"),
                "创新适应型", "灵活多变型", "愿景型", "创意驱动，快速迭代",
                "该人物行为模式偏向创新和灵活，善于在变化中找到机会。适合创新型和创业型环境。"));

        config.setBehaviorTemplates(behaviorTemplates);

        // === 价值观念模板 ===
        List<RuleConfig.ValueTemplate> valueTemplates = new ArrayList<>();

        valueTemplates.add(createValue(
                Map.of("conscientiousness", "high", "openness", "high"),
                List.of("成就", "成长", "创新"),
                Map.of("成就", 1, "成长", 2, "创新", 3),
                "自我实现与持续进步",
                "该人物的核心价值体系以成就和成长为导向，注重通过创新和学习实现自我超越。"));

        valueTemplates.add(createValue(
                Map.of("extraversion", "high", "agreeableness", "high"),
                List.of("关系", "和谐", "社交"),
                Map.of("关系", 1, "和谐", 2, "社交", 3),
                "社会连接与归属感",
                "该人物重视人际关系和社会连接，通过与他人的积极互动获得满足感。"));

        valueTemplates.add(createValue(
                Map.of("conscientiousness", "high", "agreeableness", "low"),
                List.of("成就", "独立", "效率"),
                Map.of("成就", 1, "独立", 2, "效率", 3),
                "目标达成与自主掌控",
                "该人物以目标达成为导向，重视效率和自主性，倾向于独立完成任务。"));

        valueTemplates.add(createValue(
                Map.of("openness", "high", "extraversion", "low"),
                List.of("知识", "探索", "独立"),
                Map.of("知识", 1, "探索", 2, "独立", 3),
                "知识探索与独立思考",
                "该人物以知识获取和深度探索为核心价值，重视独立思考和创新发现。"));

        valueTemplates.add(createValue(
                Map.of("neuroticism", "low", "agreeableness", "high"),
                List.of("稳定", "和谐", "关怀"),
                Map.of("稳定", 1, "和谐", 2, "关怀", 3),
                "内心平和与社会关怀",
                "该人物重视内心平和与人际和谐，通过关怀他人和维持稳定获得满足。"));

        config.setValueTemplates(valueTemplates);

        return config;
    }

    // ========== 辅助构造方法 ==========

    private RuleConfig.KeywordRule kw(String keyword, int weight,
                                        List<String> intensifiers, List<String> negators) {
        RuleConfig.KeywordRule rule = new RuleConfig.KeywordRule();
        rule.setKeyword(keyword);
        rule.setWeight(weight);
        rule.setIntensifiers(intensifiers);
        rule.setNegators(negators);
        return rule;
    }

    private RuleConfig.ScoreTemplate createTemplate(int min, int max, String label,
                                                      String desc, Map<String, String> details) {
        RuleConfig.ScoreTemplate t = new RuleConfig.ScoreTemplate();
        t.setMinScore(min);
        t.setMaxScore(max);
        t.setLabel(label);
        t.setDescription(desc);
        t.setDetailDescriptions(details);
        return t;
    }

    private RuleConfig.CombinationTemplate createCombination(String name,
                                                               Map<String, String> conditions,
                                                               String comment) {
        RuleConfig.CombinationTemplate t = new RuleConfig.CombinationTemplate();
        t.setName(name);
        t.setConditions(conditions);
        t.setComment(comment);
        return t;
    }

    private RuleConfig.BehaviorTemplate createBehavior(Map<String, String> conditions,
                                                         String decision, String comm,
                                                         String leadership, String work,
                                                         String desc) {
        RuleConfig.BehaviorTemplate t = new RuleConfig.BehaviorTemplate();
        t.setConditions(conditions);
        t.setDecisionStyle(decision);
        t.setCommunicationStyle(comm);
        t.setLeadershipStyle(leadership);
        t.setWorkHabits(work);
        t.setDescription(desc);
        return t;
    }

    private RuleConfig.ValueTemplate createValue(Map<String, String> conditions,
                                                   List<String> coreValues,
                                                   Map<String, Integer> ranking,
                                                   String motivation, String desc) {
        RuleConfig.ValueTemplate t = new RuleConfig.ValueTemplate();
        t.setConditions(conditions);
        t.setCoreValues(coreValues);
        t.setValueRanking(ranking);
        t.setMotivation(motivation);
        t.setDescription(desc);
        return t;
    }
}
