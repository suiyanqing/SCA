package com.sca.portrait.controller;

import com.sca.common.constant.ApiConstant;
import com.sca.common.model.ApiResponse;
import com.sca.portrait.model.entity.RuleConfig;
import com.sca.portrait.model.vo.RuleConfigVO;
import com.sca.portrait.repository.RuleConfigRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 规则配置管理控制器
 * <p>
 * 提供规则的 CRUD 接口，前端可直接管理关键词和评分规则。
 * MVP 阶段不做权限控制。
 */
@Slf4j
@Tag(name = "规则管理", description = "降级方案规则配置的增删改查接口")
@RestController
@RequestMapping(ApiConstant.API_PREFIX + "/rules")
@RequiredArgsConstructor
public class RuleController {

    private final RuleConfigRepository ruleConfigRepository;

    @Operation(summary = "获取规则配置")
    @GetMapping("/config")
    public ApiResponse<RuleConfigVO> getConfig() {
        RuleConfig config = ruleConfigRepository.load();
        if (config == null) {
            return ApiResponse.success(null);
        }
        return ApiResponse.success(RuleConfigVO.fromEntity(config));
    }

    @Operation(summary = "更新规则配置（全量替换）")
    @PutMapping("/config")
    public ApiResponse<RuleConfigVO> updateConfig(@RequestBody RuleConfigVO vo) {
        RuleConfig config = vo.toEntity();
        ruleConfigRepository.save(config);
        log.info("规则配置已更新，版本: {}", config.getVersion());
        return ApiResponse.success("规则配置已更新", RuleConfigVO.fromEntity(config));
    }

    @Operation(summary = "重置为默认规则配置")
    @PostMapping("/config/reset")
    public ApiResponse<String> resetConfig() {
        // 删除现有配置
        try {
            java.nio.file.Files.deleteIfExists(ruleConfigRepository.getConfigFilePath());
        } catch (Exception e) {
            log.warn("删除规则配置文件失败", e);
        }
        // 返回成功，下次启动时自动生成默认配置
        return ApiResponse.success("规则配置已重置，重启后生效");
    }
}
