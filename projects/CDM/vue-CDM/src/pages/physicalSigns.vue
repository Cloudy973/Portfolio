<template>
  <div class="page-shell">
    <header class="page-head">
      <div>
        <h2 class="page-title">体征监测 <span class="dot">·</span> {{ resident.name || '-' }}</h2>
        <p class="page-sub">
          近 {{ days }} 日 · {{ resident.diseaseSummary || '-' }} · 最近随访 {{ resident.lastFollowupDate || '—' }}
        </p>
      </div>
      <el-button plain size="small" @click="openResidentDialog">切换居民</el-button>
    </header>

    <el-row :gutter="16">
      <el-col v-for="item in stats" :key="item.label" :span="8">
        <el-card class="box-card stat-card" shadow="never" :body-style="{ padding: '0' }">
          <div class="stat" :class="`stat--${item.tone}`">
            <span class="stat__label">{{ item.label }}</span>
            <div class="stat__value">
              {{ item.value }}<span class="stat__unit">{{ item.unit }}</span>
            </div>
            <div class="stat__meta">{{ item.meta }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="ps-main">
      <el-col :span="16">
        <el-card class="box-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>血压趋势（近 {{ days }} 日）</span>
              <span class="card-header__extra">目标线 140/90</span>
            </div>
          </template>
          <blood-pressure-trend :resident-id="String(residentId)" :days="days" :height="300" />
        </el-card>

        <el-card class="box-card ps-gap" shadow="never">
          <template #header>
            <div class="card-header"><span>快捷操作</span></div>
          </template>
          <el-row :gutter="12">
            <el-col v-for="action in actions" :key="action" :span="6">
              <el-button class="action-btn" plain @click="onQuickAction(action)">{{ action }}</el-button>
            </el-col>
          </el-row>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card class="box-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>预警待处置</span>
              <span class="card-header__extra">共 {{ alerts.length }} 条</span>
            </div>
          </template>
          <ul class="alert-list">
            <li v-for="alert in alerts" :key="alert.id" class="alert-item">
              <span class="alert-item__level" :class="levelClass(alert.level)">{{ alert.level }}</span>
              <div class="alert-item__body">
                <p class="alert-item__title">{{ alert.title }}</p>
                <p class="alert-item__time">{{ alert.detail }}</p>
              </div>
              <el-button size="small" plain @click="openAlert(alert)">处理</el-button>
            </li>
          </ul>
          <p v-if="!alerts.length" class="empty-tip">该居民暂无待处置预警</p>
        </el-card>

        <el-card class="box-card ps-gap" shadow="never">
          <template #header>
            <div class="card-header"><span>测量概况</span></div>
          </template>
          <ul class="source-list">
            <li class="source-item">
              <span class="source-item__label">血压记录</span>
              <b class="source-item__count">{{ seriesCount }} 条</b>
            </li>
            <li class="source-item">
              <span class="source-item__label">达标次数</span>
              <b class="source-item__count">{{ passCount }} 条</b>
            </li>
            <li class="source-item">
              <span class="source-item__label">最近测量</span>
              <b class="source-item__count">{{ lastMeasured }}</b>
            </li>
          </ul>
          <p class="source-foot">数据来源：vital_record_tab</p>
        </el-card>
      </el-col>
    </el-row>

    <!-- 切换居民弹窗 -->
    <el-dialog v-model="residentDialogVisible" title="切换居民" width="400px">
      <el-select v-model="selectedResidentId" placeholder="选择居民" style="width: 100%">
        <el-option
          v-for="item in residents"
          :key="item.id"
          :label="item.name + '（' + item.disease + '）'"
          :value="item.id"
        />
      </el-select>
      <template #footer>
        <el-button @click="residentDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmResident">确定</el-button>
      </template>
    </el-dialog>

    <!-- 预警处置弹窗 -->
    <el-dialog v-model="alertVisible" title="预警处置" width="520px">
      <template v-if="currentAlert.id">
        <div class="kv-row"><span class="k">居民</span><span class="v">{{ resident.name || '—' }}</span></div>
        <div class="kv-row">
          <span class="k">预警级别</span>
          <span class="v"><span class="chip" :class="alertClass(currentAlert.level)">{{ currentAlert.level }}</span></span>
        </div>
        <div class="kv-row"><span class="k">预警内容</span><span class="v">{{ currentAlert.title }}</span></div>
        <div class="kv-row"><span class="k">详细说明</span><span class="v">{{ currentAlert.detail || '—' }}</span></div>
        <div class="kv-row"><span class="k">发生时间</span><span class="v">{{ currentAlert.createdAt || '—' }}</span></div>

        <el-form label-width="90px" style="margin-top: 14px">
          <el-form-item label="处置动作">
            <el-radio-group v-model="handleForm.action">
              <el-radio value="确认">确认</el-radio>
              <el-radio value="忽略">忽略</el-radio>
              <el-radio value="电话核实">电话核实</el-radio>
              <el-radio value="安排复测">安排复测</el-radio>
              <el-radio value="调整方案">调整方案</el-radio>
              <el-radio value="发起转诊">发起转诊</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="处置备注">
            <el-input
              v-model="handleForm.remark"
              type="textarea"
              :rows="3"
              :placeholder="handleForm.action === '忽略' ? '忽略时必须填写原因' : '可选'"
            />
          </el-form-item>
        </el-form>
      </template>
      <template #footer>
        <el-button @click="alertVisible = false">取消</el-button>
        <el-button type="primary" @click="submitHandle">提交处置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import BloodPressureTrend from '@/components/BloodPressureTrend.vue'

const BASE_URL = 'http://localhost:8080'
const residentId = ref(1)
const days = 14

const resident = ref({})
const series = ref({ date: [], high: [], low: [] })
const alerts = ref([])

const seriesCount = computed(() => (series.value.date || []).length)

const passCount = computed(() => {
  const high = series.value.high || []
  const low = series.value.low || []
  let count = 0
  for (let i = 0; i < high.length; i++) {
    if (high[i] < 140 && low[i] < 90) count++
  }
  return count
})

const lastMeasured = computed(() => {
  const date = series.value.date || []
  return date.length ? date[date.length - 1] : '—'
})

const latestBp = computed(() => {
  const high = series.value.high || []
  const low = series.value.low || []
  if (!high.length) return '—'
  return `${high[high.length - 1]}/${low[low.length - 1]}`
})

const avgBp = computed(() => {
  const high = series.value.high || []
  const low = series.value.low || []
  if (!high.length) return '—'
  const sliceHigh = high.slice(-7)
  const sliceLow = low.slice(-7)
  const avgHigh = Math.round(sliceHigh.reduce((a, b) => a + b, 0) / sliceHigh.length)
  const avgLow = Math.round(sliceLow.reduce((a, b) => a + b, 0) / sliceLow.length)
  return `${avgHigh}/${avgLow}`
})

const rate = computed(() => {
  if (!seriesCount.value) return 0
  return Math.round((passCount.value * 100) / seriesCount.value)
})

const stats = computed(() => [
  { label: '最近血压', value: latestBp.value, unit: 'mmHg', meta: latestBp.value === '—' ? '暂无数据' : '最新一次测量', tone: 'danger' },
  { label: '近 7 次均值', value: avgBp.value, unit: 'mmHg', meta: `共 ${seriesCount.value} 次记录`, tone: 'success' },
  { label: '达标率', value: rate.value, unit: '%', meta: `达标 ${passCount.value} 次`, tone: 'warning' },
])

const actions = ['补录测量', '安排复测', '调整目标值', '导出指标']

const residents = ref([])
const residentDialogVisible = ref(false)
const selectedResidentId = ref(1)

const openResidentDialog = async () => {
  try {
    const resp = await axios.get(`${BASE_URL}/workbench/residents`)
    residents.value = resp.data
    selectedResidentId.value = residentId.value
    residentDialogVisible.value = true
  } catch (err) {
    ElMessage.error('居民列表加载失败')
  }
}

const confirmResident = async () => {
  residentId.value = selectedResidentId.value
  residentDialogVisible.value = false
  await loadAll()
  ElMessage.success('已切换居民')
}

const onQuickAction = (action) => {
  ElMessage.success(action + ' 已提交')
}

const alertVisible = ref(false)
const currentAlert = ref({})
const handleForm = reactive({ action: '确认', remark: '' })

const alertClass = (level) => ({ 一级: 'is-red', 二级: 'is-yellow', 三级: 'is-blue' }[level] || '')

const openAlert = (alert) => {
  currentAlert.value = alert
  handleForm.action = '确认'
  handleForm.remark = ''
  alertVisible.value = true
}

const submitHandle = async () => {
  if (!currentAlert.value.id) return
  if (handleForm.action === '忽略' && !String(handleForm.remark || '').trim()) {
    ElMessage.warning('选择忽略时必须填写原因')
    return
  }
  try {
    await axios.post(`${BASE_URL}/workbench/alerts/${currentAlert.value.id}/handle`, {
      action: handleForm.action,
      remark: handleForm.remark,
      handler: '张医生',
    })
    alertVisible.value = false
    ElMessage.success('预警已处置')
    await loadAll()
  } catch (err) {
    ElMessage.error('处置失败：' + err.message)
  }
}

const levelClass = (level) => {
  if (level === '一级') return 'is-danger'
  if (level === '二级') return 'is-warning'
  return 'is-primary'
}

const loadAll = async () => {
  try {
    const residentResp = await axios.get(`${BASE_URL}/residents/${residentId.value}`)
    resident.value = residentResp.data

    const seriesResp = await axios.get(`${BASE_URL}/bodyMetrics/getMetrics/${residentId.value}/${days}`)
    series.value = seriesResp.data

    const alertResp = await axios.get(`${BASE_URL}/workbench/alerts`)
    alerts.value = alertResp.data.filter((item) => item.residentId === residentId.value)

  } catch (err) {
    console.warn('[体征监测] 取数失败：', err.message)
  }
}

onMounted(() => {
  loadAll()
})
</script>

<style scoped>
.ps-main {
  margin-top: 16px;
}

.ps-gap {
  margin-top: 16px;
}

.stat {
  padding: 14px 18px 16px;
  border-left: 3px solid #dcdfe6;
}

.stat--danger {
  border-left-color: #e5484d;
}

.stat--success {
  border-left-color: #2fa84f;
}

.stat--warning {
  border-left-color: #f0a020;
}

.stat__label {
  font-size: 13px;
  color: #6b7280;
}

.stat__value {
  margin-top: 6px;
  font-size: 26px;
  font-weight: 700;
  line-height: 1.2;
}

.stat__unit {
  margin-left: 4px;
  font-size: 12px;
  font-weight: 400;
  color: #9ca3af;
}

.stat__meta {
  margin-top: 6px;
  font-size: 12px;
  color: #9ca3af;
}

.alert-list {
  margin: 0;
  padding: 0;
  list-style: none;
}

.alert-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px dashed #f0f2f5;
}

