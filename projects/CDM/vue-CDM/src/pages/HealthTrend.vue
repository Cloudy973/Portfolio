<template>
  <div class="page-shell">
    <header class="page-head">
      <div>
        <h2 class="page-title">健康趋势分析 <span class="dot">·</span> {{ resident.name || '-' }}</h2>
        <p class="page-sub">{{ rangeText }} · 数据来源：体征记录 + 随访记录</p>
      </div>
      <el-button plain @click="exportReport">导出报告</el-button>
    </header>

    <div class="tabbar">
      <span
        v-for="tab in tabs"
        :key="tab.key"
        class="tabbar__item"
        :class="{ 'is-active': activeKey === tab.key }"
        @click="switchTab(tab.key)"
      >
        {{ tab.name }}
      </span>
    </div>

    <!-- 趋势图 -->
    <el-card class="box-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>{{ current.title }}</span>
          <span class="card-extra">单位：{{ current.unit || '-' }}</span>
        </div>
      </template>

      <div class="legend">
        <span v-for="s in current.series" :key="s.name" class="legend__item">
          <i class="legend__dot" :style="{ background: s.color }"></i>{{ s.name }}
        </span>
        <span class="legend__item"><i class="legend__event"></i>随访事件</span>
      </div>

      <div ref="trendRef" class="chart" style="height: 320px"></div>
    </el-card>

    <el-row :gutter="16" class="mt16">
      <el-col :span="8">
        <el-card class="box-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>月度达标率</span>
              <span class="card-extra">{{ rateList.length }} 个月</span>
            </div>
          </template>
          <div ref="rateRef" class="chart" style="height: 200px"></div>
          <p v-if="!rateList.length" class="empty-tip">暂无足够血压记录</p>
        </el-card>
      </el-col>

      <el-col :span="16">
        <el-card class="box-card" shadow="never">
          <template #header>
            <div class="card-header"><span>分析结论与建议</span></div>
          </template>

          <div class="conclusion">
            <p v-for="line in conclusions" :key="line.text" :class="line.warn ? 'warn' : ''">
              {{ line.text }}
            </p>
          </div>

          <div class="conclusion__foot">
            <span class="chip" :class="trendChip">{{ trendText }}</span>
            <span class="chip is-yellow">风险：{{ riskText }}</span>
            <el-button type="primary" plain size="small" class="conclusion__btn" @click="writeAdvice">写入随访建议</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import echarts from '@/utils/chart'

const BASE_URL = 'http://localhost:8080'
const residentId = 1

const resident = ref({})
const activeKey = ref('bp')
const chartData = ref({ date: [], series: [] })
const followups = ref([])
const rangeText = ref('')

const trendRef = ref(null)
const rateRef = ref(null)
let trendChart = null
let rateChart = null

const tabs = [
  { key: 'bp', name: '血压', title: '收缩压 / 舒张压趋势', unit: 'mmHg', min: 60, max: 180, interval: 30 },
  { key: 'glu', name: '血糖', title: '空腹血糖趋势', unit: 'mmol/L', min: 3, max: 12, interval: 3 },
  { key: 'hba1c', name: 'HbA1c', title: 'HbA1c 趋势', unit: '%', min: 5, max: 10, interval: 1 },
  { key: 'ldl', name: '血脂', title: 'LDL-C 趋势', unit: 'mmol/L', min: 1, max: 5, interval: 1 },
  { key: 'weight', name: '体重与腰围', title: '体重趋势', unit: 'kg', min: 60, max: 80, interval: 5 },
]

const current = computed(() => {
  const tab = tabs.find((t) => t.key === activeKey.value) || tabs[0]
  return {
    ...tab,
    series: chartData.value.series,
  }
})

const rateList = ref([])
const assessment = ref({})

const conclusions = computed(() => {
  const sys = chartData.value.series[0]
  if (!sys || sys.data.length < 2) {
    return [{ text: '血压记录不足，暂无法给出趋势结论。', warn: false }]
  }
  const first = sys.data[0]
  const last = sys.data[sys.data.length - 1]
  const delta = first - last
  const lines = [
    { text: `收缩压由 ${first} mmHg 变为 ${last} mmHg，${delta >= 0 ? '下降' : '上升'} ${Math.abs(delta)} mmHg。`, warn: delta < 0 },
  ]
  if (chartData.value.series[1] && chartData.value.series[1].data.length > 1) {
    const dia = chartData.value.series[1].data
    lines.push({
      text: `舒张压由 ${dia[0]} mmHg 变为 ${dia[dia.length - 1]} mmHg。`,
      warn: false,
    })
  }
  if (activeKey.value === 'bp' && assessment.value.status) {
    const detail = assessment.value.count
      ? `近 4 周均值 ${assessment.value.meanSys}/${assessment.value.meanDia} mmHg，达标次数占比 ${assessment.value.passRatio}%（${assessment.value.passCount}/${assessment.value.count}），共 ${followups.value.length} 次随访。`
      : `${assessment.value.reason || ''}，共 ${followups.value.length} 次随访。`
    lines.push({
      text: `近 4 周血压达标判定：${assessment.value.status}${assessment.value.count ? '（' + detail + '）' : '，' + detail}`,
      warn: assessment.value.status !== '达标',
    })
  }
  return lines
})

