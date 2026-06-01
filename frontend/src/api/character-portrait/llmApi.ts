/**
 * LLM 状态 API 客户端
 * 路径前缀: /api/v1/llm
 */

import request from '@/api/request'

/** LLM 服务状态 */
export interface LlmStatus {
  llmAvailable: boolean
  ruleEngineAvailable: boolean
}

/** 检查 LLM 服务状态 */
export function checkLlmStatus(): Promise<LlmStatus> {
  return request.get('/llm/status')
}
