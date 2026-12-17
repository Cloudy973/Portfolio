<template>
  <div class="page-shell">
    <header class="page-head">
      <div>
        <h2 class="page-title">健康报告 <span class="dot">·</span> 结构化校对</h2>
        <p class="page-sub">
          {{ report.reportType || '体检报告' }} · {{ report.org || '-' }} ·
          {{ report.reportDate || '-' }} · {{ report.pageCount || 0 }} 页
        </p>
      </div>
    </header>

    <el-row :gutter="16">
      <!-- 左：报告原件（扫描件示意，身份信息取自接口） -->
      <el-col :span="12">
        <el-card class="box-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>报告原件</span>
              <span class="card-extra">扫描件 · 第 1 / {{ report.pageCount || 1 }} 页</span>
            </div>
          </template>

          <div class="source-doc">
            <template v-if="originalLines.length">
              <p v-for="(line, idx) in originalLines" :key="idx" class="source-doc__line">{{ line }}</p>
            </template>
            <p v-else class="source-doc__line muted">暂无报告原文</p>
          </div>

          <div class="source-doc__actions">
            <el-button size="small" plain>识别区域 1 / {{ report.pageCount || 1 }}</el-button>
            <span class="muted">共 {{ items.length }} 项结构化指标</span>
          </div>
        </el-card>
      </el-col>

      <!-- 右：结构化结果 -->
      <el-col :span="12">
        <el-card class="box-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>结构化提取结果</span>
              <span class="card-extra">平均置信度 {{ report.avgConfidence || '-' }}</span>
            </div>
          </template>

          <div class="meta-list">
            <div class="meta-row"><span class="muted">报告类型</span><span>{{ report.reportType || '-' }}</span></div>
            <div class="meta-row"><span class="muted">出具机构</span><span>{{ report.org || '-' }}</span></div>
            <div class="meta-row"><span class="muted">报告日期</span><span>{{ report.reportDate || '-' }}</span></div>
          </div>

          <el-table :data="items" size="small" style="width: 100%">
            <el-table-column prop="name" label="项目" min-width="110" />
            <el-table-column label="结果" width="90">
              <template #default="{ row }">
                <el-input v-model="row.value" size="small" />
              </template>
            </el-table-column>
            <el-table-column prop="unit" label="单位" width="80" />
            <el-table-column prop="conf" label="置信度" width="76" align="center">
              <template #default="{ row }">
                <span class="conf" :class="row.conf === '低' ? 'is-low' : ''">{{ row.conf }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="86" align="center">
              <template #default="{ row }">
                <span class="chip" :class="row.tone">{{ row.status }}</span>
              </template>
            </el-table-column>
          </el-table>

          <p class="hint">
            提示：{{ lowCount }} 项低置信度字段需人工确认，确认后方可归档。
          </p>

          <div class="review-actions">
            <el-button type="primary" @click="confirmArchive">确认并归档</el-button>
            <el-button plain @click="archiveOnly">仅归档</el-button>
            <el-button plain @click="sendBack">退回重拍</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="box-card mt16" shadow="never" :body-style="{ padding: '14px 18px' }">
      <div class="batch-bar">
        <span>本次待校对 <b>{{ pendingCount }}</b> 份</span>
        <span>当前报告结构化项 <b>{{ items.length }}</b> 项</span>
        <span>状态 <b>{{ report.status || '-' }}</b></span>
        <span>第 <b>{{ reportsList.length ? index + 1 : 0 }}</b> / {{ reportsList.length }} 份</span>
        <div class="batch-bar__btns">
          <el-button type="primary" plain :disabled="index <= 0" @click="prevReport">上一份</el-button>
          <el-button type="primary" plain :disabled="index >= reportsList.length - 1" @click="nextReport">
            进入下一份
          </el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const BASE_URL = 'http://localhost:8080'

const report = ref({})
const items = ref([])
const pendingCount = ref(0)
const reportsList = ref([])
const index = ref(0)

const lowCount = computed(() => items.value.filter((i) => i.conf === '低').length)

const originalLines = computed(() => {
  if (!report.value.originalText) return []
  return String(report.value.originalText)
    .split('\n')
    .filter((line) => line.trim().length > 0)
})

const toneOf = (status) => {
  if (status === '偏高' || status === '超高') return 'is-red'
  if (status === '偏低' || status === '待校对') return 'is-yellow'
  return 'is-green'
}

const loadItems = async () => {
  if (!reportsList.value.length) {
    report.value = {}
    items.value = []
    return
  }
  report.value = reportsList.value[index.value]
  const itemResp = await axios.get(`${BASE_URL}/reports/${report.value.id}/items`)
  items.value = itemResp.data.map((item) => ({
    id: item.id,
    name: item.itemName,
    value: item.itemValue,
    unit: item.unit,
    conf: item.confidence,
    status: item.status,
    tone: toneOf(item.status),
  }))
}

const loadAll = async () => {
  try {
    const pendingResp = await axios.get(`${BASE_URL}/reports/pending`)
    reportsList.value = pendingResp.data || []
    pendingCount.value = reportsList.value.length
    index.value = 0
    await loadItems()
  } catch (err) {
    console.warn('[健康报告] 取数失败：', err.message)
  }
}

const prevReport = async () => {
  if (index.value <= 0) return
  index.value -= 1
  await loadItems()
}

const nextReport = async () => {
  if (index.value >= reportsList.value.length - 1) return
  index.value += 1
  await loadItems()
}

const archiveAndNext = async (status, message, needSaveItems) => {
  try {
    if (needSaveItems) {
      const payload = items.value.map((item) => ({
        id: item.id,
        value: item.value,
        status: item.status,
      }))
      await axios.post(`${BASE_URL}/reports/${report.value.id}/items/update`, { items: payload })
    }
    await axios.post(`${BASE_URL}/reports/${report.value.id}/status`, { status })
    ElMessage.success(message)

    const currentId = report.value.id
    reportsList.value = reportsList.value.filter((item) => item.id !== currentId)
    pendingCount.value = reportsList.value.length
    if (index.value >= reportsList.value.length) {
      index.value = Math.max(0, reportsList.value.length - 1)
    }
    await loadItems()
  } catch (err) {
    ElMessage.error('操作失败：' + err.message)
  }
}

const confirmArchive = () => archiveAndNext('已归档', '已确认并归档', true)
const archiveOnly = () => archiveAndNext('已归档', '已归档', false)
const sendBack = () => archiveAndNext('已退回', '已退回重拍', false)

onMounted(() => {
  loadAll()
})
</script>

<style scoped>
.source-doc {
  padding: 16px 18px;
  border: 1px dashed #e3e8ef;
  border-radius: 8px;
  background: #fcfcfe;
  font-size: 13px;
  line-height: 1.9;
  color: #374151;
}

.source-doc__title {
  margin: 0 0 6px;
  font-size: 15px;
  text-align: center;
}

.source-doc__meta {
  margin: 0 0 10px;
  text-align: center;
  font-size: 12px;
  color: #8a94a6;
}

.source-doc__line {
  margin: 0;
}

.source-doc__sign {
  margin-top: 10px;
  text-align: right;
  color: #6b7280;
}

.source-doc__actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 14px;
  font-size: 12px;
}

.meta-list {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 8px 12px;
  margin-bottom: 12px;
  font-size: 12px;
}

.meta-row {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.conf {
  font-size: 12px;
  color: #2fa84f;
}

.conf.is-low {
  color: #e5484d;
  font-weight: 600;
}

.hint {
  margin: 12px 0;
  padding: 8px 10px;
  border-radius: 6px;
  background: #fff8e6;
  color: #b7791f;
  font-size: 12px;
}

.review-actions {
  display: flex;
  gap: 8px;
  justify-content: flex-end;
}

.batch-bar {
  display: flex;
  align-items: center;
  gap: 26px;
  font-size: 12px;
  color: #6b7280;
}

.batch-bar b {
  color: #1f2937;
  font-size: 14px;
  margin: 0 2px;
}

.batch-bar__btns {
  margin-left: auto;
  display: flex;
  gap: 8px;
}
</style>
