<script setup>
import { computed, ref, watch, onMounted, onBeforeUnmount } from 'vue'
import { foodApi, normalizeFood } from '../../api'

const selected = ref('全部')
const foods = ref([]), categories = ref(['全部'])
onMounted(async()=>{try{const [f,c]=await Promise.all([foodApi.list(),foodApi.categories()]);foods.value=f.data.map(normalizeFood);categories.value=['全部',...c.data.map(x=>x.name)]}catch(e){console.error(e)}})
const budget = ref(50)
const budgetCap = ref(50)
const spinning = ref(false)
const result = ref(null)

// 累积旋转角度：抽取时只增不减，停在原处；候选美食换一批时回到 0°
const rotation = ref(0)

const SPIN_MS = 2200
const SPIN_TURNS = 4

// 转盘尺寸自适应：小屏时按容器宽度缩小字号，保证文字不溢出
const stageEl = ref(null)
const stageWidth = ref(420)
let stageRO = null
onMounted(() => {
  if (!stageEl.value || typeof ResizeObserver === 'undefined') return
  stageRO = new ResizeObserver((entries) => {
    const w = entries[0]?.contentRect?.width
    if (w) stageWidth.value = w
  })
  stageRO.observe(stageEl.value)
})
onBeforeUnmount(() => { stageRO?.disconnect() })

function labelFont(name) {
  const s = stageWidth.value || 420
  return Math.max(8, Math.min(14, 0.036 * s, (0.23 * s) / Math.max(4, name.length)))
}

const filtered = computed(() => foods.value.filter(f => f.onSale && (selected.value === '全部' || f.category === selected.value) && f.price <= budget.value))

// 随预算逐步增加转盘格数，预算低时保持清晰，高预算时展示更多选择。
// 8 到 16 格的范围兼顾文字可读性与选择丰富度。
const MAX_SLICE_COUNT = 24
const sliceCount = computed(() => selected.value === '全部' ? MAX_SLICE_COUNT : 18)
const wheelFoods = ref([])

function pickSample(list) {
  const pool = [...list]
  for (let i = pool.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1))
    const t = pool[i]
    pool[i] = pool[j]
    pool[j] = t
  }
  return pool.slice(0, sliceCount.value)
}

function refreshCandidates() {
  if (spinning.value) return
  wheelFoods.value = pickSample(filtered.value)
  rotation.value = 0
  result.value = null
}

// 筛选条件变化时，重新抽一批候选，并把转盘转回初始方向
watch(
  () => `${selected.value}|${budget.value}|${foods.value.length}`,
  () => {
    wheelFoods.value = pickSample(filtered.value)
    rotation.value = 0
  },
  { immediate: true }
)

function updateBudgetCap(value) {
  const parsed = Number(value)
  if (!Number.isFinite(parsed)) return
  budgetCap.value = Math.min(50, Math.max(5, Math.round(parsed)))
  if (budget.value > budgetCap.value) budget.value = budgetCap.value
}

// 新配色预览：柔和马卡龙色，文字颜色按明度选择深色保证可读
const PALETTE = [
  { fill: '#FBF8CC', ink: '#675F32' },
  { fill: '#FDE4CF', ink: '#76563B' },
  { fill: '#FFCFD2', ink: '#783F48' },
  { fill: '#F1C0E8', ink: '#704568' },
  { fill: '#CFBAF0', ink: '#51406F' },
  { fill: '#A3C4F3', ink: '#344F78' },
  { fill: '#90DBF4', ink: '#28586B' },
  { fill: '#8EECF5', ink: '#285C61' },
  { fill: '#98F5E1', ink: '#285E51' },
]

// 逐格取色：避开前一格与首格，尽量让同一种颜色隔开 6 格，
// 这样无论候选数是多少，相邻两格（含首尾相接处）都不会同色
const slicePaint = computed(() => {
  const n = wheelFoods.value.length
  const picked = []
  for (let i = 0; i < n; i++) {
    const banned = new Set()
    if (i > 0) banned.add(picked[i - 1].fill)
    if (i === n - 1 && n > 1) banned.add(picked[0].fill)
    const recent = picked.slice(-5).map(p => p.fill)
    const pick =
      PALETTE.find(c => !banned.has(c.fill) && !recent.includes(c.fill)) ||
      PALETTE.find(c => !banned.has(c.fill))
    picked.push(pick)
  }
  return picked
})

