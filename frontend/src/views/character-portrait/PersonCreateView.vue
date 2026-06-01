<template>
  <div class="page-container">
    <div class="page-header">
      <el-button text @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon> 返回
      </el-button>
      <h2>创建人物画像</h2>
    </div>

    <el-card class="form-card">
      <!-- 文字描述输入 -->
      <el-form :model="form" label-position="top" class="person-form">
        <el-form-item label="人物姓名">
          <el-input v-model="form.name" placeholder="请输入人物姓名" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="性别">
              <el-select v-model="form.gender" placeholder="请选择" clearable>
                <el-option label="男" value="男" />
                <el-option label="女" value="女" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="年龄段">
              <el-select v-model="form.ageRange" placeholder="请选择" clearable>
                <el-option label="18岁以下" value="18岁以下" />
                <el-option label="18-25岁" value="18-25岁" />
                <el-option label="26-35岁" value="26-35岁" />
                <el-option label="36-45岁" value="36-45岁" />
                <el-option label="46-55岁" value="46-55岁" />
                <el-option label="55岁以上" value="55岁以上" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="文字描述">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="8"
            placeholder="请输入对该人物的文字描述，可包括其性格特点、行为习惯、背景经历等..."
          />
        </el-form-item>
        <el-form-item>
          <el-upload
            :auto-upload="false"
            :limit="1"
            :on-change="handleFileChange"
            :on-remove="handleFileRemove"
            accept=".txt,.doc,.docx,.pdf"
          >
            <el-button type="primary" plain>
              <el-icon><Upload /></el-icon> 上传文档/简历
            </el-button>
            <template #tip>
              <div class="upload-tip">支持 TXT、Word、PDF 格式</div>
            </template>
          </el-upload>
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            :loading="loading"
            @click="handleSubmit"
          >
            生成人物画像
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 降级弹窗 -->
    <LlmFallbackDialog
      v-model="showFallbackDialog"
      @confirm="handleFallbackConfirm"
    />
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Upload } from '@element-plus/icons-vue'
import { createPerson } from '@/api/character-portrait/personApi'
import { uploadDocument } from '@/api/character-portrait/documentApi'
import { checkLlmStatus } from '@/api/character-portrait/llmApi'
import LlmFallbackDialog from '@/components/character-portrait/LlmFallbackDialog.vue'
import type { PersonProfileDTO } from '@/types/character-portrait/person'

const router = useRouter()
const loading = ref(false)
const selectedFile = ref<File | null>(null)
const showFallbackDialog = ref(false)

const form = reactive<PersonProfileDTO>({
  name: '',
  gender: '',
  ageRange: '',
  description: '',
  sourceDocumentId: undefined,
  useFallback: false
})

function handleFileChange(file: any) {
  selectedFile.value = file.raw as File
}

function handleFileRemove() {
  selectedFile.value = null
}

async function handleSubmit() {
  if (!form.description && !selectedFile.value) {
    ElMessage.warning('请输入文字描述或上传文档')
    return
  }

  // 先检查 LLM 状态
  try {
    const status = await checkLlmStatus()
    if (!status.llmAvailable && status.ruleEngineAvailable) {
      // LLM 不可用，弹窗确认
      showFallbackDialog.value = true
      return
    }
  } catch {
    // 检查失败，也弹窗让用户选择
    showFallbackDialog.value = true
    return
  }

  // LLM 可用，直接提交
  await doSubmit(false)
}

async function handleFallbackConfirm(choice: 'rule' | 'cancel') {
  if (choice === 'cancel') {
    return
  }
  await doSubmit(true)
}

async function doSubmit(useFallback: boolean) {
  loading.value = true
  try {
    // 如果有上传文件，先上传文档获取解析内容
    if (selectedFile.value) {
      const docInfo = await uploadDocument(selectedFile.value)
      form.sourceDocumentId = docInfo.id
      if (!form.description) {
        form.description = docInfo.parsedContent
      }
    }
    form.useFallback = useFallback
    const result = await createPerson(form)
    const msg = useFallback ? '人物画像创建成功（基于规则分析）' : '人物画像创建成功'
    ElMessage.success(msg)
    router.push(`/character-portrait/detail/${result.id}`)
  } catch (e: any) {
    ElMessage.error(e.message || '创建失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.page-container {
  max-width: 800px;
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
.form-card {
  padding: 8px 16px;
}
.upload-tip {
  color: var(--el-text-color-secondary);
  font-size: 12px;
  margin-top: 4px;
}
</style>
