<template>
  <div class="page-shell">
    <header class="page-head">
      <div>
        <h2 class="page-title">转诊协同</h2>
        <p class="page-sub">上转 / 下转 · 远程会诊 · 全过程状态可追踪</p>
      </div>
      <el-button type="primary" @click="startReferral">发起转诊</el-button>
    </header>

    <!-- 流转状态统计 -->
    <el-row :gutter="16">
      <el-col v-for="s in statCards" :key="s.label" :span="6">
        <el-card class="box-card stat-card" shadow="never" :body-style="{ padding: '0' }">
          <div class="stat">
            <span class="stat__label">{{ s.label }}</span>
            <div class="stat__value">{{ s.value }}<span class="stat__unit">单</span></div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <div class="tabbar">
      <span class="tabbar__item" :class="{ 'is-active': activeTab === 'referral' }" @click="activeTab = 'referral'">
        转诊单（{{ referrals.length }}）
      </span>
      <span class="tabbar__item" :class="{ 'is-active': activeTab === 'consult' }" @click="activeTab = 'consult'">
        远程会诊（{{ consultations.length }}）
      </span>
    </div>

    <!-- 转诊单 -->
    <el-row v-if="activeTab === 'referral'" :gutter="16">
      <el-col :span="11">
        <el-card class="box-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>转诊单</span>
              <span class="card-extra">按申请时间倒序</span>
            </div>
          </template>

          <el-table :data="referrals" size="small" style="width: 100%" @row-click="selectReferral">
            <el-table-column prop="referralNo" label="转诊单号" width="110" />
            <el-table-column prop="residentName" label="患者" width="80" />
            <el-table-column label="目标机构 / 科室" min-width="150">
              <template #default="{ row }">{{ row.targetOrg }} · {{ row.targetDept }}</template>
            </el-table-column>
            <el-table-column label="紧急程度" width="84">
              <template #default="{ row }">
                <span class="chip" :class="row.urgency === '紧急' ? 'is-red' : ''">{{ row.urgency }}</span>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="84">
              <template #default="{ row }">
                <span class="chip" :class="statusClass(row.status)">{{ row.status }}</span>
              </template>
            </el-table-column>
          </el-table>
          <p v-if="!referrals.length" class="empty-tip">暂无转诊单</p>
        </el-card>
      </el-col>

      <el-col :span="13">
        <el-card class="box-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>转诊详情</span>
              <span class="card-extra" v-if="detail.id">{{ detail.referralNo }}</span>
            </div>
          </template>

          <template v-if="detail.id">
            <div class="detail-head">
              <b>{{ detail.residentName }}</b>
              <span class="chip" :class="statusClass(detail.status)">{{ detail.status }}</span>
              <span class="chip" :class="detail.urgency === '紧急' ? 'is-red' : ''">{{ detail.urgency }}</span>
            </div>

            <p class="block-title">转诊原因</p>
            <p class="detail-text">{{ detail.reason }}</p>

            <p class="block-title">已采取措施</p>
            <p class="detail-text">{{ detail.measures }}</p>

            <p class="block-title">转诊流程</p>
            <div class="flow">
              <div class="flow__step" :class="{ 'is-done': true }">
                <span class="flow__dot"></span>
                <div>
                  <b>待接收</b>
                  <p>{{ detail.applyTime }} · {{ detail.applyDoctor }}</p>
                </div>
              </div>
              <div v-for="step in detail.timeline" :key="step.status" class="flow__step" :class="{ 'is-done': step.time }">
                <span class="flow__dot"></span>
                <div>
                  <b>{{ step.status }}</b>
                  <p>{{ step.time || '—' }} · {{ step.doctor || '—' }}</p>
                </div>
              </div>
            </div>

            <template v-if="detail.replyConclusion || detail.replyExam || detail.replyAdvice">
              <p class="block-title">上级医院回写</p>
              <div class="kv-row"><span class="k">接诊结论</span><span class="v">{{ detail.replyConclusion || '—' }}</span></div>
              <div class="kv-row"><span class="k">检查结果</span><span class="v">{{ detail.replyExam || '—' }}</span></div>
              <div class="kv-row"><span class="k">治疗建议</span><span class="v">{{ detail.replyAdvice || '—' }}</span></div>
            </template>

            <p class="block-title">资料包（系统自动打包）</p>
            <div class="pkg">
              <div class="pkg__col">
                <span class="pkg__title">近期体征</span>
                <ul>
                  <li v-for="v in (detail.packageData?.vitals || [])" :key="v.date">
                    {{ v.date }}　{{ v.value }} mmHg
                  </li>
                </ul>
                <p v-if="!(detail.packageData?.vitals || []).length" class="empty-tip">暂无</p>
              </div>
              <div class="pkg__col">
                <span class="pkg__title">最近报告</span>
                <template v-if="detail.packageData?.report">
                  <p class="detail-text">
                    {{ detail.packageData.report.type }} · {{ detail.packageData.report.org }}
                  </p>
                  <p class="detail-text muted">{{ detail.packageData.report.date }}（{{ detail.packageData.report.status }}）</p>
                </template>
                <p v-else class="empty-tip">暂无</p>
              </div>
              <div class="pkg__col">
                <span class="pkg__title">用药清单</span>
                <ul>
                  <li v-for="m in (detail.packageData?.medications || [])" :key="m">{{ m }}</li>
                </ul>
                <p v-if="!(detail.packageData?.medications || []).length" class="empty-tip">暂无</p>
              </div>
              <div class="pkg__col">
                <span class="pkg__title">干预记录</span>
                <ul>
                  <li v-for="f in (detail.packageData?.followups || [])" :key="f.time">
                    {{ f.time }} {{ f.way }}：{{ f.conclusion }}
                  </li>
                </ul>
                <p v-if="!(detail.packageData?.followups || []).length" class="empty-tip">暂无</p>
              </div>
            </div>
          </template>
          <el-empty v-else description="请选择一张转诊单" :image-size="90" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 远程会诊 -->
    <el-row v-else :gutter="16">
      <el-col :span="11">
        <el-card class="box-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>会诊申请</span>
              <span class="card-extra">按申请时间倒序</span>
            </div>
          </template>

          <el-table :data="consultations" size="small" style="width: 100%" @row-click="selectConsult">
            <el-table-column prop="consultNo" label="会诊单号" width="110" />
            <el-table-column prop="residentName" label="患者" width="80" />
            <el-table-column prop="specialistDept" label="专科" width="90" />
            <el-table-column label="状态" width="84">
              <template #default="{ row }">
                <span class="chip" :class="consultStatusClass(row.status)">{{ row.status }}</span>
              </template>
            </el-table-column>
          </el-table>
          <p v-if="!consultations.length" class="empty-tip">暂无会诊申请</p>
        </el-card>
      </el-col>

      <el-col :span="13">
        <el-card class="box-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>会诊详情</span>
              <span class="card-extra" v-if="consult.id">{{ consult.consultNo }}</span>
            </div>
          </template>

          <template v-if="consult.id">
            <div class="detail-head">
              <b>{{ consult.residentName }}</b>
              <span class="chip" :class="consultStatusClass(consult.status)">{{ consult.status }}</span>
            </div>
            <div class="kv-row"><span class="k">会诊问题</span><span class="v">{{ consult.question }}</span></div>
            <div class="kv-row"><span class="k">申请医生</span><span class="v">{{ consult.applyDoctor }} · {{ consult.applyTime }}</span></div>
            <div class="kv-row"><span class="k">专科医生</span><span class="v">{{ consult.specialist }}（{{ consult.specialistDept }}）</span></div>
            <div class="kv-row"><span class="k">回复时限</span><span class="v">{{ consult.deadlineTime }}</span></div>

            <p class="block-title">会诊意见</p>
            <p class="detail-text">{{ consult.opinion || '专科医生尚未回复' }}</p>
            <p v-if="consult.repliedTime" class="detail-text muted">回复时间：{{ consult.repliedTime }}</p>
          </template>
          <el-empty v-else description="请选择一条会诊申请" :image-size="90" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const BASE_URL = 'http://localhost:8080'

