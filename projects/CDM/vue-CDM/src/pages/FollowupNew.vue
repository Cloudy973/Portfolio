<template>
  <div class="page-shell">
    <header class="page-head">
      <div>
        <h2 class="page-title">新建随访 <span class="dot">·</span> {{ resident.name || '-' }}</h2>
        <p class="page-sub">{{ resident.diseaseSummary }} · {{ resident.riskLevel }}色分层</p>
      </div>
      <el-button plain @click="goBack">返回干预服务</el-button>
    </header>

    <el-card class="box-card" shadow="never">
      <template #header>
        <div class="card-header"><span>随访记录</span></div>
      </template>

      <el-form :model="form" label-width="100px" class="followup-form">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="随访方式">
              <el-select v-model="form.way" style="width: 100%">
                <el-option label="电话" value="电话" />
                <el-option label="面访" value="面访" />
                <el-option label="家访" value="家访" />
                <el-option label="在线" value="在线" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="随访时间">
              <el-date-picker
                v-model="form.followupTime"
                type="datetime"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="随访人">
              <el-input v-model="form.doctor" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="家庭血压">
              <el-input v-model="form.bp" placeholder="如 142/88" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="近 3 日均值">
              <el-input v-model="form.bpAvg" placeholder="如 145/90" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="评估结论">
              <el-select v-model="form.result" style="width: 100%">
                <el-option label="达标" value="达标" />
                <el-option label="未达标" value="未达标" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="症状询问">
              <el-input v-model="form.symptom" placeholder="如 头昏、胸闷、夜尿 2 次" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="用药执行">
              <el-input v-model="form.medication" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="不良反应">
              <el-input v-model="form.adverse" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="生活方式">
              <el-input v-model="form.lifestyle" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="评估结论说明">
              <el-input v-model="form.conclusion" placeholder="如 血压未达标，依从性一般" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="处置措施">
              <el-input v-model="form.action" placeholder="如 加量至 10 mg，强化限盐教育" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="下次随访">
              <el-date-picker
                v-model="form.nextTime"
                type="datetime"
                value-format="YYYY-MM-DD HH:mm:ss"
                placeholder="可选，留空不生成任务"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <div class="form-actions">
          <el-button @click="goBack">取消</el-button>
          <el-button type="primary" @click="save">保存并生成下次任务</el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const BASE_URL = 'http://localhost:8080'
const route = useRoute()
const router = useRouter()
const residentId = Number(route.query.resid || 1)

const resident = ref({})

const nowText = () => {
  const date = new Date()
  const pad = (n) => String(n).padStart(2, '0')
  return (
    `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ` +
    `${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
  )
}

const form = reactive({
  way: '电话',
  followupTime: nowText(),
  doctor: '王医生',
  bp: '',
  bpAvg: '',
  symptom: '',
  medication: '',
  adverse: '',
  lifestyle: '',
  conclusion: '',
  action: '',
  result: '未达标',
  nextTime: '',
})

const goBack = () => {
  router.push({ path: '/home/intervention', query: { resid: residentId } })
}

const save = async () => {
  try {
    await axios.post(`${BASE_URL}/intervention/followup`, {
      residentId,
      way: form.way,
      followupTime: form.followupTime,
      doctor: form.doctor,
      bp: form.bp,
      bpAvg: form.bpAvg,
      symptom: form.symptom,
      medication: form.medication,
      adverse: form.adverse,
      lifestyle: form.lifestyle,
      conclusion: form.conclusion,
      action: form.action,
      result: form.result,
      nextTime: form.nextTime,
    })
    ElMessage.success('随访已保存')
    router.push({ path: '/home/intervention', query: { resid: residentId } })
  } catch (err) {
    ElMessage.error('保存失败：' + err.message)
  }
}

const loadResident = async () => {
  try {
    const resp = await axios.get(`${BASE_URL}/residents/${residentId}`)
    resident.value = resp.data || {}
  } catch (err) {
    console.warn('[新建随访] 居民信息取数失败：', err.message)
  }
}

onMounted(() => {
  loadResident()
})
</script>

<style scoped>
.followup-form {
  padding-top: 4px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 8px;
}
</style>
