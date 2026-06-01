package com.sca.portrait.service.impl;

import com.sca.common.constant.ApiConstant;
import com.sca.common.exception.BusinessException;
import com.sca.common.exception.ErrorCode;
import com.sca.portrait.model.entity.AnalysisResult;
import com.sca.portrait.model.entity.PersonProfile;
import com.sca.portrait.model.vo.AnalysisResultVO;
import com.sca.portrait.repository.AnalysisRepository;
import com.sca.portrait.repository.PersonRepository;
import com.sca.portrait.service.AnalysisService;
import com.sca.portrait.service.LlmService;
import com.sca.portrait.service.RuleEngineService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 分析评价服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnalysisServiceImpl implements AnalysisService {

    private final AnalysisRepository analysisRepository;
    private final PersonRepository personRepository;
    private final LlmService llmService;
    private final RuleEngineService ruleEngineService;

    @Override
    public AnalysisResultVO analyze(String personId) {
        return analyze(personId, false);
    }

    @Override
    public AnalysisResultVO analyze(String personId, boolean useFallback) {
        // 1. 查询人物画像
        PersonProfile profile = personRepository.findById(personId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PERSON_NOT_FOUND));

        // 2. 判断分析模式
        boolean llmAvailable = llmService.isAvailable();
        boolean shouldUseFallback = useFallback || !llmAvailable;

        AnalysisResult result;

        if (shouldUseFallback && ruleEngineService.isAvailable()) {
            // 降级：规则引擎分析
            log.info("使用规则引擎进行个性分析（降级模式），personId={}", personId);
            result = ruleEngineService.generateAnalysis(profile);
            result.setAnalysisMode("rule");
        } else if (llmAvailable) {
            // LLM 分析（待实现）
            log.info("LLM可用，但分析逻辑待实现，personId={}", personId);
            result = new AnalysisResult();
            result.setPersonId(personId);
            result.setUserId(ApiConstant.DEFAULT_USER_ID);
            result.setAnalysisTime(LocalDateTime.now());
            result.setComprehensiveComment("LLM分析功能开发中...");
            result.setAnalysisMode("llm");
        } else {
            // 无可用分析方案
            log.warn("LLM不可用且规则引擎未加载，personId={}", personId);
            result = new AnalysisResult();
            result.setPersonId(personId);
            result.setUserId(ApiConstant.DEFAULT_USER_ID);
            result.setAnalysisTime(LocalDateTime.now());
            result.setComprehensiveComment("分析服务暂不可用");
            result.setAnalysisMode("none");
        }

        result.setPersonId(personId);
        result.setUserId(ApiConstant.DEFAULT_USER_ID);
        if (result.getAnalysisTime() == null) {
            result.setAnalysisTime(LocalDateTime.now());
        }

        AnalysisResult saved = analysisRepository.save(result);
        return AnalysisResultVO.fromEntity(saved);
    }

    @Override
    public AnalysisResultVO getAnalysisById(String analysisId) {
        AnalysisResult result = analysisRepository.findById(analysisId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ANALYSIS_NOT_FOUND));
        return AnalysisResultVO.fromEntity(result);
    }

    @Override
    public AnalysisResultVO getAnalysisByPersonId(String personId) {
        AnalysisResult result = analysisRepository.findLatestByPersonId(personId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ANALYSIS_NOT_FOUND));
        return AnalysisResultVO.fromEntity(result);
    }
}