// 角度以 12 点为 0°，顺时针为正
function polar(angle, radius) {
  const rad = ((angle - 90) * Math.PI) / 180
  return [180 + radius * Math.cos(rad), 180 + radius * Math.sin(rad)]
}

// 每一格留出细细的白色缝隙（参考图的分隔线）
function slicePath(i) {
  const n = wheelFoods.value.length
  const seg = 360 / n
  const gap = Math.min(1.6, seg * 0.06)
  const start = i * seg - seg / 2 + gap / 2
  const end = i * seg + seg / 2 - gap / 2
  const [x1, y1] = polar(start, 182)
  const [x2, y2] = polar(end, 182)
  const largeArc = end - start > 180 ? 1 : 0
  return `M 180 180 L ${x1.toFixed(2)} ${y1.toFixed(2)} A 182 182 0 ${largeArc} 1 ${x2.toFixed(2)} ${y2.toFixed(2)} Z`
}

// 文字沿半径放射排列：顺时针为正向；
// 左半圈整体翻转 180°，让每一格的字都保持可读的正向
function labelStyle(i, f) {
  const n = wheelFoods.value.length
  const seg = 360 / n
  const phi = i * seg
  const rad = (phi * Math.PI) / 180
  const radius = 128
  const x = 180 + radius * Math.sin(rad)
  const y = 180 - radius * Math.cos(rad)

  let rot = phi + 90
  rot = ((rot % 360) + 360) % 360
  if (rot > 90 && rot < 270) rot -= 180

  return {
    left: `${(x / 360) * 100}%`,
    top: `${(y / 360) * 100}%`,
    transform: `translate(-50%, -50%) rotate(${rot}deg)`,
    color: slicePaint.value[i].ink,
    fontSize: `${labelFont(f.name)}px`,
  }
}

function spin() {
  const candidates = wheelFoods.value
  if (!candidates.length || spinning.value) return

  const targetIdx = Math.floor(Math.random() * candidates.length)
  const target = candidates[targetIdx]
  const seg = 360 / candidates.length

  spinning.value = true
  result.value = null

  // 把当前角度归一到 0~360，再补足到「目标格中心正对顶部指针」所需的角度
  const current = ((rotation.value % 360) + 360) % 360
  const targetAngle = ((-targetIdx * seg) % 360 + 360) % 360
  let delta = targetAngle - current
  if (delta < 0) delta += 360
  // 小抖动，避免每次都精准停在正中间（仍保证落在目标格内）
  const jitter = (Math.random() - 0.5) * Math.min(seg * 0.3, 10)

  rotation.value += SPIN_TURNS * 360 + delta + jitter

  setTimeout(() => {
    result.value = target
    spinning.value = false
  }, SPIN_MS + 60)
}
</script>