.alert-item:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.alert-item:first-child {
  padding-top: 0;
}

.alert-item__level {
  flex: none;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  line-height: 18px;
}

.alert-item__level.is-danger {
  color: #e5484d;
  background: #fdecec;
}

.alert-item__level.is-warning {
  color: #d48806;
  background: #fdf5e6;
}

.alert-item__level.is-primary {
  color: #3b5bdb;
  background: #eef1fd;
}

.alert-item__body {
  min-width: 0;
  flex: 1;
}

.alert-item__title {
  margin: 0;
  font-size: 13px;
  color: #303133;
}

.alert-item__time {
  margin: 4px 0 0;
  font-size: 11px;
  color: #a8b0bd;
}

.source-list {
  margin: 0;
  padding: 0;
  list-style: none;
}

.source-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 7px 0;
  font-size: 13px;
}

.source-item__label {
  color: #6b7280;
}

.source-item__count {
  color: #303133;
}

.source-foot {
  margin: 12px 0 0;
  padding-top: 10px;
  border-top: 1px dashed #f0f2f5;
  font-size: 12px;
  color: #9ca3af;
}

.action-btn {
  width: 100%;
  height: 40px;
}

.empty-tip {
  margin: 10px 0;
  font-size: 12px;
  color: #9ca3af;
}
</style>