const activeTab = ref('referral')
const stats = ref({})
const referrals = ref([])
const consultations = ref([])
const detail = ref({})
const consult = ref({})

const statCards = computed(() => [
  { label: '待接收', value: stats.value.waiting || 0 },
  { label: '已接收', value: stats.value.received || 0 },
  { label: '已回写', value: stats.value.replied || 0 },
  { label: '已回归', value: stats.value.returned || 0 },
])

const statusClass = (status) =>
  ({ 待接收: 'is-yellow', 已接收: 'is-blue', 已回写: 'is-green', 已回归: 'is-green' }[status] || '')

const consultStatusClass = (status) =>
  ({ 待回复: 'is-yellow', 已回复: 'is-green', 已归档: 'is-blue' }[status] || '')

const selectReferral = async (row) => {
  try {
    const resp = await axios.get(`${BASE_URL}/referral/${row.id}`)
    detail.value = resp.data || {}
  } catch (err) {
    console.warn('[转诊协同] 详情取数失败：', err.message)
  }
}

const selectConsult = async (row) => {
  try {
    const resp = await axios.get(`${BASE_URL}/referral/consultation/${row.id}`)
    consult.value = resp.data || {}
  } catch (err) {
    console.warn('[转诊协同] 会诊详情取数失败：', err.message)
  }
}

