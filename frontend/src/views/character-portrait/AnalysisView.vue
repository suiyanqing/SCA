<template>
  <div class="page-container">
    <div class="page-header">
      <el-button text @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon> 返回
      </el-button>
      <h2>个性分析评价</h2>
      <AnalysisModeTag :mode="result?.analysisMode" />
    </div>

    <div v-if="loading" class="loading-wrap">
      <el-skeleton :rows="10" animated />
    </div>

    <template v-else-if="result">
      <!-- 性格特质（大五人格） -->
      <el-card class="section-card">
        <template #header><span class="card-title">性格特质分析（大五人格）</span></template>
        <div v-if="result.personalityTraits" class="traits-grid">
          <div class="trait-item">
            <div class="trait-label">外向性</div>
            <el-progress :percentage="result.personalityTraits.extraversion * 10" :stroke-width="12" />
          </div>
          <div class="trait-item">
            <div class="trait-label">宜人性</div>
            <el-progress :percentage="result.personalityTraits.agreeableness * 10" :stroke-width="12" color="#67c23a" />
          </div>
          <div class="trait-item">
            <div class="trait-label">尽责性</div>
            <el-progress :percentage="result.personalityTraits.conscientiousness * 10" :stroke-width="12" color="#e6a23c" />
          </div>
          <div class="trait-item">
            <div class="trait-label">神经质</div>
            <el-progress :percentage="result.personalityTraits.neuroticism * 10" :stroke-width="12" color="#f56c6c" />
          </div>
          <div class="trait-item">
            <div class="trait-label">开放性</div>
            <el-progress :percentage="result.personalityTraits.openness * 10" :stroke-width="12" color="#909399" />
          </div>
        </div>
        <p class="desc-text">{{ result.personalityTraits?.description }}</p>
      </el-card>

      <!-- 行为模式 -->
      <el-card v-if="result.behaviorPatterns" class="section-card">
        <template #header><span class="card-title">行为模式分析</span></template>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="决策风格">{{ result.behaviorPatterns.decisionStyle }}</el-descriptions-item>
          <el-descriptions-item label="沟通风格">{{ result.behaviorPatterns.communicationStyle }}</el-descriptions-item>
          <el-descriptions-item label="领导风格">{{ result.behaviorPatterns.leadershipStyle }}</el-descriptions-item>
          <el-descriptions-item label="工作习惯">{{ result.behaviorPatterns.workHabits }}</el-descriptions-item>
        </el-descriptions>
        <p class="desc-text">{{ result.behaviorPatterns.description }}</p>
      </el-card>

      <!-- 价值观念 -->
      <el-card v-if="result.valueSystem" class="section-card">
        <template #header><span class="card-title">价值观念分析</span></template>
        <div class="values-wrap">
          <el-tag
            v-for="(val, i) in result.valueSystem.coreValues"
            :key="i"
            size="large"
            type="primary"
            effect="plain"
            class="value-tag"
          >
            {{ val }}
          </el-tag>
        </div>
        <p class="desc-text">动机分析：{{ result.valueSystem.motivation }}</p>
        <p class="desc-text">{{ result.valueSystem.description }}</p>
      </el-card>

      <!-- 综合评分 -->
      <el-card v-if="result.dimensionScores" class="section-card">
        <template #header><span class="card-title">综合评分</span></template>
        <div v-for="(score, dim) in result.dimensionScores" :key="dim" class="score-item">
          <span class="score-label">{{ dim }}</span>
          <el-progress :percentage="Math.round(score * 10)" :stroke-width="10" />
        </div>
      </el-card>

      <!-- 综合评语 -->
      <el-card v-if="result.comprehensiveComment" class="section-card">
        <template #header><span class="card-title">综合评语</span></template>
        <p class="desc-text">{{ result.comprehensiveComment }}</p>
      </el-card>

      <!-- 操作按钮 -->
      <div class="action-bar">
        <el-button
          type="warning"
          :loading="analyzing"
          @click="handleReanalyze"
        >
          重新分析
        </el-button>
        <el-button @click="$router.push('/character-portrait/history')">返回列表</el-button>
      </div>
    </template>

    <el-empty v-else description="未找到分析结果">
      <el-button type="primary" @click="handleAnalyze">开始分析</el-button>
    </el-empty>

    <!-- 降级弹窗 -->
    <LlmFallbackDialog
      v-model="showFallbackDialog"
      @confirm="handleFallbackConfirm"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { analyzePerson, getAnalysisByPersonId } from '@/api/character-portrait/analysisApi'
import { checkLlmStatus } from '@/api/character-portrait/llmApi'
import AnalysisModeTag from '@/components/character-portrait/AnalysisModeTag.vue'
import LlmFallbackDialog from '@/components/character-portrait/LlmFallbackDialog.vue'
import type { AnalysisResultVO } from '@/types/character-portrait/analysis'

const route = useRoute()
const result = ref<AnalysisResultVO | null>(null)
const loading = ref(true)
const analyzing = ref(false)
const showFallbackDialog = ref(false)

async function loadAnalysis() {
  const personId = route.params.personId as string
  try {
    result.value = await getAnalysisByPersonId(personId)
  } catch {
    result.value = null
  } finally {
    loading.value = false
  }
}

async function handleAnalyze() {
  const personId = route.params.personId as string
  handleAnalyzeWithCheck(personId)
}

async function handleFallbackConfirm(choice: 'rule' | 'cancel') {
  if (choice === 'cancel') return
  const personId = route.params.personId as string
  await doAnalyze(personId, true)
}

async function doAnalyze(personId: string, useFallback: boolean) {
  analyzing.value = true
  try {
    result.value = await analyzePerson(personId, useFallback)
    const msg = useFallback ? '分析完成（基于规则分析）' : '分析完成'
    ElMessage.success(msg)
  } catch (e: any) {
    ElMessage.error(e.message || '分析失败')
  } finally {
    analyzing.value = false
  }
}

function handleReanalyze() {
  const personId = route.params.personId as string
  handleAnalyzeWithCheck(personId)
}

async function handleAnalyzeWithCheck(personId: string) {
  // 先检查 LLM 状态
  try {
    const status = await checkLlmStatus()
    if (!status.llmAvailable && status.ruleEngineAvailable) {
      showFallbackDialog.value = true
      return
    }
  } catch {
    showFallbackDialog.value = true
    return
  }
  await doAnalyze(personId, false)
}

onMounted(loadAnalysis)
</script>

<style scoped>
.page-container {
  max-width: 900px;
  margin: 0 auto;
  padding: 24px 20px;
}
.page-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
}
.page-header h2 {
  margin: 0;
}
.section-card {
  margin-bottom: 20px;
}
.card-title {
  font-weight: 600;
  font-size: 16px;
}
.desc-text {
  margin-top: 12px;
  color: var(--el-text-color-regular);
  line-height: 1.8;
}
.traits-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 20px;
}
.trait-item {
  padding: 8px 0;
}
.trait-label {
  font-weight: 600;
  margin-bottom: 6px;
}
.values-wrap {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
}
.value-tag {
  font-size: 14px;
}
.score-item {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 12px;
}
.score-label {
  min-width: 80px;
  font-weight: 500;
}
.action-bar {
  display: flex;
  gap: 12px;
  margin-top: 24px;
}
.loading-wrap {
  padding: 24px;
}
</style>
