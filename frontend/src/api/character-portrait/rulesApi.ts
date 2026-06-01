/**
 * 规则配置 API 客户端
 * 路径前缀: /api/v1/rules
 */

import request from '@/api/request'
import type { RuleConfigVO } from '@/types/character-portrait/rules'

/** 获取规则配置 */
export function getRuleConfig(): Promise<RuleConfigVO> {
  return request.get('/rules/config')
}

/** 更新规则配置（全量替换） */
export function updateRuleConfig(config: RuleConfigVO): Promise<RuleConfigVO> {
  return request.put('/rules/config', config)
}

/** 重置为默认规则配置 */
export function resetRuleConfig(): Promise<void> {
  return request.post('/rules/config/reset')
}
