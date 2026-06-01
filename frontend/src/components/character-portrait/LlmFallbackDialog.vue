<template>
  <el-dialog
    v-model="visible"
    title="LLM 服务不可用"
    width="560px"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
  >
    <div class="dialog-content">
      <el-alert
        title="LLM（大语言模型）服务当前不可用"
        type="warning"
        :closable="false"
        show-icon
      >
        <template #default>
          <p style="margin: 8px 0 0 0;">
            原因：LLM 服务未配置或无法连接。
          </p>
        </template>
      </el-alert>

      <div class="options-section">
        <p class="options-title">您可以选择：</p>
        <el-radio-group v-model="choice" class="options-group">
          <el-radio value="rule" border class="option-item">
            <div class="option-content">
              <strong>使用规则分析（推荐）</strong>
              <p>基于关键词匹配和模板填充，快速生成基本可用的分析结果。结果会标注"基于规则分析"。</p>
            </div>
          </el-radio>
          <el-radio value="cancel" border class="option-item">
            <div class="option-content">
              <strong>取消</strong>
              <p>不进行分析，稍后再试。</p>
            </div>
          </el-radio>
        </el-radio-group>
      </div>
    </div>

    <template #footer>
      <span class="dialog-footer">
        <el-button @click="handleCancel">取消</el-button>
        <el-button type="primary" @click="handleConfirm" :disabled="!choice">
          确认
        </el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'

const props = defineProps<{
  modelValue: boolean
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', val: boolean): void
  (e: 'confirm', choice: 'rule' | 'cancel'): void
}>()

const visible = ref(props.modelValue)
const choice = ref<'rule' | 'cancel' | null>(null)

watch(() => props.modelValue, (val) => {
  visible.value = val
  if (val) {
    choice.value = null
  }
})

watch(visible, (val) => {
  emit('update:modelValue', val)
})

function handleConfirm() {
  if (choice.value) {
    emit('confirm', choice.value)
    visible.value = false
  }
}

function handleCancel() {
  emit('confirm', 'cancel')
  visible.value = false
}
</script>

<style scoped>
.dialog-content {
  padding: 0 4px;
}
.options-section {
  margin-top: 20px;
}
.options-title {
  font-weight: 600;
  margin-bottom: 12px;
  color: var(--el-text-color-primary);
}
.options-group {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.option-item {
  width: 100%;
  margin-right: 0 !important;
  padding: 12px 16px;
  height: auto !important;
  white-space: normal;
  word-break: break-word;
  overflow-wrap: break-word;
}
.option-content strong {
  display: block;
  margin-bottom: 4px;
}
.option-content p {
  margin: 0;
  font-size: 13px;
  color: var(--el-text-color-secondary);
  word-break: break-word;
  overflow-wrap: break-word;
  white-space: normal;
  line-height: 1.5;
}
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}
</style>
