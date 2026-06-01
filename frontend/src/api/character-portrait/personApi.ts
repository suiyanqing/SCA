/**
 * 人物画像 API 客户端
 * 对齐后端 PersonController
 * 路径前缀: /api/v1/persons
 */

import request from '@/api/request'
import type { PersonProfileVO, PersonProfileDTO } from '@/types/character-portrait/person'

/** 创建人物画像 */
export function createPerson(data: PersonProfileDTO): Promise<PersonProfileVO> {
  return request.post('/persons', data)
}

/** 根据ID获取人物画像 */
export function getPersonById(id: string): Promise<PersonProfileVO> {
  return request.get(`/persons/${id}`)
}

/** 查询人物画像列表（支持关键字搜索 + 分页） */
export function listPersons(
  keyword?: string,
  page: number = 0,
  size: number = 20
): Promise<PersonProfileVO[]> {
  return request.get('/persons', { params: { keyword, page, size } })
}

/** 更新人物画像 */
export function updatePerson(id: string, data: PersonProfileDTO): Promise<PersonProfileVO> {
  return request.put(`/persons/${id}`, data)
}

/** 删除人物画像 */
export function deletePerson(id: string): Promise<void> {
  return request.delete(`/persons/${id}`)
}
