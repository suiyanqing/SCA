<template>
  <div class="home-view">
    <div class="home-hero">
      <h1>社交沟通评估平台</h1>
      <p class="home-subtitle">Social Communication Assessment</p>
      <p class="home-desc">基于 AI 大语言模型，自动生成人物画像与性格分析报告</p>
      <div class="home-actions">
        <el-button type="primary" size="large" @click="$router.push('/character-portrait/create')">
          创建人物画像
        </el-button>
        <el-button size="large" @click="$router.push('/character-portrait/history')">
          查看历史记录
        </el-button>
      </div>
    </div>
    <div class="home-features">
      <el-card v-for="feat in features" :key="feat.title" class="feature-card">
        <template #header>
          <div class="feature-title">
            <el-icon :size="20"><component :is="feat.icon" /></el-icon>
            <span>{{ feat.title }}</span>
          </div>
        </template>
        <p>{{ feat.desc }}</p>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Files, DataAnalysis, Clock } from '@element-plus/icons-vue'

const features = [
  { title: '人物画像生成', desc: '输入文字描述或上传文档，AI 自动生成结构化人物画像', icon: Files },
  { title: '深度个性分析', desc: '多维度分析性格特质、行为模式与价值观念', icon: DataAnalysis },
  { title: '历史记录管理', desc: '查看和管理历史创建的人物画像与分析记录', icon: Clock }
]
</script>

<style scoped>
.home-view {
  max-width: 900px;
  margin: 0 auto;
  padding: 60px 20px;
}
.home-hero {
  text-align: center;
  margin-bottom: 60px;
}
.home-hero h1 {
  font-size: 2.4rem;
  margin-bottom: 8px;
  color: var(--el-text-color-primary);
}
.home-subtitle {
  font-size: 1.1rem;
  color: var(--el-color-primary);
  margin-bottom: 12px;
}
.home-desc {
  color: var(--el-text-color-secondary);
  margin-bottom: 32px;
}
.home-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
}
.home-features {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}
.feature-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
}
@media (max-width: 768px) {
  .home-features {
    grid-template-columns: 1fr;
  }
}
</style>