const trendText = computed(() => {
  const sys = chartData.value.series[0]
  if (!sys || sys.data.length < 2) return '判定：数据不足'
  return sys.data[0] > sys.data[sys.data.length - 1] ? '判定：改善' : '判定：需关注'
})

const trendChip = computed(() =>
  trendText.value.indexOf('改善') >= 0 ? 'is-green' : 'is-yellow',
)

const riskText = computed(() => {
  if (assessment.value.status === '达标') return '低'
  if (assessment.value.status === '未达标') return '高'
  return '中'
})

const buildBpSeries = (result) => ({
  date: result.date || [],
  series: [
    { name: '收缩压', color: '#3b5bdb', data: result.high || [] },
    { name: '舒张压', color: '#8b7cf6', data: result.low || [] },
  ],
})

const loadBp = async () => {
  const resp = await axios.get(`${BASE_URL}/bodyMetrics/getMetrics/${residentId}/100`)
  chartData.value = buildBpSeries(resp.data)
}

const loadIndicator = async (indicator, name, color) => {
  const resp = await axios.get(`${BASE_URL}/bodyMetrics/trend/${residentId}/${indicator}`)
  chartData.value = {
    date: resp.data.date || [],
    series: [{ name, color, data: resp.data.values || [] }],
  }
}

const loadTrend = async (key) => {
  try {
    if (key === 'bp') {
      await loadBp()
    } else if (key === 'glu') {
      await loadIndicator('glucose', '空腹血糖', '#3b5bdb')
    } else if (key === 'hba1c') {
      await loadIndicator('hba1c', 'HbA1c', '#3b5bdb')
    } else if (key === 'ldl') {
      await loadIndicator('ldl', 'LDL-C', '#3b5bdb')
    } else {
      await loadIndicator('weight', '体重', '#3b5bdb')
    }
    renderTrend()
    renderRate()
  } catch (err) {
    console.warn('[趋势分析] 取数失败：', err.message)
  }
}

const GAP_DAYS = { bp: 14, glu: 14, hba1c: 90, ldl: 180, weight: 30 }

const renderTrend = () => {
  if (!trendChart) return
  const tab = current.value
  const rawDates = chartData.value.date || []
  const maxGap = GAP_DAYS[activeKey.value] || 14

  // 相邻两次测量间隔超过阈值时插入空值点（断线），并标注“数据不足”
  const axis = []
  const gaps = []
  const seriesData = chartData.value.series.map(() => [])
  let prevDate = null
  for (let i = 0; i < rawDates.length; i++) {
    const dateStr = rawDates[i]
    if (prevDate) {
      const diff = (new Date(dateStr).getTime() - new Date(prevDate).getTime()) / 86400000
      if (diff > maxGap) {
        const midStr = new Date((new Date(prevDate).getTime() + new Date(dateStr).getTime()) / 2)
          .toISOString()
          .slice(0, 10)
        axis.push(midStr)
        chartData.value.series.forEach((s, si) => seriesData[si].push(null))
        gaps.push([prevDate, dateStr])
      }
    }
    axis.push(dateStr)
    chartData.value.series.forEach((s, si) => seriesData[si].push(s.data[i]))
    prevDate = dateStr
  }

  const followupDates = followups.value.map((f) => (f.fullTime || '').slice(0, 10))

  const option = {
    grid: { left: 8, right: 20, top: 34, bottom: 6, containLabel: true },
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: axis,
      axisLine: { lineStyle: { color: '#e5e7eb' } },
      axisTick: { show: false },
      axisLabel: {
        color: '#9ca3af',
        fontSize: 11,
        formatter: (value) => (String(value).length >= 10 ? String(value).slice(5) : value),
      },
    },
    yAxis: {
      type: 'value',
      min: tab.min,
      max: tab.max,
      interval: tab.interval,
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#9ca3af', fontSize: 11 },
      splitLine: { lineStyle: { color: '#f0f2f5' } },
    },
    series: chartData.value.series.map((s, index) => ({
      name: s.name,
      type: 'line',
      data: seriesData[index],
      connectNulls: false,
      symbol: 'circle',
      symbolSize: 4,
      lineStyle: { width: 2, color: s.color },
      itemStyle: { color: s.color },
      markArea:
        index === 0 && gaps.length
          ? {
              silent: true,
              itemStyle: { color: 'rgba(148, 163, 184, 0.12)' },
              label: {
                show: true,
                formatter: '数据不足',
                position: 'insideTop',
                color: '#94a3b8',
                fontSize: 10,
              },
              data: gaps.map((g) => [{ xAxis: g[0] }, { xAxis: g[1] }]),
            }
          : undefined,
      markLine:
        index === 0 && followupDates.length
          ? {
              symbol: 'none',
              silent: true,
              lineStyle: { color: '#e6e9ef', type: 'dashed' },
              label: { show: false },
              data: followupDates
                .filter((date) => axis.indexOf(date) >= 0)
                .map((date) => ({ xAxis: date })),
            }
          : undefined,
    })),
  }
  trendChart.setOption(option, true)
}

