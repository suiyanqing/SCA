/**
 * 全局状态管理
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  /** 应用标题 */
  const title = ref('SCA 社交沟通评估')

  /** 侧边栏折叠 */
  const sidebarCollapsed = ref(false)

  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  return { title, sidebarCollapsed, toggleSidebar }
})
