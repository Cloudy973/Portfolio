<template>
  <div class="page-shell">
    <header class="page-head">
      <div>
        <h2 class="page-title">干预服务 <span class="dot">·</span> {{ resident.name || '-' }}</h2>
        <p class="page-sub">
          {{ resident.diseaseSummary }} · {{ resident.riskLevel }}色分层 · 家庭医生：{{ plan.doctor || '-' }}
        </p>
      </div>
      <div class="head-actions">
        <el-button plain @click="applyReferral">转诊申请</el-button>
        <el-button type="primary" @click="goNewFollowup">新建随访</el-button>
      </div>
    </header>

    <el-row :gutter="16">
      <!-- 左：干预计划 -->
      <el-col :span="8">
        <el-card class="box-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>干预计划 {{ plan.version || '' }}</span>
              <span class="card-extra">{{ plan.effectiveDate }} 生效</span>
            </div>
          </template>

          <p class="muted plan-sub">病种模板：{{ plan.templateName || '-' }}</p>

          <div v-for="group in plan.sections" :key="group.section" class="plan-group">
            <p class="plan-group__title">{{ group.section }}</p>
            <ul class="plan-list">
              <li v-for="line in group.items" :key="line">{{ line }}</li>
            </ul>
          </div>

          <p v-if="!plan.sections || !plan.sections.length" class="empty-tip">暂无干预计划</p>

          <div class="plan-actions">
            <el-button type="primary" @click="openPlanEdit">调整方案</el-button>
            <el-button plain @click="printGuide">打印指导单</el-button>
          </div>
        </el-card>
      </el-col>

      <!-- 中：最近一次随访记录 -->
      <el-col :span="8">
        <el-card class="box-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>随访记录（第 {{ latest.seq || '-' }} 次 · {{ latest.way || '-' }}）</span>
              <span class="card-extra">{{ latest.fullTime }}</span>
            </div>
          </template>

          <div v-for="f in latestRows" :key="f.label" class="kv-row">
            <span class="k">{{ f.label }}</span>
            <span class="v">{{ f.value || '—' }}</span>
          </div>

          <p v-if="!latestRows.length" class="empty-tip">暂无随访记录</p>

          <div class="followup-actions">
            <el-button type="primary" @click="saveNextTask">保存并生成下次任务</el-button>
            <el-button plain @click="applyReferral">转诊申请</el-button>
          </div>
        </el-card>
      </el-col>

      <!-- 右：随访历史 + 依从性 -->
      <el-col :span="8">
        <el-card class="box-card" shadow="never">
          <template #header>
            <div class="card-header"><span>随访历史</span></div>
          </template>
          <div v-for="h in followups" :key="h.id" class="history-row">
            <div class="history-row__date">{{ h.time }}</div>
            <div class="history-row__way">{{ h.way }}<br /><span class="muted">第 {{ h.seq }} 次</span></div>
            <span class="chip" :class="h.result === '达标' ? 'is-green' : 'is-red'">{{ h.result }}</span>
          </div>
          <p v-if="!followups.length" class="empty-tip">暂无随访记录</p>
        </el-card>

        <el-card class="box-card mt16" shadow="never">
          <template #header>
            <div class="card-header"><span>任务与依从性</span></div>
          </template>

          <div class="rate">
            <div class="rate__item">
              <p class="muted">随访达标次数</p>
              <p class="rate__value is-warn">{{ adherence.followupPass || 0 }}<span>/ {{ adherence.followupTotal || 0 }}</span></p>
            </div>
            <div class="rate__item">
              <p class="muted">随访达标率</p>
              <p class="rate__value">{{ adherence.followupRate || 0 }}<span>%</span></p>
            </div>
          </div>

          <p class="plan-group__title">待完成任务</p>
          <ul class="task-list">
            <li v-for="t in tasks" :key="t.id">
              <span class="task-dot" :class="{ done: t.status === '已完成' }"></span>
              <span>{{ t.content }}</span>
              <span class="muted task-progress">{{ t.status }}</span>
            </li>
          </ul>
          <p v-if="!tasks.length" class="empty-tip">暂无待办任务</p>

          <el-button plain class="push-btn" @click="pushRemind">推送提醒</el-button>
        </el-card>
      </el-col>
    </el-row>

    <!-- 调整方案弹窗 -->
    <el-dialog v-model="planEditVisible" title="调整干预方案" width="560px">
      <el-form :model="planEdit" label-width="90px">
        <el-form-item v-for="group in planSections" :key="group.section" :label="group.section">
          <el-input v-model="planEdit[group.section]" type="textarea" :rows="2" placeholder="每行一条" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="planEditVisible = false">取消</el-button>
        <el-button type="primary" @click="savePlan">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const BASE_URL = 'http://localhost:8080'
const route = useRoute()
const router = useRouter()
const residentId = computed(() => Number(route.query.resid || 1))

