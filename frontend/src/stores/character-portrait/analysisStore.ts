/**
 * 分析评价模块状态管理
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { analyzePerson, getAnalysisByPersonId } from '@/api/character-portrait/analysisApi'
import type { AnalysisResultVO } from '@/types/character-portrait/analysis'

export const useAnalysisStore = defineStore('character-portrait-analysis', () => {
  const currentResult = ref<AnalysisResultVO | null>(null)
  const loading = ref(false)
  const analyzing = ref(false)

  async function loadAnalysis(personId: string) {
    loading.value = true
    try {
      currentResult.value = await getAnalysisByPersonId(personId)
    } catch {
      currentResult.value = null
    } finally {
      loading.value = false
    }
  }

  async function runAnalysis(personId: string) {
    analyzing.value = true
    try {
      currentResult.value = await analyzePerson(personId)
    } finally {
      analyzing.value = false
    }
  }

  return { currentResult, loading, analyzing, loadAnalysis, runAnalysis }
})
