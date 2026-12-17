<template>
  <div class="dash">
    <header class="dash__head">
      <h2 class="dash__title">区域慢病管理驾驶舱</h2>
      <p class="dash__sub">城区市 · 数据截至 2026-11-28 24:00 · 统计口径：国办发〔2017〕12 号</p>
    </header>

    <!-- 五项核心指标 -->
    <div class="kpi-row">
      <div v-for="k in kpis" :key="k.label" class="kpi">
        <p class="kpi__label">{{ k.label }}</p>
        <p class="kpi__value">
          {{ k.value }}<span class="kpi__unit">{{ k.unit }}</span>
        </p>
        <p class="kpi__delta" :class="k.delta < 0 ? 'is-down' : 'is-up'">
          {{ k.delta > 0 ? '+' : '' }}{{ k.delta }}
        </p>
      </div>
    </div>

    <div class="grid-main">
      <!-- 辖区分布 -->
      <el-card class="box-card" shadow="never">
        <template #header>
          <div class="card-header">
            <span>辖区慢病管理分布</span>
            <span class="card-extra">按街道 · 颜色越深达标率越低</span>
          </div>
        </template>

        <svg class="map" viewBox="0 0 520 260">
          <polygon
            v-for="area in areas"
            :key="area.name"
            :points="area.points"
            :fill="area.fill"
            stroke="#ffffff"
            stroke-width="2"
          />
          <text
            v-for="area in areas"
            :key="area.name + '-label'"
            :x="area.labelX"
            :y="area.labelY"
            text-anchor="middle"
            font-size="12"
            fill="#4b5563"
          >
            <tspan :x="area.labelX" dy="0">{{ area.name }}</tspan>
            <tspan :x="area.labelX" dy="15" font-weight="600" fill="#1f2937">{{ area.rate }}%</tspan>
          </text>
        </svg>

        <p class="map-tip">说明：南湖街道达标率连续两个季度低于区域均值，建议重点督导执行。</p>
      </el-card>

      <!-- 分层 + 病种 -->
      <div class="grid-side">
        <el-card class="box-card" shadow="never">
          <template #header>
            <div class="card-header"><span>分层分布</span></div>
          </template>
          <div class="layer">
            <div ref="layerRef" class="layer__chart"></div>
            <ul class="layer__legend">
              <li v-for="l in layers" :key="l.name">
                <span class="dot" :style="{ background: l.color }"></span>
                <span class="layer__name">{{ l.name }}</span>
                <b>{{ l.rate }}%</b>
              </li>
            </ul>
          </div>
          <p class="layer__total">在管患者 <b>102,486</b> 人</p>
        </el-card>

        <el-card class="box-card mt16" shadow="never">
          <template #header>
            <div class="card-header"><span>病种构成</span></div>
          </template>
          <div v-for="d in diseases" :key="d.name" class="bar-row">
            <span class="bar-row__name">{{ d.name }}</span>
            <div class="bar-row__track">
              <div class="bar-row__fill" :style="{ width: d.value + '%', background: d.color }"></div>
            </div>
            <span class="bar-row__value">{{ d.value }}%</span>
          </div>
        </el-card>
      </div>
    </div>

    <div class="grid-bottom">
      <!-- 机构排名 -->
      <el-card class="box-card" shadow="never">
        <template #header>
          <div class="card-header">
            <span>机构规范管理率排名</span>
            <span class="card-extra">后 5 位需重点督导</span>
          </div>
        </template>
        <div v-for="org in orgs" :key="org.name" class="rank-row">
          <span class="rank-row__name">{{ org.name }}</span>
          <div class="rank-row__track">
            <div class="rank-row__fill" :style="{ width: org.rate + '%', background: org.color }"></div>
          </div>
          <span class="rank-row__value">{{ org.rate }}%</span>
        </div>
      </el-card>

      <!-- 运行监测 -->
      <el-card class="box-card" shadow="never">
        <template #header>
          <div class="card-header"><span>运行监测</span></div>
        </template>
        <div class="monitor">
          <div v-for="m in monitors" :key="m.label" class="monitor__item">
            <p class="monitor__label">{{ m.label }}</p>
            <p class="monitor__value" :class="m.tone">{{ m.value }}<span>{{ m.unit }}</span></p>
          </div>
        </div>
        <p class="monitor__tip">点击指标可下钻至机构与居民明细</p>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
import echarts from '@/utils/chart'

const layerRef = ref(null)
let layerChart = null

const kpis = [
  { label: '建档覆盖率', value: '96.2', unit: '%', delta: 1.2 },
  { label: '在管慢病患者', value: '102,486', unit: '人', delta: 2140 },
  { label: '规范管理率', value: '71.3', unit: '%', delta: 3.6 },
  { label: '控制达标率', value: '68.5', unit: '%', delta: 2.1 },
  { label: '失访率', value: '3.1', unit: '%', delta: -0.4 },
]

// 低保真示意：用多边形近似街道辖区
const areas = [
  {
    name: '东城街道',
    rate: '82.1',
    fill: '#e3f0e6',
    points: '30,40 150,55 160,130 60,150 20,95',
    labelX: 92,
    labelY: 92,
  },
  {
    name: '和平街道',
    rate: '74.6',
    fill: '#eaf2e3',
    points: '165,30 300,45 315,120 200,140 160,80',
    labelX: 236,
    labelY: 85,
  },
  {
    name: '南湖街道',
    rate: '58.3',
    fill: '#f6e4e2',
    points: '320,50 460,60 480,150 350,160 318,105',
    labelX: 398,
    labelY: 100,
  },
  {
    name: '西关街道',
    rate: '79.4',
    fill: '#e1efe1',
    points: '80,175 300,170 330,235 120,240',
    labelX: 205,
    labelY: 208,
  },
]

