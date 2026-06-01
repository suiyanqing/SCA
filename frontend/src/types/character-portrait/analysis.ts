/**
 * 分析评价相关类型定义
 * 完全对齐后端实体 / VO 结构
 *
 * 后端包路径：
 *   entity: com.sca.portrait.model.entity.AnalysisResult
 *   vo:     com.sca.portrait.model.vo.AnalysisResultVO
 */

// ===== 内部类（对齐 AnalysisResult 内部静态类） =====

/** 性格特质分析（大五人格模型） */
export interface PersonalityTraits {
  /** 外向性评分 (1-10) */
  extraversion: number
  /** 宜人性评分 (1-10) */
  agreeableness: number
  /** 尽责性评分 (1-10) */
  conscientiousness: number
  /** 神经质评分 (1-10) */
  neuroticism: number
  /** 开放性评分 (1-10) */
  openness: number
  /** 综合性格描述 */
  description: string
  /** 各维度的详细说明 */
  detailDescriptions: Record<string, string>
}

/** 行为模式分析 */
export interface BehaviorPatterns {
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

/** 价值观念分析 */
export interface ValueSystem {
  /** 核心价值观列表 */
  coreValues: string[]
  /** 价值排序 */
  valueRanking: Record<string, number>
  /** 动机分析 */
  motivation: string
  /** 综合描述 */
  description: string
}

// ===== VO（对齐 AnalysisResultVO） =====

/** 分析结果视图对象（返回给前端） */
export interface AnalysisResultVO {
  id: string
  personId: string
  userId: string
  personalityTraits: PersonalityTraits
  behaviorPatterns: BehaviorPatterns
  valueSystem: ValueSystem
  /** 综合评分（各维度雷达图数据） */
  dimensionScores: Record<string, number>
  /** 综合评语 */
  comprehensiveComment: string
  analysisTime: string
  /** 分析模式：llm / rule / none */
  analysisMode?: string
}
