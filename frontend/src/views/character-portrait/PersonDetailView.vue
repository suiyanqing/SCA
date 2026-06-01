<template>
  <div class="page-container">
    <div class="page-header">
      <el-button text @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon> 返回
      </el-button>
      <h2>人物画像详情</h2>
      <AnalysisModeTag :mode="profile?.analysisMode" />
    </div>

    <div v-if="loading" class="loading-wrap">
      <el-skeleton :rows="10" animated />
    </div>

    <template v-else-if="profile">
      <!-- 基本信息卡片 -->
      <el-card class="section-card">
        <template #header><span class="card-title">基本信息</span></template>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="姓名">{{ profile.name }}</el-descriptions-item>
          <el-descriptions-item label="性别">{{ profile.gender }}</el-descriptions-item>
          <el-descriptions-item label="年龄段">{{ profile.ageRange }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ profile.createTime }}</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- 语言表达特征 -->
      <el-card v-if="profile.languageExpression" class="section-card">
        <template #header><span class="card-title">语言表达特征</span></template>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="语言风格">{{ profile.languageExpression.style }}</el-descriptions-item>
          <el-descriptions-item label="用词特点">{{ profile.languageExpression.vocabulary }}</el-descriptions-item>
          <el-descriptions-item label="逻辑表达">{{ profile.languageExpression.logicPattern }}</el-descriptions-item>
          <el-descriptions-item label="沟通偏好">{{ profile.languageExpression.communicationPreference }}</el-descriptions-item>
        </el-descriptions>
        <p class="desc-text">{{ profile.languageExpression.description }}</p>
      </el-card>

      <!-- 肢体动作特征 -->
      <el-card v-if="profile.bodyLanguages?.length" class="section-card">
        <template #header><span class="card-title">肢体动作特征</span></template>
        <div v-for="(item, i) in profile.bodyLanguages" :key="i" class="body-item">
          <div class="body-header">
            <el-tag :type="item.confidence === 'inferred' ? 'warning' : 'success'" size="small">
              {{ item.confidence === 'inferred' ? '推断存疑' : '直接提取' }}
            </el-tag>
            <span class="body-category">{{ item.category }}</span>
          </div>
          <p class="desc-text">{{ item.description }}</p>
          <div v-if="item.examples?.length" class="examples">
            <span class="examples-label">示例：</span>
            <el-tag v-for="(ex, j) in item.examples" :key="j" size="small" class="example-tag">
              {{ ex }}
            </el-tag>
          </div>
        </div>
      </el-card>

      <!-- 身份背景 -->
      <el-card v-if="profile.identityBackground" class="section-card">
        <template #header><span class="card-title">身份背景</span></template>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="职业">{{ profile.identityBackground.occupation }}</el-descriptions-item>
          <el-descriptions-item label="学历">{{ profile.identityBackground.education }}</el-descriptions-item>
          <el-descriptions-item label="组织">{{ profile.identityBackground.organization }}</el-descriptions-item>
          <el-descriptions-item label="角色">{{ profile.identityBackground.role }}</el-descriptions-item>
          <el-descriptions-item label="社会地位" :span="2">{{ profile.identityBackground.socialStatus }}</el-descriptions-item>
        </el-descriptions>
        <p class="desc-text">{{ profile.identityBackground.description }}</p>
      </el-card>

      <!-- 个人经历 -->
      <el-card v-if="profile.personalExperiences?.length" class="section-card">
        <template #header><span class="card-title">个人经历</span></template>
        <el-timeline>
          <el-timeline-item
            v-for="(exp, i) in profile.personalExperiences"
            :key="i"
            :timestamp="exp.timeRange"
            placement="top"
          >
            <el-card shadow="hover">
              <p><el-tag size="small">{{ exp.type }}</el-tag></p>
              <p>{{ exp.description }}</p>
              <div v-if="exp.keyEvents?.length">
                <el-tag v-for="(ev, j) in exp.keyEvents" :key="j" size="small" class="example-tag">
                  {{ ev }}
                </el-tag>
              </div>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </el-card>

      <!-- 综合概述 -->
      <el-card v-if="profile.summary" class="section-card">
        <template #header><span class="card-title">综合概述</span></template>
        <p class="desc-text">{{ profile.summary }}</p>
      </el-card>

      <!-- 操作按钮 -->
      <div class="action-bar">
        <el-button type="primary" @click="$router.push(`/character-portrait/analysis/${profile.id}`)">
          个性分析评价
        </el-button>
        <el-button @click="$router.push('/character-portrait/history')">返回列表</el-button>
      </div>
    </template>

    <el-empty v-else description="未找到人物画像" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'
import { getPersonById } from '@/api/character-portrait/personApi'
import AnalysisModeTag from '@/components/character-portrait/AnalysisModeTag.vue'
import type { PersonProfileVO } from '@/types/character-portrait/person'

const route = useRoute()
const profile = ref<PersonProfileVO | null>(null)
const loading = ref(true)

onMounted(async () => {
  try {
    const id = route.params.id as string
    profile.value = await getPersonById(id)
  } catch (e: any) {
    console.error(e)
  } finally {
    loading.value = false
  }
})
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
.body-item {
  padding: 12px 0;
  border-bottom: 1px solid var(--el-border-color-lighter);
}
.body-item:last-child {
  border-bottom: none;
}
.body-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}
.body-category {
  font-weight: 600;
}
.examples {
  margin-top: 8px;
}
.examples-label {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}
.example-tag {
  margin-right: 6px;
  margin-top: 4px;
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