<template>
  <div class="page">
    <section class="wheel-hero">
      <div>
        <h1 class="wheel-title">今天吃点什么？<br><span>交给转盘吧。</span></h1>
      </div>
    </section>

    <section class="wheel-layout">
      <!-- 转盘卡（形状参考图：白色外环 + 放射扇形 + 中心抽取） -->
      <div class="card wheel-card">
        <div class="wheel-stage" ref="stageEl">
          <!-- 顶部指针 -->
          <svg v-if="wheelFoods.length" class="pointer" viewBox="0 0 64 70" aria-hidden="true">
            <defs>
              <linearGradient id="wheel-pointer-gradient" x1="0" y1="0" x2="0" y2="1">
                <stop offset="0%" stop-color="#f9a8d4" />
                <stop offset="100%" stop-color="#f47abd" />
              </linearGradient>
            </defs>
            <path
              d="M9 1 H55 C59.4 1 63 4.6 63 9 V26 L32 69 L1 26 V9 C1 4.6 4.6 1 9 1 Z"
              fill="url(#wheel-pointer-gradient)"
              stroke="#fff"
              stroke-width="2.5"
              stroke-linejoin="round"
            />
          </svg>

          <div class="wheel-ring">
            <div
              class="wheel"
              :style="{
                transform: `rotate(${rotation}deg)`,
                transition: spinning ? `transform ${SPIN_MS}ms cubic-bezier(0.16, 0.84, 0.16, 1)` : 'none',
              }"
            >
              <!-- 扇形：每一格颜色不同，格与格之间留白色细缝 -->
              <svg class="wheel-svg" viewBox="0 0 360 360" aria-hidden="true">
                <path
                  v-for="(f, i) in wheelFoods"
                  :key="`seg-${f.id}`"
                  :d="slicePath(i)"
                  :fill="slicePaint[i].fill"
                  class="slice"
                />
              </svg>

              <!-- 每一格的文字，沿半径呈放射状，跟随转盘一起旋转 -->
              <span
                v-for="(f, i) in wheelFoods"
                :key="`label-${f.id}`"
                class="slice-label"
                :class="{ 'is-light': slicePaint[i].ink === '#FFFFFF' }"
                :style="labelStyle(i, f)"
              >{{ f.name }}</span>
            </div>

            <div v-if="!wheelFoods.length" class="wheel-empty">
              当前筛选下还没有候选美食
              <small>放宽预算，或换个分类试试</small>
            </div>
          </div>

          <!-- 中心抽取按钮：白色圆盘 + 播放三角 + "抽取"，不跟随转盘转 -->
          <button
            v-if="wheelFoods.length"
            class="wheel-center"
            :disabled="spinning"
            :class="{ disabled: spinning }"
            aria-label="抽取"
            @click="spin"
          >
            <span class="play" aria-hidden="true"></span>
            <span class="center-text">{{ spinning ? '转动中' : '抽取' }}</span>
          </button>
        </div>

        <p class="points-hint">美食打卡可获得 <b>+10 积分</b></p>
      </div>

      <!-- 筛选卡 -->
      <div class="card filter-card" :class="{ busy: spinning }">
        <div class="filter-heading">
          <h3 class="filter-title">挑选你的口味</h3>
          <button class="refresh-button" type="button" :disabled="spinning || !filtered.length" @click="refreshCandidates" title="从当前符合条件的完整菜单中随机换一批候选菜品">
            <span aria-hidden="true">↻</span> 换一批候选
          </button>
        </div>

        <label class="field-label">美食分类</label>
        <div class="chips">
          <button
            v-for="c in categories"
            :key="c"
            class="chip"
            :class="{ active: selected === c }"
            :disabled="spinning"
            @click="selected = c"
          >{{ c }}</button>
        </div>

        <label class="field-label" for="budget-cap">预算上限 <b>¥{{ budgetCap }}</b></label>
        <input id="budget-cap" type="number" min="5" max="50" step="1" v-model.number="budgetCap" class="budget-input" :disabled="spinning" @change="updateBudgetCap(budgetCap)" @keyup.enter="updateBudgetCap(budgetCap)" />
        <label class="field-label" for="budget-range">当前预算 <b>¥{{ budget }}</b></label>
        <input id="budget-range" type="range" min="5" :max="budgetCap" step="1" v-model.number="budget" class="range" :disabled="spinning" />
        <div class="range-labels"><span>¥5</span><span>¥{{ budgetCap }}</span></div>

        <div class="filter-hint">
          <SvgIcon name="cloud" size="18" stroke="currentColor" />
          今天的好心情，从一顿好饭开始。
          <br>共 <b>{{ filtered.length }}</b> 道候选美食
        </div>
      </div>
    </section>

    <!-- 结果弹窗 -->
    <div v-if="result" class="modal-backdrop" @click.self="result = null">
      <div class="modal animate-pop">
        <button class="btn btn-ghost btn-sm" style="position:absolute;top:10px;right:10px" @click="result = null">×</button>
        <div style="width:100px;height:100px;margin:0 auto 8px;border:1px solid #fbcfe8;border-radius:16px;overflow:hidden">
          <img :src="result.image" class="food-img" />
        </div>
        <h3 style="margin:4px 0 10px;font-size:22px">今天就吃它！</h3>
        <div class="result-meal">
          <div class="result-info">
            <b>{{ result.name }}</b>
            <small>{{ result.shop }} · {{ result.category }}</small>
          </div>
          <b class="result-price">¥{{ result.price }}</b>
        </div>
        <div class="modal-actions">
          <router-link class="btn btn-pink" :to="`/food/detail/${result.id}`">查看详情</router-link>
          <router-link class="btn btn-yellow" :to="`/user/checkin/${result.id}`">去打卡 +10</router-link>
          <button class="btn btn-ghost" @click="result = null">再转一次</button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.wheel-hero { margin-bottom: 28px; }
