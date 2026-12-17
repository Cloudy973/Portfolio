<template>
  <div class="page-shell">
    <header class="page-head">
      <div>
        <h2 class="page-title">工作台</h2>
        <p class="page-sub">2026 年 11 月 29 日 星期日 08:20 更新</p>
      </div>
    </header>

    <!-- 四项关键指标 -->
    <el-row :gutter="16">
      <el-col v-for="k in kpis" :key="k.label" :span="6">
        <el-card class="box-card kpi-card" shadow="never" :body-style="{ padding: '0' }">
          <div class="kpi" :class="`kpi--${k.tone}`">
            <span class="kpi__label">{{ k.label }}</span>
            <div class="kpi__value">
              {{ k.value }}<span class="kpi__unit">{{ k.unit }}</span>
            </div>
            <div class="kpi__meta" :class="`is-${k.tone}`">{{ k.meta }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="mt16">
      <!-- 管理对象列表 -->
      <el-col :span="16">
        <el-card class="box-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>我的管理对象（{{ total }}）</span>
              <span class="card-extra">
                全部 / 红色 {{ overview.redCount }} / 黄色 {{ overview.yellowCount }} / 绿色 {{ overview.greenCount }}
              </span>
            </div>
          </template>

          <div class="filters">
            <el-input v-model="keyword" placeholder="搜索姓名 / 档案号 / 手机号" size="small" clearable />
            <el-select v-model="riskFilter" placeholder="分层筛选" size="small">
              <el-option label="全部分层" value="" />
              <el-option label="红色" value="红" />
              <el-option label="黄色" value="黄" />
              <el-option label="绿色" value="绿" />
            </el-select>
            <el-select v-model="diseaseFilter" placeholder="病种筛选" size="small">
              <el-option label="全部病种" value="" />
              <el-option label="高血压" value="高血压" />
              <el-option label="糖尿病" value="糖尿病" />
              <el-option label="血脂异常" value="血脂异常" />
              <el-option label="慢阻肺" value="慢阻肺" />
            </el-select>
            <el-select v-model="statusFilter" placeholder="随访状态" size="small">
              <el-option label="全部状态" value="" />
              <el-option label="在管" value="在管" />
              <el-option label="待随访" value="待随访" />
              <el-option label="预警中" value="预警中" />
              <el-option label="待复测" value="待复测" />
            </el-select>
          </div>

          <el-table :data="filteredResidents" size="small" style="width: 100%" @row-click="goArchiveRow">
            <el-table-column prop="name" label="姓名" width="90" />
            <el-table-column label="分层" width="80">
              <template #default="{ row }">
                <span class="chip" :class="riskClass(row.risk)">{{ row.risk }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="disease" label="主要诊断" min-width="150" />
            <el-table-column prop="bp" label="最近血压" width="110" />
            <el-table-column prop="lastVisit" label="最近随访" width="96" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <span class="status" :class="statusClass(row.status)">{{ row.status }}</span>
              </template>
            </el-table-column>
          </el-table>

          <div class="table-foot">
            <span class="muted">共 {{ total }} 条 · 第 1 页</span>
          </div>
        </el-card>
      </el-col>

      <!-- 待办与预警 -->
      <el-col :span="8">
        <el-card class="box-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>今日待办（{{ todos.length }}）</span>
              <el-link type="primary" :underline="false" @click="openTodos">查看全部</el-link>
            </div>
          </template>

          <div v-for="todo in topTodos" :key="todo.id" class="todo">
            <span class="todo__time">{{ todo.time }}</span>
            <span class="todo__text">{{ todo.text }}</span>
            <span class="chip" :class="todo.status === '紧急' ? 'is-red' : ''">{{ todo.status }}</span>
          </div>
          <p v-if="!todos.length" class="empty-tip">今日没有待办任务</p>
        </el-card>

        <el-card class="box-card mt16" shadow="never">
          <template #header>
            <div class="card-header">
              <span>预警待处置（{{ alerts.length }}）</span>
            </div>
          </template>

          <div v-for="alert in sortedAlerts" :key="alert.id" class="alert">
            <span class="chip" :class="alertClass(alert.level)">{{ alert.level }}</span>
            <span class="alert__text">{{ alert.title }}</span>
            <el-button size="small" text type="primary" @click="openAlert(alert)">处置</el-button>
          </div>
          <p v-if="!alerts.length" class="empty-tip">暂无待处置预警</p>
        </el-card>
      </el-col>
    </el-row>

    <!-- 全部待办弹窗 -->
    <el-dialog v-model="todosVisible" title="全部待办" width="620px">
      <el-table v-if="todos.length" :data="todos" size="small" style="width: 100%" @row-click="goTodoRow">
        <el-table-column prop="time" label="时间" width="70" />
        <el-table-column label="居民" width="90">
          <template #default="{ row }">{{ residentName(row.residentId) }}</template>
        </el-table-column>
        <el-table-column prop="text" label="待办内容" min-width="220" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <span class="chip" :class="row.status === '紧急' ? 'is-red' : ''">{{ row.status }}</span>
          </template>
        </el-table-column>
        <el-table-column label="逾期" width="70">
          <template #default="{ row }">{{ row.overdue ? '是' : '否' }}</template>
        </el-table-column>
      </el-table>
      <p v-else class="empty-tip">暂无待办任务</p>
    </el-dialog>

    <!-- 预警处置弹窗 -->
    <el-dialog v-model="alertVisible" title="预警处置" width="520px">
      <template v-if="currentAlert.id">
        <div class="kv-row"><span class="k">居民</span><span class="v">{{ residentName(currentAlert.residentId) }}</span></div>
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
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const BASE_URL = 'http://localhost:8080'
const router = useRouter()

const keyword = ref('')
const riskFilter = ref('')
const diseaseFilter = ref('')
const statusFilter = ref('')

const overview = ref({
  residentCount: 0,
  redCount: 0,
  yellowCount: 0,
  greenCount: 0,
  taskCount: 0,
  overdueCount: 0,
  alertCount: 0,
  level1Count: 0,
  quarterRate: 0,
})
const residents = ref([])
const todos = ref([])
const alerts = ref([])

const topTodos = computed(() => todos.value.slice(0, 3))

const todosVisible = ref(false)
const alertVisible = ref(false)
const currentAlert = ref({})
const handleForm = reactive({ action: '确认', remark: '' })

const residentName = (id) => {
  const hit = residents.value.find((item) => item.id === id)
  return hit ? hit.name : '居民' + id
}

const kpis = computed(() => [
  {
    label: '在管居民',
    value: overview.value.residentCount,
    unit: '人',
    meta: `红色 ${overview.value.redCount} · 黄色 ${overview.value.yellowCount}`,
    tone: 'blue',
  },
  {
    label: '待随访任务',
    value: overview.value.taskCount,
    unit: '项',
    meta: `其中逾期 ${overview.value.overdueCount} 项`,
    tone: 'orange',
  },
  {
    label: '待处置预警',
    value: overview.value.alertCount,
    unit: '条',
    meta: `一级 ${overview.value.level1Count} 条`,
    tone: 'red',
  },
  {
    label: '本季度达标率',
    value: overview.value.quarterRate,
    unit: '%',
    meta: '近 4 周表 18 口径判定',
    tone: 'green',
  },
])

const total = computed(() => overview.value.residentCount)

const levelOrder = { 一级: 0, 二级: 1, 三级: 2 }
const sortedAlerts = computed(() =>
  [...alerts.value].sort((a, b) => (levelOrder[a.level] ?? 9) - (levelOrder[b.level] ?? 9)),
)

const alertClass = (level) => ({ 一级: 'is-red', 二级: 'is-yellow', 三级: 'is-blue' }[level] || '')

const riskClass = (risk) => ({ 红: 'is-red', 黄: 'is-yellow', 绿: 'is-green' }[risk] || '')

const statusClass = (status) =>
  ({ 预警中: 'is-red', 待随访: 'is-yellow', 待复测: 'is-yellow', 在管: 'is-green' }[status] || '')

const filteredResidents = computed(() =>
  residents.value.filter((r) => {
    const hitKeyword =
      !keyword.value ||
      (r.name && r.name.indexOf(keyword.value) >= 0) ||
      (r.disease && r.disease.indexOf(keyword.value) >= 0)
    const hitRisk = !riskFilter.value || r.risk === riskFilter.value
    const hitStatus = !statusFilter.value || r.status === statusFilter.value
    const hitDisease = !diseaseFilter.value || (r.disease && r.disease.indexOf(diseaseFilter.value) >= 0)
    return hitKeyword && hitRisk && hitStatus && hitDisease
  }),
)

const goArchiveRow = (row) => {
  router.push({ path: '/home/person', query: { resid: row.id } })
}

const openTodos = () => {
  todosVisible.value = true
}

const goTodoRow = (row) => {
  todosVisible.value = false
  router.push({ path: '/home/intervention', query: { resid: row.residentId } })
}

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

const loadAll = async () => {
  try {
    const overviewResp = await axios.get(`${BASE_URL}/workbench/overview`)
    overview.value = overviewResp.data

    const residentResp = await axios.get(`${BASE_URL}/workbench/residents`)
    residents.value = residentResp.data

    const todoResp = await axios.get(`${BASE_URL}/workbench/todos`)
    todos.value = todoResp.data

    const alertResp = await axios.get(`${BASE_URL}/workbench/alerts`)
    alerts.value = alertResp.data
  } catch (err) {
    console.warn('[工作台] 取数失败：', err.message)
  }
}

onMounted(() => {
  loadAll()
})
</script>

<style scoped>
.kpi {
  padding: 12px 16px 14px;
  border-left: 3px solid #dcdfe6;
}

.kpi--blue {
  border-left-color: #3b5bdb;
}

.kpi--orange {
  border-left-color: #f0a020;
}

.kpi--red {
  border-left-color: #e5484d;
}

.kpi--green {
  border-left-color: #2fa84f;
}

.kpi__label {
  font-size: 12px;
  color: #6b7280;
}

.kpi__value {
  margin-top: 6px;
  font-size: 26px;
  font-weight: 700;
  line-height: 1.2;
}

.kpi__unit {
  margin-left: 4px;
  font-size: 12px;
  font-weight: 400;
  color: #9ca3af;
}

.kpi__meta {
  margin-top: 6px;
  font-size: 12px;
  color: #9ca3af;
}

.kpi__meta.is-orange {
  color: #d48806;
}

.kpi__meta.is-red {
  color: #e5484d;
}

.kpi__meta.is-green {
  color: #2fa84f;
}

.filters {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.filters .el-input {
  max-width: 220px;
}

.filters .el-select {
  width: 130px;
}

.status {
  font-size: 12px;
}

.status.is-red {
  color: #e5484d;
}

.status.is-yellow {
  color: #d48806;
}

.status.is-green {
  color: #2fa84f;
}

.table-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 10px;
  font-size: 12px;
}

.todo {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 7px 0;
  font-size: 12px;
  border-bottom: 1px dashed #f2f4f7;
}

.todo:last-child {
  border-bottom: none;
}

.todo__time {
  width: 40px;
  color: #9ca3af;
}

.todo__text {
  flex: 1;
  color: #374151;
}

.alert {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 7px 0;
  font-size: 12px;
  border-bottom: 1px dashed #f2f4f7;
}

.alert:last-child {
  border-bottom: none;
}

.alert__text {
  flex: 1;
  color: #374151;
}

.empty-tip {
  margin: 10px 0;
  font-size: 12px;
  color: #9ca3af;
}
</style>