const resident = ref({})
const plan = ref({})
const followups = ref([])
const tasks = ref([])
const adherence = ref({})

const latest = computed(() => (followups.value.length ? followups.value[0] : {}))

const latestRows = computed(() => {
  if (!followups.value.length) return []
  const record = followups.value[0]
  return [
    { label: '随访方式', value: record.way },
    { label: '随访人', value: record.doctor },
    { label: '症状询问', value: record.symptom },
    { label: '家庭血压', value: `${record.bp}（近 3 日均值 ${record.bpAvg}）` },
    { label: '用药执行', value: record.medication },
    { label: '不良反应', value: record.adverse },
    { label: '生活方式', value: record.lifestyle },
    { label: '评估结论', value: record.conclusion },
    { label: '处置措施', value: record.action },
  ]
})

const applyReferral = () => {
  ElMessage.success('已提交转诊申请')
}

const printGuide = () => {
  ElMessage.success('指导单已发送打印')
}

const planEditVisible = ref(false)
const planEdit = reactive({})
const planSections = ref([])

const openPlanEdit = () => {
  planSections.value = plan.value.sections || []
  for (let i = 0; i < planSections.value.length; i++) {
    const group = planSections.value[i]
    planEdit[group.section] = (group.items || []).join('\n')
  }
  planEditVisible.value = true
}

const savePlan = async () => {
  const sections = planSections.value.map((group) => ({
    section: group.section,
    items: String(planEdit[group.section] || '')
      .split('\n')
      .map((line) => line.trim())
      .filter((line) => line),
  }))
  try {
    const resp = await axios.post(`${BASE_URL}/intervention/plan/${residentId.value}/update`, { sections })
    plan.value = resp.data || plan.value
    planEditVisible.value = false
    ElMessage.success('方案已保存')
  } catch (err) {
    ElMessage.error('保存失败：' + err.message)
  }
}

const goNewFollowup = () => {
  router.push({ path: '/home/intervention/followup/new', query: { resid: residentId.value } })
}

const saveNextTask = () => {
  ElMessage.success('已保存并生成下次任务')
}

const pushRemind = () => {
  ElMessage.success('已设置推送提醒')
}

const loadAll = async () => {
  try {
    const residentResp = await axios.get(`${BASE_URL}/residents/${residentId.value}`)
    resident.value = residentResp.data

    const planResp = await axios.get(`${BASE_URL}/intervention/plan/${residentId.value}`)
    plan.value = planResp.data || {}

    const followupResp = await axios.get(`${BASE_URL}/intervention/followups/${residentId.value}`)
    followups.value = followupResp.data

    const taskResp = await axios.get(`${BASE_URL}/intervention/tasks/${residentId.value}`)
    tasks.value = taskResp.data

    const adherenceResp = await axios.get(`${BASE_URL}/intervention/adherence/${residentId.value}`)
    adherence.value = adherenceResp.data
  } catch (err) {
    console.warn('[干预服务] 取数失败：', err.message)
  }
}

onMounted(() => {
  loadAll()
})
</script>

<style scoped>
.head-actions {
  display: flex;
  gap: 8px;
}

.plan-sub {
  margin: 0 0 10px;
  font-size: 12px;
}

.plan-group {
  margin-bottom: 12px;
}

.plan-group__title {
  margin: 0 0 6px;
  font-size: 12px;
  font-weight: 600;
  color: #374151;
}

.plan-list {
  margin: 0;
  padding-left: 16px;
  font-size: 12px;
  line-height: 1.9;
  color: #4b5563;
}

.plan-actions {
  display: flex;
  gap: 8px;
  padding-top: 6px;
}

.followup-actions {
  display: flex;
  gap: 8px;
  margin-top: 14px;
}

.history-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 0;
  border-bottom: 1px dashed #f2f4f7;
  font-size: 12px;
}

.history-row:last-child {
  border-bottom: none;
}

.history-row__date {
  width: 44px;
  color: #6b7280;
}

.history-row__way {
  flex: 1;
  color: #1f2937;
}

.rate {
  display: flex;
  gap: 24px;
  margin-bottom: 6px;
}

.rate__item p {
  margin: 0;
}

.rate__value {
  margin-top: 4px !important;
  font-size: 24px;
  font-weight: 700;
}

.rate__value span {
  font-size: 12px;
  font-weight: 400;
  color: #9ca3af;
  margin-left: 2px;
}

.rate__value.is-warn {
  color: #e5484d;
}

.task-list {
  margin: 0;
  padding: 0;
  list-style: none;
  font-size: 12px;
}

.task-list li {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 5px 0;
}

.task-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #e5484d;
}

.task-dot.done {
  background: #2fa84f;
}

.task-progress {
  margin-left: auto;
}

.push-btn {
  width: 100%;
  margin-top: 12px;
}

.empty-tip {
  margin: 10px 0;
  font-size: 12px;
  color: #9ca3af;
}
</style>
