<template>
  <div class="page-container">
    <div class="page-header">
      <el-button text @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon> 返回
      </el-button>
      <h2>规则配置管理</h2>
    </div>

    <div v-if="loading" class="loading-wrap">
      <el-skeleton :rows="8" animated />
    </div>

    <template v-else-if="config">
      <!-- 工具栏 -->
      <div class="toolbar">
        <span class="version">版本：{{ config.version }}</span>
        <el-button type="danger" plain size="small" @click="handleReset">
          重置为默认配置
        </el-button>
      </div>

      <!-- 人格维度关键词 -->
      <el-card class="section-card">
        <template #header>
          <span class="card-title">大五人格关键词评分规则</span>
        </template>
        <el-collapse>
          <el-collapse-item
            v-for="(rules, dim) in config.personalityKeywords"
            :key="dim"
            :title="dimensionLabel(dim) + ' (' + rules.length + ' 条规则)'"
          >
            <el-table :data="rules" border size="small" max-height="400">
              <el-table-column prop="keyword" label="关键词" width="160" />
              <el-table-column prop="weight" label="权重" width="80" align="center">
                <template #default="{ row }">
                  <el-tag :type="row.weight > 0 ? 'success' : 'danger'" size="small">
                    {{ row.weight > 0 ? '+' : '' }}{{ row.weight }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="程度修饰词" width="180">
                <template #default="{ row }">
                  <el-tag v-for="(item, i) in (row.intensifiers || [])" :key="i" size="small" class="sub-tag">
                    {{ item }}
                  </el-tag>
                  <span v-if="!row.intensifiers?.length" class="text-muted">-</span>
                </template>
              </el-table-column>
              <el-table-column label="否定前缀" width="180">
                <template #default="{ row }">
                  <el-tag v-for="(item, i) in (row.negators || [])" :key="i" size="small" class="sub-tag">
                    {{ item }}
                  </el-tag>
                  <span v-if="!row.negators?.length" class="text-muted">-</span>
                </template>
              </el-table-column>
            </el-table>
          </el-collapse-item>
        </el-collapse>
      </el-card>

      <!-- 分数区间模板 -->
      <el-card class="section-card">
        <template #header>
          <span class="card-title">分数区间描述模板</span>
        </template>
        <el-collapse>
          <el-collapse-item
            v-for="(templates, dim) in config.scoreTemplates"
            :key="dim"
            :title="dimensionLabel(dim) + ' (' + templates.length + ' 档)'"
          >
            <el-table :data="templates" border size="small">
              <el-table-column prop="label" label="档位" width="80" align="center">
                <template #default="{ row }">
                  <el-tag :type="row.label === '较高' ? 'success' : (row.label === '较低' ? 'danger' : 'warning')" size="small">
                    {{ row.label }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="minScore" label="最低分" width="80" align="center" />
              <el-table-column prop="maxScore" label="最高分" width="80" align="center" />
              <el-table-column prop="description" label="描述" min-width="300" show-overflow-tooltip />
            </el-table>
          </el-collapse-item>
        </el-collapse>
      </el-card>

      <!-- 组合模板 -->
      <el-card v-if="config.combinationTemplates?.length" class="section-card">
        <template #header>
          <span class="card-title">组合模式综合评语（{{ config.combinationTemplates.length }} 个）</span>
        </template>
        <el-table :data="config.combinationTemplates" border size="small" max-height="400">
          <el-table-column prop="name" label="模式名称" width="140" />
          <el-table-column label="条件" width="200">
            <template #default="{ row }">
              <el-tag v-for="(val, key) in row.conditions" :key="key" size="small" class="sub-tag">
                {{ dimensionLabel(key) }}: {{ val === 'high' ? '高' : (val === 'low' ? '低' : '中') }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="comment" label="综合评语" min-width="400" show-overflow-tooltip />
        </el-table>
      </el-card>

      <!-- 行为模式模板 -->
      <el-card v-if="config.behaviorTemplates?.length" class="section-card">
        <template #header>
          <span class="card-title">行为模式模板（{{ config.behaviorTemplates.length }} 个）</span>
        </template>
        <el-table :data="config.behaviorTemplates" border size="small" max-height="400">
          <el-table-column prop="decisionStyle" label="决策风格" width="120" />
          <el-table-column prop="communicationStyle" label="沟通风格" width="120" />
          <el-table-column prop="leadershipStyle" label="领导风格" width="120" />
          <el-table-column prop="workHabits" label="工作习惯" width="140" />
          <el-table-column prop="description" label="综合描述" min-width="300" show-overflow-tooltip />
        </el-table>
      </el-card>

      <!-- 价值观念模板 -->
      <el-card v-if="config.valueTemplates?.length" class="section-card">
        <template #header>
          <span class="card-title">价值观念模板（{{ config.valueTemplates.length }} 个）</span>
        </template>
        <el-table :data="config.valueTemplates" border size="small" max-height="400">
          <el-table-column label="核心价值观" width="180">
            <template #default="{ row }">
              <el-tag v-for="(v, i) in row.coreValues" :key="i" size="small" class="sub-tag">{{ v }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="motivation" label="动机分析" width="140" />
          <el-table-column prop="description" label="综合描述" min-width="300" show-overflow-tooltip />
        </el-table>
      </el-card>
    </template>

    <el-empty v-else description="规则配置未加载" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { getRuleConfig, resetRuleConfig } from '@/api/character-portrait/rulesApi'
import type { RuleConfigVO } from '@/types/character-portrait/rules'

const loading = ref(true)
const config = ref<RuleConfigVO | null>(null)

const dimensionLabels: Record<string, string> = {
  extraversion: '外向性',
  agreeableness: '宜人性',
  conscientiousness: '尽责性',
  neuroticism: '情绪稳定性',
  openness: '开放性'
}

function dimensionLabel(key: string): string {
  return dimensionLabels[key] || key
}

async function loadConfig() {
  try {
    config.value = await getRuleConfig()
  } catch (e: any) {
    ElMessage.error(e.message || '加载规则配置失败')
  } finally {
    loading.value = false
  }
}

async function handleReset() {
  try {
    await ElMessageBox.confirm('确认重置为默认规则配置？重置后需重启服务生效。', '确认重置', {
      confirmButtonText: '确认重置',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await resetRuleConfig()
    ElMessage.success('规则配置已重置，重启后端服务后生效')
  } catch {
    // 取消操作
  }
}

onMounted(loadConfig)
</script>

<style scoped>
.page-container {
  max-width: 1100px;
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
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.version {
  color: var(--el-text-color-secondary);
  font-size: 13px;
}
.section-card {
  margin-bottom: 20px;
}
.card-title {
  font-weight: 600;
  font-size: 16px;
}
.sub-tag {
  margin-right: 4px;
  margin-bottom: 4px;
}
.text-muted {
  color: var(--el-text-color-placeholder);
  font-size: 13px;
}
.loading-wrap {
  padding: 24px;
}
</style>