const calcRate = () => {
  if (activeKey.value !== 'bp') return []
  const dates = chartData.value.date
  const sys = (chartData.value.series[0] || {}).data || []
  const dia = (chartData.value.series[1] || {}).data || []
  const map = new Map()
  for (let i = 0; i < dates.length; i++) {
    const month = String(dates[i]).slice(0, 7)
    if (!map.has(month)) {
      map.set(month, { total: 0, pass: 0, sumSys: 0, sumDia: 0 })
    }
    const item = map.get(month)
    item.total++
    item.sumSys += sys[i]
    item.sumDia += dia[i]
    if (sys[i] < 140 && dia[i] < 90) item.pass++
  }
  const result = []
  map.forEach((value, key) => {
    const ratio = Math.round((value.pass * 100) / value.total)
    const meanSys = Math.round((value.sumSys / value.total) * 10) / 10
    const meanDia = Math.round((value.sumDia / value.total) * 10) / 10
    // 表 18：近 4 周均值低于 140/90 且达标次数占比 ≥ 70%
    const achieved = meanSys < 140 && meanDia < 90 && value.pass / value.total >= 0.7
    result.push({ month: key, rate: ratio, achieved, meanSys, meanDia })
  })
  return result
}

const renderRate = () => {
  const list = calcRate()
  rateList.value = list
  if (!rateChart) return
  rateChart.setOption(
    {
      grid: { left: 4, right: 8, top: 20, bottom: 4, containLabel: true },
      tooltip: {
        trigger: 'axis',
        formatter: (params) => {
          const item = list[params[0].dataIndex]
          if (!item) return ''
          return (
            `${item.month}<br/>达标次数占比 ${item.rate}%<br/>` +
            `均值 ${item.meanSys}/${item.meanDia} mmHg<br/>` +
            `判定：${item.achieved ? '达标' : '未达标'}`
          )
        },
      },
      xAxis: {
        type: 'category',
        data: list.map((i) => i.month),
        axisLine: { lineStyle: { color: '#e5e7eb' } },
        axisTick: { show: false },
        axisLabel: { color: '#9ca3af', fontSize: 11 },
      },
      yAxis: {
        type: 'value',
        max: 100,
        axisLabel: { formatter: '{value}%', color: '#9ca3af', fontSize: 11 },
        splitLine: { lineStyle: { color: '#f0f2f5' } },
      },
      series: [
        {
          type: 'bar',
          barWidth: 34,
          data: list.map((i) => ({
            value: i.rate,
            itemStyle: { color: i.achieved ? '#2fa84f' : '#c9d3f5', borderRadius: [4, 4, 0, 0] },
            label: {
              show: true,
              position: 'top',
              color: '#4b5563',
              fontSize: 11,
              formatter: `${i.rate}%`,
            },
          })),
        },
      ],
    },
    true,
  )
}

const switchTab = (key) => {
  activeKey.value = key
  loadTrend(key)
}

const exportReport = () => {
  ElMessage.success('报告已导出')
}

const writeAdvice = () => {
  ElMessage.success('已写入随访建议')
}

const resize = () => {
  trendChart && trendChart.resize()
  rateChart && rateChart.resize()
}

const loadBase = async () => {
  try {
    const residentResp = await axios.get(`${BASE_URL}/residents/${residentId}`)
    resident.value = residentResp.data

    const followupResp = await axios.get(`${BASE_URL}/intervention/followups/${residentId}`)
    followups.value = followupResp.data

    const assessmentResp = await axios.get(`${BASE_URL}/bodyMetrics/assessment/${residentId}`)
    assessment.value = assessmentResp.data || {}

    await loadTrend('bp')
    const dates = chartData.value.date
    if (dates.length) {
      rangeText.value = `分析周期 ${dates[0]} 至 ${dates[dates.length - 1]}`
    }
  } catch (err) {
    console.warn('[趋势分析] 基础数据取数失败：', err.message)
  }
}

onMounted(() => {
  trendChart = echarts.init(trendRef.value)
  rateChart = echarts.init(rateRef.value)
  loadBase()
  window.addEventListener('resize', resize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  trendChart && trendChart.dispose()
  rateChart && rateChart.dispose()
})
</script>

<style scoped>
.tabbar {
  display: flex;
  gap: 10px;
  margin-bottom: 14px;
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

.legend {
  display: flex;
  gap: 18px;
  margin: 2px 0 6px;
  font-size: 12px;
  color: #4b5563;
}

.legend__item {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.legend__dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  display: inline-block;
}

.legend__event {
  width: 1px;
  height: 10px;
  background: #c7cbd1;
  display: inline-block;
}

.chart {
  width: 100%;
}

.conclusion p {
  margin: 0 0 8px;
  font-size: 13px;
  color: #374151;
  line-height: 1.8;
}

.conclusion .warn {
  color: #b7791f;
}

.conclusion__foot {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 12px;
}

.conclusion__btn {
  margin-left: auto;
}

.empty-tip {
  margin: 10px 0;
  font-size: 12px;
  color: #9ca3af;
}
</style>
