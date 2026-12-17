<template>
  <div class="page-shell">
    <!-- 身份条 -->
    <header class="id-bar">
      <div class="id-bar__left">
        <div class="avatar">{{ resident.name ? resident.name.slice(0, 1) : '-' }}</div>
        <div>
          <h2 class="page-title">
            {{ resident.name || '-' }}
            <span class="id-bar__basic">
              {{ resident.gender }} · {{ age }} 岁 · {{ resident.birthDate }}
            </span>
          </h2>
          <p class="page-sub">
            档案号 {{ resident.residentNo }} · 最近更新 {{ resident.updatedAt }}
          </p>
          <div class="id-bar__tags">
            <span class="chip is-red">{{ resident.diseaseSummary }}</span>
            <span class="chip" :class="riskChipClass">{{ riskText }}</span>
            <span class="chip" :class="resident.signed === 1 ? 'is-green' : ''">
              {{ resident.signed === 1 ? '已签约' : '未签约' }}
            </span>
            <span class="chip is-blue">{{ resident.status }}</span>
          </div>
        </div>
      </div>
      <div class="id-bar__actions">
        <el-button plain @click="openEdit">编辑档案</el-button>
        <el-button type="primary" @click="startFollowup">发起随访</el-button>
      </div>
    </header>

    <!-- 页签 -->
    <div class="tabbar">
      <span
        v-for="tab in tabs"
        :key="tab.key"
        class="tabbar__item"
        :class="{ 'is-active': activeTab === tab.key }"
        @click="activeTab = tab.key"
      >
        {{ tab.name }}
      </span>
    </div>

    <el-row :gutter="16">
      <!-- 左：健康画像（来自最新体征） -->
      <el-col :span="8">
        <el-card class="box-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>健康画像</span>
              <span class="card-extra">按最新体征</span>
            </div>
          </template>

          <div v-for="item in profileVitals" :key="item.label" class="kv-row">
            <span class="k">{{ item.label }}</span>
            <span class="v">
              {{ item.value }} {{ item.unit }}
              <span class="muted">{{ item.measuredAt }}</span>
            </span>
          </div>

          <p v-if="!profileVitals.length" class="empty-tip">暂无体征记录</p>

          <div class="next-visit">
            <div>
              <p class="muted">下次随访</p>
              <p class="next-visit__date">{{ resident.nextTask || '暂无安排' }}</p>
            </div>
            <span class="chip" :class="resident.alertCount > 0 ? 'is-red' : 'is-green'">
              待处置预警 {{ resident.alertCount }}
            </span>
          </div>
        </el-card>
      </el-col>

      <!-- 右：页签内容 -->
      <el-col :span="16">
        <template v-if="activeTab === 'basic'">
          <el-card class="box-card" shadow="never">
            <template #header>
              <div class="card-header"><span>基本信息</span></div>
            </template>
            <div class="info-grid">
              <div v-for="f in basicInfo" :key="f.label" class="info-cell" :class="{ 'is-wide': f.wide }">
                <span class="muted">{{ f.label }}</span>
                <b>{{ f.value || '—' }}</b>
              </div>
            </div>
          </el-card>

          <el-card class="box-card mt16" shadow="never">
            <template #header>
              <div class="card-header">
                <span>服务记录</span>
              </div>
            </template>
            <div v-for="rec in serviceRecords" :key="rec.fullTime" class="tl-item">
              <span class="tl-time">{{ rec.time }}</span>
              <span>{{ rec.way }}随访：{{ rec.conclusion }}</span>
            </div>
            <p v-if="!serviceRecords.length" class="empty-tip">暂无服务记录</p>
          </el-card>
        </template>

        <el-card v-else-if="activeTab === 'disease'" class="box-card" shadow="never">
          <template #header>
            <div class="card-header"><span>疾病史</span></div>
          </template>
          <el-table :data="diseases" size="small" style="width: 100%">
            <el-table-column prop="name" label="疾病名称" min-width="150" />
            <el-table-column prop="date" label="确诊日期" width="120" />
            <el-table-column prop="hospital" label="确诊机构" min-width="180" />
            <el-table-column prop="status" label="状态" width="90" />
          </el-table>
        </el-card>

        <el-card v-else-if="activeTab === 'medicine'" class="box-card" shadow="never">
          <template #header>
            <div class="card-header"><span>用药计划</span></div>
          </template>
          <ul class="plain-list">
            <li v-for="m in medications" :key="m.content">{{ m.content }}</li>
          </ul>
          <p v-if="!medications.length" class="empty-tip">暂无用药记录</p>
        </el-card>

        <el-card v-else-if="activeTab === 'lifestyle'" class="box-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>生活方式</span>
              <span class="card-extra">{{ lifestyle.assessedAt ? '评估于 ' + lifestyle.assessedAt : '' }}</span>
            </div>
          </template>
          <template v-if="lifestyle.smoking || lifestyle.diet || lifestyle.exercise">
            <div class="kv-row"><span class="k">吸烟状态</span><span class="v">{{ lifestyle.smoking || '—' }}</span></div>
            <div class="kv-row"><span class="k">饮酒频率与量</span><span class="v">{{ lifestyle.drinking || '—' }}</span></div>
            <div class="kv-row"><span class="k">膳食结构</span><span class="v">{{ lifestyle.diet || '—' }}</span></div>
            <div class="kv-row"><span class="k">运动类型与频次</span><span class="v">{{ lifestyle.exercise || '—' }}</span></div>
            <div class="kv-row"><span class="k">睡眠时长</span><span class="v">{{ lifestyle.sleep || '—' }}</span></div>
            <div class="kv-row"><span class="k">心理自评</span><span class="v">{{ lifestyle.mental || '—' }}</span></div>
          </template>
          <el-empty v-else description="暂无生活方式数据" :image-size="90" />
        </el-card>

        <el-card v-else-if="activeTab === 'vital'" class="box-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>体征数据 · 血压趋势</span>
              <el-link type="primary" :underline="false" @click="$router.push('/home/ps')">进入体征监测</el-link>
            </div>
          </template>
          <blood-pressure-trend :resident-id="String(residentId)" :days="14" :height="240" />
        </el-card>

        <el-card v-else-if="activeTab === 'report'" class="box-card" shadow="never">
          <template #header>
            <div class="card-header"><span>健康报告</span></div>
          </template>
          <el-table :data="reports" size="small" style="width: 100%">
            <el-table-column prop="date" label="报告日期" width="120" />
            <el-table-column prop="type" label="报告类型" min-width="140" />
            <el-table-column prop="org" label="出具机构" min-width="180" />
            <el-table-column prop="status" label="归档状态" width="110" />
          </el-table>
        </el-card>

        <el-card v-else-if="activeTab === 'followup'" class="box-card" shadow="never">
          <template #header>
            <div class="card-header"><span>随访记录</span></div>
          </template>
          <div v-for="f in followups" :key="f.id" class="tl-item">
            <span class="tl-time">{{ f.time }}</span>
            <span>{{ f.way }}随访（第 {{ f.seq }} 次）：{{ f.conclusion }}，{{ f.action }}</span>
          </div>
          <p v-if="!followups.length" class="empty-tip">暂无随访记录</p>
        </el-card>

        <el-card v-else-if="activeTab === 'referral'" class="box-card" shadow="never">
          <template #header>
            <div class="card-header"><span>转诊记录</span></div>
          </template>
          <el-table v-if="referrals.length" :data="referrals" size="small" style="width: 100%">
            <el-table-column prop="referralNo" label="转诊单号" width="120" />
            <el-table-column prop="applyTime" label="申请时间" width="150" />
            <el-table-column label="目标机构 / 科室" min-width="180">
              <template #default="{ row }">{{ row.targetOrg }} · {{ row.targetDept }}</template>
            </el-table-column>
            <el-table-column label="紧急程度" width="90">
              <template #default="{ row }">
                <span class="chip" :class="row.urgency === '紧急' ? 'is-red' : ''">{{ row.urgency }}</span>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <span
                  class="chip"
                  :class="row.status === '已回归' ? 'is-green' : row.status === '待接收' ? 'is-yellow' : 'is-blue'"
                >
                  {{ row.status }}
                </span>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-else description="暂无转诊记录" :image-size="90" />
        </el-card>

        <el-card v-else class="box-card" shadow="never">
          <template #header>
            <div class="card-header"><span>变更记录</span></div>
          </template>
          <el-table v-if="changes.length" :data="changes" size="small" style="width: 100%">
            <el-table-column prop="changedAt" label="修改时间" width="140" />
            <el-table-column prop="fieldLabel" label="字段" width="90" />
            <el-table-column prop="oldValue" label="修改前" min-width="120" />
            <el-table-column prop="newValue" label="修改后" min-width="120" />
            <el-table-column prop="operator" label="操作人" width="80" />
            <el-table-column prop="changeReason" label="修改原因" min-width="140" />
          </el-table>
          <el-empty v-else description="暂无变更记录" :image-size="90" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 编辑档案弹窗 -->
    <el-dialog v-model="editVisible" title="编辑档案" width="520px">
      <el-form :model="editForm" label-width="90px">
        <el-form-item label="姓名"><el-input v-model="editForm.name" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="editForm.phone" /></el-form-item>
        <el-form-item label="现住址"><el-input v-model="editForm.address" /></el-form-item>
        <el-form-item label="职业"><el-input v-model="editForm.occupation" /></el-form-item>
        <el-form-item label="文化程度"><el-input v-model="editForm.education" /></el-form-item>
        <el-form-item label="婚姻状况"><el-input v-model="editForm.maritalStatus" /></el-form-item>
        <el-form-item label="医保类型"><el-input v-model="editForm.insuranceType" /></el-form-item>
        <el-form-item label="修改原因"><el-input v-model="editForm.changeReason" placeholder="必填" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="saveEdit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import axios from 'axios'
