<template>
  <el-header class="app-header">
    <div class="header-left">
      <router-link to="/" class="logo">
        <span class="logo-text">SCA</span>
        <span class="logo-sub">社交沟通评估</span>
      </router-link>
    </div>
    <div class="header-right">
      <router-link to="/character-portrait/create">
        <el-button type="primary" size="small">创建画像</el-button>
      </router-link>
      <router-link to="/character-portrait/history">
        <el-button size="small">历史记录</el-button>
      </router-link>
    </div>
  </el-header>
</template>

<script setup lang="ts">
</script>

<style scoped>
.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  background: var(--el-bg-color);
  border-bottom: 1px solid var(--el-border-color-lighter);
  height: 56px;
}
.logo {
  display: flex;
  align-items: baseline;
  gap: 8px;
  text-decoration: none;
}
.logo-text {
  font-size: 20px;
  font-weight: 700;
  color: var(--el-color-primary);
}
.logo-sub {
  font-size: 13px;
  color: var(--el-text-color-secondary);
}
.header-right {
  display: flex;
  gap: 8px;
}
</style>
