/**
 * 公共类型定义
 * 对齐后端 com.sca.common.model.ApiResponse 统一响应格式
 */

/** 统一API响应格式 */
export interface ApiResponse<T = unknown> {
  code: number
  message: string
  data: T
  timestamp: number
}

/** 分页参数 */
export interface PageParams {
  page: number
  size: number
}

/** 分页结果 */
export interface PageResult<T> {
  list: T[]
  total: number
  page: number
  size: number
}