import BloodPressureTrend from '@/components/BloodPressureTrend.vue'

const BASE_URL = 'http://localhost:8080'
const route = useRoute()
// 支持从工作台列表带 id 进入（概览—列表—详情）
const residentId = computed(() => Number(route.query.resid || 1))

const activeTab = ref('basic')
const resident = ref({})
const profileVitals = ref([])
const diseases = ref([])
const medications = ref([])
const reports = ref([])
const followups = ref([])
const lifestyle = ref({})
const referrals = ref([])
const changes = ref([])

const tabs = [
  { key: 'basic', name: '基本信息' },
  { key: 'disease', name: '疾病史' },
  { key: 'medicine', name: '用药记录' },
  { key: 'lifestyle', name: '生活方式' },
  { key: 'vital', name: '体征数据' },
  { key: 'report', name: '健康报告' },
  { key: 'followup', name: '随访记录' },
  { key: 'referral', name: '转诊记录' },
  { key: 'changes', name: '变更记录' },
]

const age = computed(() => {
  if (!resident.value.birthDate) return '-'
  const year = Number(String(resident.value.birthDate).slice(0, 4))
  return new Date().getFullYear() - year
})

const riskText = computed(() => `${resident.value.riskLevel || '—'}色分层`)

const riskChipClass = computed(() => {
  const risk = resident.value.riskLevel
  if (risk === '红') return 'is-red'
  if (risk === '黄') return 'is-yellow'
  return 'is-green'
})

