package com.sca.portrait.controller;

import com.sca.common.constant.ApiConstant;
import com.sca.common.model.ApiResponse;
import com.sca.portrait.service.LlmService;
import com.sca.portrait.service.RuleEngineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * LLM 状态控制器
 * <p>
 * 提供 LLM 服务可用性查询接口，前端据此决定是否弹窗提示降级。
 */
@Tag(name = "LLM状态", description = "LLM服务可用性检查")
@RestController
@RequestMapping(ApiConstant.API_PREFIX + "/llm")
@RequiredArgsConstructor
public class LlmStatusController {

    private final LlmService llmService;
    private final RuleEngineService ruleEngineService;

    @Operation(summary = "检查LLM服务状态")
    @GetMapping("/status")
    public ApiResponse<Map<String, Object>> checkStatus() {
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("llmAvailable", llmService.isAvailable());
        status.put("ruleEngineAvailable", ruleEngineService.isAvailable());
        return ApiResponse.success(status);
    }
}
