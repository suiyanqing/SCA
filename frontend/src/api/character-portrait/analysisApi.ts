/**
 * 分析评价 API 客户端
 * 对齐后端 AnalysisController
 * 路径前缀: /api/v1/analyses
 *
 * 注意：后端实际路径与项目计划书有差异：
 *   - 执行分析: POST /api/v1/analyses/persons/{personId}
 *   - 按人物查询: GET /api/v1/analyses/persons/{personId}
 *   - 按分析ID查询: GET /api/v1/analyses/{analysisId}
 *   - 重新分析: 后端暂未实现，预留接口
 */

import request from '@/api/request'
import type { AnalysisResultVO } from '@/types/character-portrait/analysis'

/** 对指定人物执行个性分析评价 */
export function analyzePerson(personId: string, useFallback: boolean = false): Promise<AnalysisResultVO> {
  return request.post(`/analyses/persons/${personId}`, null, { params: { useFallback } })
}

/** 根据分析ID查询分析结果 */
export function getAnalysisById(analysisId: string): Promise<AnalysisResultVO> {
  return request.get(`/analyses/${analysisId}`)
}

/** 查询某个人物的最新分析结果 */
export function getAnalysisByPersonId(personId: string): Promise<AnalysisResultVO> {
  return request.get(`/analyses/persons/${personId}`)
}

/**
 * 重新分析人物个性
 * POST /api/v1/analyses/{personId}/reanalyze
 */
export function reanalyzePerson(personId: string, useFallback: boolean = false): Promise<AnalysisResultVO> {
  return request.post(`/analyses/${personId}/reanalyze`, null, { params: { useFallback } })
}