const startReferral = () => {
  ElMessage.success('转诊申请已提交')
}

const loadAll = async () => {
  try {
    const statsResp = await axios.get(`${BASE_URL}/referral/stats`)
    stats.value = statsResp.data

    const referralResp = await axios.get(`${BASE_URL}/referral/list`)
    referrals.value = referralResp.data
    if (referrals.value.length) {
      await selectReferral(referrals.value[0])
    }

    const consultResp = await axios.get(`${BASE_URL}/referral/consultation/list`)
    consultations.value = consultResp.data
    if (consultations.value.length) {
      await selectConsult(consultations.value[0])
    }
  } catch (err) {
    console.warn('[转诊协同] 取数失败：', err.message)
  }
}

onMounted(() => {
  loadAll()
})
</script>

<style scoped>
.stat {
  padding: 12px 16px 14px;
  border-left: 3px solid #3b5bdb;
}

.stat__label {
  font-size: 12px;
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

.tabbar {
  display: flex;
  gap: 10px;
  margin: 14px 0;
}

.tabbar__item {
  padding: 4px 14px;
  border-radius: 14px;
  font-size: 13px;
  color: #4b5563;
  background: #fff;
  border: 1px solid #e6eaef;
  cursor: pointer;
}

.tabbar__item.is-active {
  color: #fff;
  background: #3b5bdb;
  border-color: #3b5bdb;
}

.detail-head {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
  font-size: 14px;
}

.block-title {
  margin: 14px 0 6px;
  font-size: 13px;
  font-weight: 600;
  color: #374151;
}

.detail-text {
  margin: 0 0 4px;
  font-size: 13px;
  color: #4b5563;
  line-height: 1.7;
}

.flow__step {
  display: flex;
  gap: 10px;
  padding: 6px 0;
  font-size: 12px;
  opacity: 0.55;
}

.flow__step.is-done {
  opacity: 1;
}

.flow__dot {
  width: 8px;
  height: 8px;
  margin-top: 4px;
  border-radius: 50%;
  background: #c7cbd1;
}

.flow__step.is-done .flow__dot {
  background: #2fa84f;
}

.flow__step p {
  margin: 2px 0 0;
  color: #9ca3af;
}

.pkg {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px 18px;
}

.pkg__title {
  display: block;
  margin-bottom: 4px;
  font-size: 12px;
  font-weight: 600;
  color: #6b7280;
}

.pkg ul {
  margin: 0;
  padding-left: 16px;
  font-size: 12px;
  color: #4b5563;
  line-height: 1.8;
}

.empty-tip {
  margin: 8px 0;
  font-size: 12px;
  color: #9ca3af;
}
</style>
