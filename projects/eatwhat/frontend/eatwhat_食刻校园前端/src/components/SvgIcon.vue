<script setup>
import { computed } from 'vue'
const props = defineProps({
  name: { type: String, required: true },
  size: { type: String, default: '24' }, // 数字字符串
  stroke: { type: String, default: 'currentColor' },
  fill: { type: String, default: 'none' },
})

const viewBox = '0 0 24 24'
const sw = 1.8 // stroke width 统一

const iconPaths = {
  // === 搜索（空状态）===
  search: `<circle cx="11" cy="11" r="7" /><path d="m20 20-4-4" />`,

  // === 心形（收藏）===
  heart: `<path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z" />`,

  // === 实心心形 ===
  heartFill: `<path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z" fill="currentColor" />`,

  // === 奖杯 ===
  trophy: `
    <path d="M6 9H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h2" />
    <path d="M18 9h2a2 2 0 0 0 2-2V5a2 2 0 0 0-2-2h-2" />
    <path d="M6 3h12v7a6 6 0 0 1-12 0V3z" />
    <path d="M6 21h12" />
    <path d="M8 21v-3a4 4 0 0 1 8 0v3" />
  `,

  // === 礼物盒 ===
  gift: `
    <rect x="3" y="8" width="18" height="13" rx="1.5" />
    <path d="M12 8v13" />
    <path d="M19 8H5" />
    <path d="M12 8s-3-5-5-5 0 5 5 5c5 0 8-5 5-5s-5 5-5 5z" />
  `,

  // === 盒子（兑换记录）===
  box: `
    <path d="M21 8 12 3 3 8l9 5 9-5z" />
    <path d="M3 8v8l9 5 9-5V8" />
    <path d="M12 13v10" />
  `,

  // === 卷轴（积分记录）===
  scroll: `
    <path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20" />
    <path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z" />
    <path d="M8 7h8M8 11h8M8 15h5" />
  `,

  // === 相机 ===
  camera: `
    <path d="M23 19a2 2 0 0 1-2 2H3a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h4l2-3h6l2 3h4a2 2 0 0 1 2 2z" />
    <circle cx="12" cy="13" r="4" />
  `,

  // === 烟花（成功）===
  spark: `
    <circle cx="12" cy="12" r="1.5" />
    <path d="M12 3v2M12 19v2M3 12h2M19 12h2M5.6 5.6l1.4 1.4M17 17l1.4 1.4M5.6 18.4 7 17M17 7l1.4-1.4" />
  `,

  // === 商店 ===
  shop: `
    <path d="M3 9 4.5 4h15L21 9" />
    <path d="M3 9v10h18V9" />
    <path d="M9 19v-6h6v6" />
  `,

  // === 面条/碗 ===
  bowl: `
    <path d="M2 12h20" />
    <path d="M4 12v1a10 10 0 0 0 16 0v-1" />
    <path d="M12 3v4M8 4v4M16 4v4" />
  `,

  // === 店铺（Admin）===
  store: `
    <rect x="3" y="7" width="18" height="14" rx="1" />
    <path d="M3 11h18" />
    <path d="M8 7V5a4 4 0 0 1 8 0v2" />
    <path d="M9 15h6" />
  `,

  // === 首页 ===
  home: `
    <path d="m3 9 9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z" />
    <path d="M9 22V12h6v10" />
  `,

  // === 标签 ===
  tag: `
    <path d="M20.59 13.41 13.42 20.58a2 2 0 0 1-2.83 0L2 12V2h10l8.59 8.59a2 2 0 0 1 0 2.82z" />
    <circle cx="7" cy="7" r="1.5" />
  `,

  // === 用户 ===
  user: `
    <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" />
    <circle cx="12" cy="7" r="4" />
  `,

  // === 用户组 ===
  users: `
    <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
    <circle cx="9" cy="7" r="4" />
    <path d="M23 21v-2a4 4 0 0 0-3-3.87" />
    <path d="M16 3.13a4 4 0 0 1 0 7.75" />
  `,

  // === 门（退出）===
  door: `
    <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" />
    <path d="m16 17 5-5-5-5" />
    <path d="M21 12H9" />
  `,

  // === 星星（皇冠替代）===
  star: `
    <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2" />
  `,

  // === 箭头 ===
  arrow: `
    <path d="M5 12h14M12 5l7 7-7 7" />
  `,

  // === 云朵 ===
  cloud: `
    <path d="M18 10h-1.26A8 8 0 1 0 9 20h9a5 5 0 0 0 0-10z" />
  `,

  // === 花朵 ===
  flower: `
    <circle cx="12" cy="12" r="2" />
    <circle cx="12" cy="5" r="2" />
    <circle cx="12" cy="19" r="2" />
    <circle cx="5" cy="12" r="2" />
    <circle cx="19" cy="12" r="2" />
    <circle cx="7" cy="7" r="2" />
    <circle cx="17" cy="17" r="2" />
    <circle cx="17" cy="7" r="2" />
    <circle cx="7" cy="17" r="2" />
  `,
}

const paths = computed(() => iconPaths[props.name] || iconPaths.star)
const size = computed(() => `${props.size}px`)
</script>

<template>
  <svg
    :width="size" :height="size"
    :viewBox="viewBox"
    fill="none"
    :stroke="stroke"
    :stroke-width="sw"
    stroke-linecap="round"
    stroke-linejoin="round"
    v-html="paths"
  />
</template>
