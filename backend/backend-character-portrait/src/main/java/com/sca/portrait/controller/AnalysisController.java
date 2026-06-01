package com.sca.portrait.controller;

import com.sca.common.constant.ApiConstant;
import com.sca.common.model.ApiResponse;
import com.sca.portrait.model.entity.AnalysisResult;
import com.sca.portrait.model.vo.AnalysisResultVO;
import com.sca.portrait.service.AnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 分析评价控制器
 * 提供个性分析相关接口
 */
@Tag(name = "分析评价", description = "人物画像的个性分析评价接口")
@RestController
@RequestMapping(ApiConstant.API_PREFIX + "/analyses")
@RequiredArgsConstructor
public class AnalysisController {

    private final AnalysisService analysisService;

    @Operation(summary = "执行个性分析评价")
    @PostMapping("/persons/{personId}")
    public ApiResponse<AnalysisResultVO> analyze(
            @PathVariable String personId,
            @RequestParam(required = false, defaultValue = "false") boolean useFallback) {
        AnalysisResultVO vo = analysisService.analyze(personId, useFallback);
        return ApiResponse.success("分析完成", vo);
    }

    @Operation(summary = "查询分析结果")
    @GetMapping("/{analysisId}")
    public ApiResponse<AnalysisResultVO> getById(@PathVariable String analysisId) {
        AnalysisResultVO vo = analysisService.getAnalysisById(analysisId);
        return ApiResponse.success(vo);
    }

    @Operation(summary = "查询人物的所有分析记录")
    @GetMapping("/persons/{personId}")
    public ApiResponse<AnalysisResultVO> getByPersonId(@PathVariable String personId) {
        AnalysisResultVO vo = analysisService.getAnalysisByPersonId(personId);
        return ApiResponse.success(vo);
    }

    @Operation(summary = "重新分析人物个性")
    @PostMapping("/{personId}/reanalyze")
    public ApiResponse<AnalysisResultVO> reanalyze(
            @PathVariable String personId,
            @RequestParam(required = false, defaultValue = "false") boolean useFallback) {
        AnalysisResultVO vo = analysisService.analyze(personId, useFallback);
        return ApiResponse.success("重新分析完成", vo);
    }
}
