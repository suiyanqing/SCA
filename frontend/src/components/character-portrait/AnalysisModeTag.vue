<template>
  <el-tag
    v-if="mode === 'rule'"
    type="warning"
    effect="plain"
    size="small"
    class="mode-tag"
  >
    基于规则分析
  </el-tag>
  <el-tag
    v-else-if="mode === 'llm'"
    type="success"
    effect="plain"
    size="small"
    class="mode-tag"
  >
    AI 分析
  </el-tag>
  <el-tag
    v-else-if="mode === 'none'"
    type="info"
    effect="plain"
    size="small"
    class="mode-tag"
  >
    未分析
  </el-tag>
</template>

<script setup lang="ts">
defineProps<{
  mode?: string
}>()
</script>

<style scoped>
.mode-tag {
  flex-shrink: 0;
}
</style>
