/**
 * 文档管理 API 客户端
 * 对齐后端 DocumentController
 * 路径前缀: /api/v1/documents
 *
 * 注意：获取文档内容路径为 /{documentId}/content（非计划书中的 /{id}）
 */

import request from '@/api/request'
import type { DocumentInfo } from '@/types/character-portrait/document'

/** 上传文档（multipart/form-data） */
export function uploadDocument(file: File): Promise<DocumentInfo> {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/documents/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

/** 获取文档解析后的文本内容 */
export function getDocumentContent(documentId: string): Promise<string> {
  return request.get(`/documents/${documentId}/content`)
}

/** 删除文档 */
export function deleteDocument(documentId: string): Promise<void> {
  return request.delete(`/documents/${documentId}`)
}
