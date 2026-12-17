<template>
  <div :id="chartId" ref="chartRef" class="bp-chart" :style="{ height: `${height}px` }"></div>
</template>

<script setup>
// 按需引入，只用到的图表/组件，打包体积小也更可控
import * as echarts from 'echarts/core'
import { BarChart, LineChart } from 'echarts/charts'
import {
  DataZoomComponent,
  GridComponent,
  LegendComponent,
  MarkLineComponent,
  ToolboxComponent,
  TooltipComponent,
} from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import axios from 'axios'
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'

echarts.use([
  LineChart,
  BarChart,
  GridComponent,
  TooltipComponent,
  LegendComponent,
  ToolboxComponent,
  MarkLineComponent,
  DataZoomComponent,
  CanvasRenderer,
])

const BASE_URL = 'http://localhost:8080'

const TARGET_HIGH = 140
const TARGET_LOW = 90
const COLOR_HIGH = '#3b5bdb'
const COLOR_LOW = '#8b7cf6'

const props = defineProps({
  residentId: { type: String, default: '1' },
  days: { type: Number, default: 14 },
  height: { type: Number, default: 300 },
  showToolbox: { type: Boolean, default: true },
  chartId: { type: String, default: 'bpChart' },
})

const chartRef = ref(null)
let myChart = null
let observer = null

const formatAxisLabel = (value) =>
  typeof value === 'string' && value.length >= 10 ? value.slice(5) : value

// 给最大值/最小值那个点挂一个彩色徽标（用 label 实现，比 markPoint 稳）
const withBadge = (arr, target, color, position) => {
  if (!arr.length || target === undefined) return arr
  const index = arr.indexOf(target)
  return arr.map((value, i) =>
    i === index
      ? {
          value,
          label: {
            show: true,
            position,
            distance: 6,
            color: '#fff',
            backgroundColor: color,
            padding: [3, 8],
            borderRadius: 4,
            fontSize: 12,
            fontWeight: 600,
            formatter: String(value),
          },
        }
      : value,
  )
}

/**
 * 生成 option：结构跟老师写的 option 一样，只是数据作为参数传进来
 * （后端返回的 date / high / low 分别对应 xAxis.data、series[0].data、series[1].data）
 */
const createOption = (date = [], high = [], low = []) => {
  const highMax = high.length ? Math.max(...high) : undefined
  const lowMin = low.length ? Math.min(...low) : undefined

  return {
    color: [COLOR_HIGH, COLOR_LOW],
    grid: { left: 8, right: 34, top: 52, bottom: 6, containLabel: true },
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.98)',
      borderColor: '#e5e7eb',
      borderWidth: 1,
      padding: [8, 12],
      textStyle: { color: '#1f2937', fontSize: 12 },
      axisPointer: { type: 'line', lineStyle: { color: '#c7cbd1', type: 'dashed' } },
      formatter: (params) => {
        const list = Array.isArray(params) ? params : [params]
        if (!list.length) return ''
        const rows = list
          .map(
            (item) =>
              `<div style="display:flex;align-items:center;gap:6px;line-height:20px">
                 ${item.marker}<span>${item.seriesName}</span>
                 <b style="margin-left:auto;padding-left:18px">${item.value}</b>
               </div>`,
          )
          .join('')
        return `<div style="margin-bottom:4px;color:#6b7280">${list[0].axisValue}</div>${rows}`
      },
    },
    legend: {
      top: 2,
      left: 0,
      icon: 'circle',
      itemWidth: 8,
      itemHeight: 8,
      itemGap: 18,
      textStyle: { color: '#4b5563', fontSize: 12 },
    },
    toolbox: {
      show: props.showToolbox,
      right: 0,
      top: 0,
      itemSize: 14,
      itemGap: 10,
      iconStyle: { borderColor: '#9aa3af' },
      emphasis: { iconStyle: { borderColor: '#3b5bdb' } },
      feature: {
        dataZoom: { yAxisIndex: 'none', title: { zoom: '区域缩放', back: '还原缩放' } },
        magicType: { type: ['line', 'bar'], title: { line: '折线图', bar: '柱状图' } },
        restore: { title: '还原' },
        saveAsImage: { title: '保存为图片', pixelRatio: 2 },
      },
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: date,
      axisLine: { lineStyle: { color: '#e5e7eb' } },
      axisTick: { show: false },
      axisLabel: { color: '#9ca3af', fontSize: 11, margin: 12, formatter: formatAxisLabel },
    },
    yAxis: {
      type: 'value',
      min: 60,
      max: 180,
      interval: 30,
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#9ca3af', fontSize: 11 },
      splitLine: { lineStyle: { color: '#f0f2f5' } },
    },
    series: [
      {
        name: '收缩压',
        type: 'line',
        data: withBadge(high, highMax, '#e5484d', 'top'),
        smooth: false,
        symbol: 'circle',
        symbolSize: 5,
        lineStyle: { width: 2, color: COLOR_HIGH },
        itemStyle: { color: COLOR_HIGH, borderColor: '#fff', borderWidth: 1 },
        emphasis: { focus: 'series' },
        markLine: {
          silent: true,
          symbol: 'none',
          lineStyle: { color: '#a5b4fc', type: 'dashed', width: 1 },
          label: { show: false },
          data: [{ yAxis: TARGET_HIGH, name: '目标线' }],
        },
      },
      {
        name: '舒张压',
        type: 'line',
        data: withBadge(low, lowMin, '#7cb342', 'bottom'),
        smooth: false,
        symbol: 'circle',
        symbolSize: 5,
        lineStyle: { width: 2, color: COLOR_LOW },
        itemStyle: { color: COLOR_LOW, borderColor: '#fff', borderWidth: 1 },
        emphasis: { focus: 'series' },
        markLine: {
          silent: true,
          symbol: 'none',
          lineStyle: { color: '#c4b5fd', type: 'dashed', width: 1 },
          label: { show: false },
          data: [{ yAxis: TARGET_LOW, name: '目标线' }],
        },
      },
    ],
  }
}

// 取数：全部来自后端 vital_record_tab，接口失败时图保持空数据（不造演示数据）
const loadData = async () => {
  const url = `${BASE_URL}/bodyMetrics/getMetrics/${props.residentId}/${props.days}`
  let payload = { date: [], high: [], low: [] }
  try {
    const { data: result } = await axios.get(url)
    payload = result
    console.info('[体征监测] 已加载后端数据：', result)
  } catch (err) {
    console.warn('[体征监测] 取数失败：', err.message)
  }
  if (!myChart) return
  // 数据就绪后再 setOption —— 老师那段代码少的就是这一步
  myChart.setOption(createOption(payload.date, payload.high, payload.low), true)
}

const resize = () => myChart && myChart.resize()

onMounted(() => {
  myChart = echarts.init(chartRef.value)
  loadData()

  window.addEventListener('resize', resize)
  if (typeof ResizeObserver !== 'undefined') {
    observer = new ResizeObserver(resize)
    observer.observe(chartRef.value)
  }
})

// 换居民 / 改天数时重新取数
watch(
  () => [props.residentId, props.days],
  () => loadData(),
)

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  if (observer) observer.disconnect()
  if (myChart) {
    myChart.dispose()
    myChart = null
  }
})
</script>

<style scoped>
.bp-chart {
  width: 100%;
}
</style>