.wheel-title { font-size: 34px; margin: 10px 0 8px; font-weight: 700; letter-spacing: -.02em; line-height: 1.25; }
.wheel-title span { color: var(--pink-deep); }

.wheel-layout {
  display: grid; grid-template-columns: 1.4fr 1fr; gap: 24px;
}

/* === 转盘卡 === */
.wheel-card { text-align: center; padding: 46px 32px 26px; display: flex; flex-direction: column; align-items: center; }

.wheel-stage {
  position: relative;
  width: min(100%, 440px);
  aspect-ratio: 1 / 1;
  margin: 6px auto 6px;
}

/* 厚厚的白色外环，像参考图里那圈奶油边 */
.wheel-ring {
  position: relative;
  width: 100%; height: 100%;
  padding: 5%;
  border-radius: 50%;
  background: #fff;
  box-shadow: 0 0 0 1px #fbcfe8, 0 16px 34px rgba(244,122,189,0.18);
}

.wheel {
  position: relative;
  width: 100%; height: 100%;
  border-radius: 50%;
  transform-origin: 50% 50%;
  will-change: transform;
}

.wheel-svg { position: absolute; inset: 0; width: 100%; height: 100%; display: block; }
.slice { stroke: none; }

/* 扇形上的文字：沿半径放射状排列（旋转角度由 labelStyle 计算） */
.slice-label {
  position: absolute;
  z-index: 2;
  font-size: 14px;
  font-weight: 800;
  line-height: 1;
  letter-spacing: .01em;
  white-space: nowrap;
  pointer-events: none;
  user-select: none;
}
.slice-label.is-light { text-shadow: 0 1px 3px rgba(96,23,63,0.28); }

/* 顶部指针：圆角梯形箭头，压在转盘外环上 */
.pointer {
  position: absolute;
  z-index: 8;
  top: -6.5%;
  left: 50%;
  width: 12.5%;
  height: auto;
  transform: translateX(-50%);
  filter: drop-shadow(0 5px 9px rgba(244,122,189,0.32));
  pointer-events: none;
}

