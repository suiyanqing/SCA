/**
 * 人物画像相关类型定义
 * 完全对齐后端实体 / VO / DTO 结构
 *
 * 后端包路径：
 *   entity: com.sca.portrait.model.entity.PersonProfile
 *   dto:    com.sca.portrait.model.dto.PersonProfileDTO
 *   vo:     com.sca.portrait.model.vo.PersonProfileVO
 */

// ===== 内部类（对齐 PersonProfile 内部静态类） =====

/** 语言表达特征 */
export interface LanguageExpression {
  /** 语言风格（正式/随意/幽默等） */
  style: string
  /** 用词特点 */
  vocabulary: string
  /** 逻辑表达特点 */
  logicPattern: string
  /** 沟通偏好 */
  communicationPreference: string
  /** 综合描述 */
  description: string
}

/** 肢体动作特征 */
export interface BodyLanguage {
  /** 分类（面部表情/姿态/手势等） */
  category: string
  /** 描述 */
  description: string
  /** 实例列举 */
  examples: string[]
  /** 置信度：direct(直接提取) / inferred(推断存疑) */
  confidence: 'direct' | 'inferred'
}

/** 身份背景 */
export interface IdentityBackground {
  /** 职业/行业 */
  occupation: string
  /** 学历 */
  education: string
  /** 组织/公司 */
  organization: string
  /** 角色定位 */
  role: string
  /** 社会地位 */
  socialStatus: string
  /** 综合描述 */
  description: string
}

/** 个人经历 */
export interface PersonalExperience {
  /** 经历类型（教育/职业/生活等） */
  type: string
  /** 时间段 */
  timeRange: string
  /** 描述 */
  description: string
  /** 关键事件 */
  keyEvents: string[]
}

// ===== VO（对齐 PersonProfileVO） =====

/** 人物画像视图对象（返回给前端） */
export interface PersonProfileVO {
  id: string
  userId: string
  name: string
  gender: string
  ageRange: string
  sourceText: string
  sourceDocumentId: string
  languageExpression: LanguageExpression
  bodyLanguages: BodyLanguage[]
  identityBackground: IdentityBackground
  personalExperiences: PersonalExperience[]
  summary: string
  createTime: string
  updateTime: string
  /** 分析模式：llm / rule / none */
  analysisMode?: string
}

// ===== DTO（对齐 PersonProfileDTO） =====

/** 人物画像创建/更新请求参数 */
export interface PersonProfileDTO {
  /** 人物姓名 */
  name: string
  /** 性别 */
  gender: string
  /** 年龄段 */
  ageRange: string
  /** 文字描述（用户输入的自由文本） */
  description: string
  /** 关联的文档ID（如果从文档生成） */
  sourceDocumentId?: string
  /** 是否使用降级方案（规则引擎分析） */
  useFallback?: boolean
}
