package com.sca.portrait.service;

import com.sca.portrait.model.vo.AnalysisResultVO;

/**
 * 分析评价服务接口
 */
public interface AnalysisService {

    /**
     * 对指定人物执行个性分析评价
     */
    AnalysisResultVO analyze(String personId);

    /**
     * 对指定人物执行个性分析评价（支持降级模式）
     */
    AnalysisResultVO analyze(String personId, boolean useFallback);

    /**
     * 根据分析ID查询分析结果
     */
    AnalysisResultVO getAnalysisById(String analysisId);

    /**
     * 查询某个人物的最新分析结果
     */
    AnalysisResultVO getAnalysisByPersonId(String personId);
}