const basicInfo = computed(() => [
  { label: '姓名', value: resident.value.name },
  { label: '性别', value: resident.value.gender },
  { label: '出生日期', value: resident.value.birthDate },
  { label: '年龄', value: `${age.value} 岁` },
  { label: '身份证号', value: resident.value.idCard },
  { label: '民族', value: resident.value.nation },
  { label: '联系电话', value: resident.value.phone },
  { label: '职业', value: resident.value.occupation },
  { label: '现住址', value: resident.value.address, wide: true },
  { label: '文化程度', value: resident.value.education },
  { label: '婚姻状况', value: resident.value.maritalStatus },
  { label: '医保类型', value: resident.value.insuranceType },
])

const serviceRecords = computed(() => followups.value.slice(0, 4))

const editVisible = ref(false)
const editForm = reactive({
  name: '',
  phone: '',
  address: '',
  occupation: '',
  education: '',
  maritalStatus: '',
  insuranceType: '',
  changeReason: '',
})

const openEdit = () => {
  const current = resident.value
  editForm.name = current.name || ''
  editForm.phone = current.phone || ''
  editForm.address = current.address || ''
  editForm.occupation = current.occupation || ''
  editForm.education = current.education || ''
  editForm.maritalStatus = current.maritalStatus || ''
  editForm.insuranceType = current.insuranceType || ''
  editForm.changeReason = ''
  editVisible.value = true
}

