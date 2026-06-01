<template>
  <div class="page-container">
    <div class="page-header">
      <h2>历史记录</h2>
      <div class="header-actions">
        <el-input
          v-model="keyword"
          placeholder="搜索姓名..."
          :prefix-icon="Search"
          clearable
          style="width: 240px"
          @keyup.enter="handleSearch"
        />
        <el-button type="primary" @click="$router.push('/character-portrait/create')">
          创建新画像
        </el-button>
      </div>
    </div>

    <!-- 列表 -->
    <el-table
      v-loading="loading"
      :data="list"
      stripe
      style="width: 100%"
      empty-text="暂无人物画像记录"
    >
      <el-table-column prop="name" label="姓名" min-width="120" />
      <el-table-column prop="gender" label="性别" width="80" />
      <el-table-column prop="ageRange" label="年龄段" width="110" />
      <el-table-column prop="summary" label="概述" min-width="200" show-overflow-tooltip />
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="viewDetail(row.id)">
            查看详情
          </el-button>
          <el-button text type="success" size="small" @click="viewAnalysis(row.id)">
            分析评价
          </el-button>
          <el-popconfirm title="确认删除？" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button text type="danger" size="small">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <!-- 加载更多（TODO: 等后端支持分页对象后改回 el-pagination） -->
    <div v-if="list.length" class="pagination-wrap">
      <el-button :loading="loadingMore" @click="loadMore">加载更多</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { listPersons, deletePerson } from '@/api/character-portrait/personApi'
import type { PersonProfileVO } from '@/types/character-portrait/person'

const router = useRouter()
const list = ref<PersonProfileVO[]>([])
const loading = ref(false)
const loadingMore = ref(false)
const keyword = ref('')
const page = ref(0)
const size = ref(20)
const hasMore = ref(true)

async function fetchList(reset = true) {
  if (reset) {
    loading.value = true
    page.value = 0
  } else {
    loadingMore.value = true
  }
  try {
    const data = await listPersons(keyword.value || undefined, page.value, size.value)
    if (reset) {
      list.value = data
    } else {
      list.value.push(...data)
    }
    hasMore.value = data.length >= size.value
    page.value++
  } catch (e: any) {
    ElMessage.error(e.message || '查询失败')
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

function handleSearch() {
  fetchList(true)
}

function loadMore() {
  fetchList(false)
}

function viewDetail(id: string) {
  router.push(`/character-portrait/detail/${id}`)
}

function viewAnalysis(id: string) {
  router.push(`/character-portrait/analysis/${id}`)
}

async function handleDelete(id: string) {
  try {
    await deletePerson(id)
    ElMessage.success('删除成功')
    fetchList()
  } catch (e: any) {
    ElMessage.error(e.message || '删除失败')
  }
}

onMounted(fetchList)
</script>

<style scoped>
.page-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 24px 20px;
}
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}
.page-header h2 {
  margin: 0;
}
.header-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}
.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}
</style>
