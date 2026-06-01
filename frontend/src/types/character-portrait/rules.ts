/**
 * 规则配置相关类型定义
 * 对齐后端 RuleConfig 实体
 */

/** 关键词评分规则 */
export interface KeywordRule {
  /** 关键词或短语 */
  keyword: string
  /** 权重（正值加分、负值减分） */
  weight: number
  /** 程度修饰词列表 */
  intensifiers?: string[]
  /** 否定前缀列表 */
  negators?: string[]
  /** 所属维度 */
  dimension?: string
}

/** 分数区间 → 描述模板 */
export interface ScoreTemplate {
  /** 最低分（含） */
  minScore: number
  /** 最高分（含） */
  maxScore: number
  /** 档位标签 */
  label: string
  /** 描述文本 */
  description: string
  /** 详细说明 */
  detailDescriptions?: Record<string, string>
}

/** 维度交叉组合模式 */
export interface CombinationTemplate {
  /** 组合名称 */
  name: string
  /** 组合条件 */
  conditions: Record<string, string>
  /** 综合评语 */
  comment: string
}

/** 行为模式模板 */
export interface BehaviorTemplate {
  /** 匹配条件 */
  conditions: Record<string, string>
  /** 决策风格 */
  decisionStyle: string
  /** 沟通风格 */
  communicationStyle: string
  /** 领导风格 */
  leadershipStyle: string
  /** 工作习惯 */
  workHabits: string
  /** 综合描述 */
  description: string
}

/** 价值观念模板 */
export interface ValueTemplate {
  /** 匹配条件 */
  conditions: Record<string, string>
  /** 核心价值观列表 */
  coreValues: string[]
  /** 价值排序 */
  valueRanking: Record<string, number>
  /** 动机分析 */
  motivation: string
  /** 综合描述 */
  description: string
}

/** 规则配置视图对象 */
export interface RuleConfigVO {
  version: string
  personalityKeywords: Record<string, KeywordRule[]>
  profileKeywords: Record<string, KeywordRule[]>
  scoreTemplates: Record<string, ScoreTemplate[]>
  combinationTemplates: CombinationTemplate[]
  behaviorTemplates: BehaviorTemplate[]
  valueTemplates: ValueTemplate[]
}