/* 中心按钮：白色圆盘 + 播放三角 + "抽取" */
.wheel-center {
  position: absolute;
  z-index: 9;
  top: 50%; left: 50%;
  width: 32%;
  aspect-ratio: 1 / 1;
  transform: translate(-50%, -50%);
  display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 6px;
  border: none;
  border-radius: 50%;
  background: radial-gradient(circle at 50% 32%, #fff 0%, #fff 62%, #fff7fa 100%);
  box-shadow: 0 0 0 7px rgba(255,255,255,0.55), 0 10px 24px rgba(244,122,189,0.22);
  color: #e7559f;
  cursor: pointer;
  transition: transform .25s var(--ease-bounce), box-shadow .25s ease;
}
.wheel-center:hover:not(.disabled) { transform: translate(-50%, -50%) scale(1.05); box-shadow: 0 0 0 7px rgba(255,255,255,0.7), 0 14px 28px rgba(244,122,189,0.3); }
.wheel-center:active:not(.disabled) { transform: translate(-50%, -50%) scale(0.95); }
.wheel-center.disabled { opacity: .72; cursor: wait; }
.play {
  width: 0; height: 0;
  margin-left: 3px;
  border-top: 7px solid transparent;
  border-bottom: 7px solid transparent;
  border-left: 11px solid #f47abd;
}
.center-text { font-size: 17px; font-weight: 800; letter-spacing: .06em; line-height: 1; text-indent: .06em; }

/* 空状态 */
.wheel-empty {
  position: absolute; inset: 15%;
  z-index: 6;
  display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 6px;
  padding: 0 16%;
  border: 2px dashed #fbcfe8;
  border-radius: 50%;
  background: #fffafc;
  color: var(--ink-soft);
  font-size: 13px;
  line-height: 1.6;
  text-align: center;
}
.wheel-empty small { color: #b9a6b0; font-size: 12px; }

.points-hint { margin: 14px 0 0; color: var(--ink-soft); font-size: 14px; }
.points-hint b { color: var(--pink-deep); }

/* === 筛选卡 === */
.filter-card { padding: 28px; transition: opacity .2s ease; }
.filter-card.busy { opacity: .82; }
.filter-heading { display: flex; align-items: center; justify-content: space-between; gap: 12px; margin-bottom: 22px; }
.filter-title { display: flex; align-items: center; gap: 8px; margin: 0; font-size: 18px; font-weight: 700; color: var(--pink-deep); }
.refresh-button { flex: none; display: inline-flex; align-items: center; gap: 6px; padding: 8px 12px; border: 1px solid #fbcfe8; border-radius: 999px; background: #fff7fb; color: var(--pink-deep); font: inherit; font-size: 12px; font-weight: 700; cursor: pointer; transition: background .2s, transform .2s; }
.refresh-button:hover:not(:disabled) { background: #fce7f3; transform: translateY(-1px); }
.refresh-button:disabled { opacity: .5; cursor: not-allowed; }
.refresh-button span { font-size: 17px; line-height: 1; }
.field-label {
  display: flex; justify-content: space-between; align-items: center;
  font-weight: 700; font-size: 13px; letter-spacing: .02em;
  margin-bottom: 10px;
}
.field-label b { color: var(--pink-deep); }
.budget-input { width: 100%; margin: 0 0 10px; padding: 9px 12px; border: 1px solid #fbcfe8; border-radius: 12px; color: var(--ink); background: #fff; font: inherit; }
.chips { display: flex; flex-wrap: wrap; gap: 8px; margin-bottom: 22px; }
.chip {
  border: 1px solid #fbcfe8; border-radius: 999px; background: #fff;
  padding: 7px 16px; font-size: 13px; font-weight: 700; cursor: pointer;
  transition: all .2s var(--ease-bounce);
}
.chip:hover { transform: scale(1.05); background: #fff5fa; }
.chip.active { background: var(--pink); color: #fff; border-color: var(--pink); }
.chip:disabled { opacity: .55; cursor: not-allowed; transform: none; }
.range { width: 100%; accent-color: var(--pink-deep); }
.range:disabled { opacity: .5; }
.range-labels { display: flex; justify-content: space-between; font-size: 11px; color: var(--ink-soft); }
.filter-hint {
  margin-top: 22px; padding: 14px 16px;
  border: 1px solid #fce7f3; border-radius: 20px;
  background: rgba(249,168,212,0.08); color: var(--ink-soft); font-size: 13px; line-height: 1.7;
}
.filter-hint b { color: var(--pink-deep); }

/* 结果卡片内嵌 */
.result-meal {
  display: flex; align-items: center; justify-content: space-between; gap: 12px;
  padding: 14px 16px; border: 1px solid #fce7f3; border-radius: 20px; background: rgba(249,168,212,0.08); margin: 14px 0;
}
.result-info b { display: block; font-size: 16px; }
.result-info small { color: var(--ink-soft); font-size: 13px; }
.result-price { color: var(--pink-deep); font-size: 20px; font-weight: 700; }

@media (max-width: 820px) {
  .wheel-layout { grid-template-columns: 1fr; }
  .wheel-title { font-size: 28px; }
  .wheel-card { padding: 32px 18px 20px; }
  .wheel-stage { width: min(100%, 420px); }
  .wheel-center { width: 33%; }
  .center-text { font-size: 15px; }
}
</style>
