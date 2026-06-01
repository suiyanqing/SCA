/**
 * Axios 请求封装
 * 统一拦截处理 ApiResponse { code, message, data, timestamp } 格式
 */

import axios from 'axios'
import type { AxiosInstance, AxiosResponse } from 'axios'
import type { ApiResponse } from '@/types/common'

const instance: AxiosInstance = axios.create({
  baseURL: '/api/v1',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
instance.interceptors.request.use(
  (config) => {
    // MVP 阶段无需 token，预留后期扩展
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器：统一解包 ApiResponse
instance.interceptors.response.use(
  (response: AxiosResponse<ApiResponse>) => {
    const res = response.data
    // 后端统一返回 { code, message, data, timestamp }
    if (res.code === 200) {
      return res.data as any
    }
    // 业务错误
    const errMsg = res.message || '请求失败'
    console.error(`[API Error] code=${res.code}, message=${errMsg}`)
    return Promise.reject(new Error(errMsg))
  },
  (error) => {
    // 网络错误 / 超时
    const message = error.response?.data?.message || error.message || '网络请求异常'
    console.error(`[Network Error] ${message}`)
    return Promise.reject(new Error(message))
  }
)

export default instance
