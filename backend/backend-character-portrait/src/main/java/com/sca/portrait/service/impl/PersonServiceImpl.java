package com.sca.portrait.service.impl;

import com.sca.common.constant.ApiConstant;
import com.sca.common.exception.BusinessException;
import com.sca.common.exception.ErrorCode;
import com.sca.portrait.model.dto.PersonProfileDTO;
import com.sca.portrait.model.entity.PersonProfile;
import com.sca.portrait.model.vo.PersonProfileVO;
import com.sca.portrait.repository.PersonRepository;
import com.sca.portrait.service.LlmService;
import com.sca.portrait.service.PersonService;
import com.sca.portrait.service.RuleEngineService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 人物画像服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PersonServiceImpl implements PersonService {

    private final PersonRepository personRepository;
    private final LlmService llmService;
    private final RuleEngineService ruleEngineService;

    @Override
    public PersonProfileVO createProfile(PersonProfileDTO dto) {
        PersonProfile profile = new PersonProfile();
        profile.setUserId(ApiConstant.DEFAULT_USER_ID);
        profile.setName(dto.getName());
        profile.setGender(dto.getGender());
        profile.setAgeRange(dto.getAgeRange());
        profile.setSourceText(dto.getDescription());
        profile.setSourceDocumentId(dto.getSourceDocumentId());
        profile.setCreateTime(LocalDateTime.now());
        profile.setUpdateTime(LocalDateTime.now());

        // 判断是否使用降级方案
        boolean llmAvailable = llmService.isAvailable();
        boolean useFallback = dto.isUseFallback() || !llmAvailable;

        if (useFallback && ruleEngineService.isAvailable()) {
            // 降级：规则引擎分析
            log.info("使用规则引擎生成人物画像（降级模式）");
            PersonProfile dimensions = ruleEngineService.generateProfileDimensions(dto.getDescription());
            profile.setLanguageExpression(dimensions.getLanguageExpression());
            profile.setBodyLanguages(dimensions.getBodyLanguages());
            profile.setIdentityBackground(dimensions.getIdentityBackground());
            profile.setPersonalExperiences(dimensions.getPersonalExperiences());
            profile.setSummary(dimensions.getSummary());
            profile.setAnalysisMode("rule");
        } else if (llmAvailable) {
            // TODO: LLM 分析（待 LLM 部署后实现）
            log.info("LLM可用，但分析逻辑待实现");
            profile.setAnalysisMode("llm");
        } else {
            // 无可用分析方案
            log.warn("LLM不可用且规则引擎未加载，人物画像仅保存基本信息");
            profile.setAnalysisMode("none");
        }

        PersonProfile saved = personRepository.save(profile);
        return PersonProfileVO.fromEntity(saved);
    }

    @Override
    public PersonProfileVO getProfileById(String id) {
        PersonProfile profile = personRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.PERSON_NOT_FOUND));
        return PersonProfileVO.fromEntity(profile);
    }

    @Override
    public List<PersonProfileVO> listProfiles(String keyword, int page, int size) {
        List<PersonProfile> all = personRepository.findAll();

        // 简单关键字过滤
        if (keyword != null && !keyword.isEmpty()) {
            all = all.stream()
                    .filter(p -> p.getName() != null
                            && p.getName().contains(keyword))
                    .collect(Collectors.toList());
        }

        // 分页
        int fromIndex = page * size;
        if (fromIndex >= all.size()) {
            return List.of();
        }
        int toIndex = Math.min(fromIndex + size, all.size());

        return all.subList(fromIndex, toIndex).stream()
                .map(PersonProfileVO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public PersonProfileVO updateProfile(String id, PersonProfileDTO dto) {
        PersonProfile existing = personRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.PERSON_NOT_FOUND));

        if (dto.getName() != null) existing.setName(dto.getName());
        if (dto.getGender() != null) existing.setGender(dto.getGender());
        if (dto.getAgeRange() != null) existing.setAgeRange(dto.getAgeRange());
        if (dto.getDescription() != null) existing.setSourceText(dto.getDescription());
        existing.setUpdateTime(LocalDateTime.now());

        PersonProfile saved = personRepository.save(existing);
        return PersonProfileVO.fromEntity(saved);
    }

    @Override
    public void deleteProfile(String id) {
        if (personRepository.findById(id).isEmpty()) {
            throw new BusinessException(ErrorCode.PERSON_NOT_FOUND);
        }
        personRepository.deleteById(id);
    }
}