const layers = [
  { name: '绿色', rate: 62, color: '#2fa84f' },
  { name: '黄色', rate: 31, color: '#f0a020' },
  { name: '红色', rate: 7, color: '#e5484d' },
]

const diseases = [
  { name: '高血压', value: 58, color: '#3b5bdb' },
  { name: '2 型糖尿病', value: 27, color: '#6b8afd' },
  { name: '血脂异常', value: 9, color: '#b9c6f8' },
  { name: '慢阻肺', value: 6, color: '#dfe6fb' },
]

const orgs = [
  { name: '和平社区卫生服务中心', rate: 86.4, color: '#2fa84f' },
  { name: '东城社区卫生服务中心', rate: 82.7, color: '#2fa84f' },
  { name: '西关社区卫生服务中心', rate: 74.3, color: '#6b8afd' },
  { name: '南湖社区卫生服务中心', rate: 58.3, color: '#f0a020' },
  { name: '城北社区卫生服务中心', rate: 52.1, color: '#e5484d' },
]

const monitors = [
  { label: '待处置一级预警', value: 14, unit: '项', tone: 'is-red' },
  { label: '待处置二级预警', value: 63, unit: '项', tone: 'is-yellow' },
  { label: '逾期随访任务', value: '1,246', unit: '项', tone: 'is-red' },
  { label: '设备无数据 7 日以上', value: 382, unit: '台', tone: '' },
  { label: '今日新增报告', value: '2,318', unit: '份', tone: '' },
  { label: '接口异常', value: 1, unit: '个', tone: 'is-red' },
]

const renderLayer = () => {
  if (!layerChart) return
  layerChart.setOption(
    {
      tooltip: { trigger: 'item' },
      series: [
        {
          type: 'pie',
          radius: ['52%', '78%'],
          center: ['50%', '50%'],
          label: { show: false },
          data: layers.map((l) => ({
            name: l.name,
            value: l.rate,
            itemStyle: { color: l.color },
          })),
        },
      ],
    },
    true,
  )
}

const resize = () => layerChart && layerChart.resize()

onMounted(() => {
  layerChart = echarts.init(layerRef.value)
  renderLayer()
  window.addEventListener('resize', resize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  layerChart && layerChart.dispose()
})
</script>

<style scoped>
.dash {
  min-height: 100%;
  padding: 0 20px 24px;
  background: #f5f6f8;
  color: #1f2937;
  box-sizing: border-box;
}

.dash__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 0 -20px 14px;
  padding: 16px 20px;
  background: #0f2a44;
  color: #fff;
}

.dash__title {
  margin: 0;
  font-size: 18px;
  letter-spacing: 1px;
}

.dash__sub {
  margin: 0;
  font-size: 12px;
  color: #9db4cc;
}

.kpi-row {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 12px;
}

.kpi {
  padding: 12px 16px;
  border-radius: 8px;
  background: #fff;
  border: 1px solid #eef1f5;
  border-left: 3px solid #3b5bdb;
}

.kpi__label {
  margin: 0;
  font-size: 12px;
  color: #6b7280;
}

.kpi__value {
  margin: 6px 0 0;
  font-size: 26px;
  font-weight: 700;
  color: #1f2937;
}

.kpi__unit {
  margin-left: 4px;
  font-size: 12px;
  color: #9ca3af;
}

.kpi__delta {
  margin: 4px 0 0;
  font-size: 12px;
}

.kpi__delta.is-up {
  color: #2fa84f;
}

.kpi__delta.is-down {
  color: #e5484d;
}

.grid-main {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 12px;
}

.grid-side {
  display: grid;
  grid-template-rows: 1fr 1fr;
  gap: 12px;
}

.grid-bottom {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-top: 12px;
}

.map {
  width: 100%;
  height: 250px;
}

.map-tip {
  margin: 6px 0 0;
  font-size: 12px;
  color: #8a94a6;
}

.layer {
  display: flex;
  align-items: center;
  gap: 10px;
}

.layer__chart {
  width: 150px;
  height: 120px;
}

.layer__legend {
  margin: 0;
  padding: 0;
  list-style: none;
  font-size: 12px;
  flex: 1;
}

.layer__legend li {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 3px 0;
  color: #4b5563;
}

.layer__legend b {
  margin-left: auto;
  color: #1f2937;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.layer__total {
  margin: 6px 0 0;
  font-size: 12px;
  color: #6b7280;
}

.layer__total b {
  color: #1f2937;
}

.bar-row,
.rank-row {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 5px 0;
  font-size: 12px;
}

.bar-row__name {
  width: 76px;
  color: #4b5563;
}

.rank-row__name {
  width: 132px;
  color: #4b5563;
}

.bar-row__track,
.rank-row__track {
  flex: 1;
  height: 8px;
  border-radius: 4px;
  background: #eef1f5;
  overflow: hidden;
}

.bar-row__fill,
.rank-row__fill {
  height: 100%;
  border-radius: 4px;
}

.bar-row__value,
.rank-row__value {
  width: 42px;
  text-align: right;
  color: #1f2937;
}

.monitor {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.monitor__label {
  margin: 0;
  font-size: 12px;
  color: #6b7280;
}

.monitor__value {
  margin: 4px 0 0;
  font-size: 22px;
  font-weight: 700;
  color: #1f2937;
}

.monitor__value span {
  margin-left: 4px;
  font-size: 12px;
  font-weight: 400;
  color: #9ca3af;
}

.monitor__value.is-red {
  color: #e5484d;
}

.monitor__value.is-yellow {
  color: #d48806;
}

.monitor__tip {
  margin: 10px 0 0;
  font-size: 12px;
  color: #8a94a6;
}
</style>