const saveEdit = async () => {
  if (!editForm.changeReason) {
    ElMessage.warning('请填写修改原因')
    return
  }
  try {
    const resp = await axios.post(`${BASE_URL}/residents/${residentId.value}/update`, editForm)
    if (resp.data) {
      resident.value = resp.data
    }
    editVisible.value = false
    const changesResp = await axios.get(`${BASE_URL}/residents/${residentId.value}/changes`)
    changes.value = changesResp.data
    ElMessage.success('档案已保存')
  } catch (err) {
    ElMessage.error('保存失败：' + err.message)
  }
}

const startFollowup = () => {
  ElMessage.success('已发起随访任务')
}

const loadAll = async () => {
  try {
    const profile = await axios.get(`${BASE_URL}/residents/${residentId.value}`)
    resident.value = profile.data
    profileVitals.value = profile.data.vitals || []

    const diseaseResp = await axios.get(`${BASE_URL}/residents/${residentId.value}/diseases`)
    diseases.value = diseaseResp.data

    const medicineResp = await axios.get(`${BASE_URL}/residents/${residentId.value}/medications`)
    medications.value = medicineResp.data

    const reportResp = await axios.get(`${BASE_URL}/residents/${residentId.value}/reports`)
    reports.value = reportResp.data

    const followupResp = await axios.get(`${BASE_URL}/residents/${residentId.value}/followups`)
    followups.value = followupResp.data

    const lifestyleResp = await axios.get(`${BASE_URL}/residents/${residentId.value}/lifestyle`)
    lifestyle.value = lifestyleResp.data || {}

    const referralResp = await axios.get(`${BASE_URL}/referral/list`)
    referrals.value = referralResp.data.filter((item) => item.residentId === residentId.value)

    const changeResp = await axios.get(`${BASE_URL}/residents/${residentId.value}/changes`)
    changes.value = changeResp.data
  } catch (err) {
    console.warn('[居民档案] 取数失败：', err.message)
  }
}

onMounted(() => {
  loadAll()
})

// 从列表切到另一位居民时重新取数
watch(
  () => route.query.resid,
  () => loadAll(),
)
</script>

<style scoped>
.id-bar {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  padding: 14px 18px;
  margin-bottom: 12px;
  background: #fff;
  border: 1px solid #eef1f5;
  border-radius: 10px;
}

.id-bar__left {
  display: flex;
  gap: 14px;
}

.avatar {
  width: 48px;
  height: 48px;
  flex: none;
  border-radius: 50%;
  background: #eaf0fb;
  color: #3b5bdb;
  font-size: 20px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
}

.id-bar__basic {
  margin-left: 8px;
  font-size: 12px;
  font-weight: 400;
  color: #8a94a6;
}

.id-bar__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 8px;
}

.id-bar__actions {
  flex: none;
  padding-top: 4px;
}

.tabbar {
  display: flex;
  gap: 22px;
  padding: 0 4px;
  margin-bottom: 14px;
  border-bottom: 1px solid #e6eaef;
}

.tabbar__item {
  padding: 8px 2px 10px;
  font-size: 13px;
  color: #6b7280;
  cursor: pointer;
  border-bottom: 2px solid transparent;
}

.tabbar__item.is-active {
  color: #3b5bdb;
  font-weight: 600;
  border-bottom-color: #3b5bdb;
}

.empty-tip {
  margin: 10px 0;
  font-size: 12px;
  color: #9ca3af;
}

.plain-list {
  margin: 0;
  padding-left: 18px;
  font-size: 13px;
  line-height: 2;
  color: #374151;
}

.next-visit {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 14px;
  padding: 10px 12px;
  border-radius: 8px;
  background: #f7f9fc;
  font-size: 12px;
}

.next-visit p {
  margin: 0;
}

.next-visit__date {
  margin-top: 2px !important;
  font-size: 13px;
  font-weight: 600;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px 16px;
}

.info-cell {
  display: flex;
  flex-direction: column;
  gap: 4px;
  font-size: 13px;
}

.info-cell.is-wide {
  grid-column: span 2;
}

.info-cell b {
  font-weight: 500;
  color: #1f2937;
}

.info-cell > span {
  font-size: 12px;
}
</style>
