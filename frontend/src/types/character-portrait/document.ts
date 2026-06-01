/**
 * 文档相关类型定义
 * 对齐后端 com.sca.portrait.model.entity.DocumentInfo
 */

/** 文档信息 */
export interface DocumentInfo {
  /** 文档唯一ID */
  id: string
  /** 用户ID */
  userId: string
  /** 原始文件名 */
  originalFileName: string
  /** 存储后的文件名 */
  storedFileName: string
  /** 文件类型（扩展名） */
  fileType: string
  /** 文件大小（字节） */
  fileSize: number
  /** 解析后的文本内容 */
  parsedContent: string
  /** 上传时间 */
  uploadTime: string
}
