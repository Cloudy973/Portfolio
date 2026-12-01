<script setup>
import { ref, onMounted } from 'vue'
import { adminApi } from '../../api'
const adminStats=ref({userCount:0,foodCount:0,shopCount:0,giftCount:0,exchangeCount:0}),adminExchanges=ref([])
onMounted(async()=>{try{const [u,f,s,g,e]=await Promise.all([adminApi.users(),adminApi.foods(),adminApi.shops(),adminApi.gifts(),adminApi.exchanges()]);adminStats.value={userCount:u.data.length,foodCount:f.data.length,shopCount:s.data.length,giftCount:g.data.length,exchangeCount:e.data.length};adminExchanges.value=e.data.map(x=>({...x,gift:{name:x.giftName},cost:x.cost,time:x.time,status:Number(x.status)}))}catch(e){alert(e.message)}})
</script>

<template>
  <div>
    <span class="eyebrow">ADMIN DASHBOARD</span>
    <h1 class="page-title">后台概览</h1>

    <div class="stats-grid">
      <div class="card stat-card card-pink">
        <span class="stat-label">用户总数</span>
        <span class="stat-num">{{ adminStats.userCount }}</span>
      </div>
      <div class="card stat-card card-yellow">
        <span class="stat-label">美食总数</span>
        <span class="stat-num">{{ adminStats.foodCount }}</span>
      </div>
      <div class="card stat-card card-lavender">
        <span class="stat-label">店铺总数</span>
        <span class="stat-num">{{ adminStats.shopCount }}</span>
      </div>
      <div class="card stat-card">
        <span class="stat-label">礼品总数</span>
        <span class="stat-num">{{ adminStats.giftCount }}</span>
      </div>
      <div class="card stat-card card-sky">
        <span class="stat-label">兑换记录</span>
        <span class="stat-num">{{ adminStats.exchangeCount }}</span>
      </div>
    </div>

    <h2 style="margin:28px 0 14px;font-size:18px">最新兑换记录</h2>
    <div class="table-scroll">
    <table class="bs-table">
      <thead>
        <tr><th>ID</th><th>用户</th><th>礼品</th><th>消耗</th><th>时间</th><th>状态</th></tr>
      </thead>
      <tbody>
        <tr v-for="e in adminExchanges.slice(0,5)" :key="e.id">
          <td>#{{ e.id }}</td>
          <td>{{ e.username }}</td>
          <td>{{ e.gift.name }}</td>
          <td style="color:var(--pink-deep);font-weight:700">-{{ e.cost }}</td>
          <td>{{ e.time }}</td>
          <td>
            <span class="pill" :class="e.status ? 'pill-mint' : 'pill-yellow'">
              {{ e.status ? '已领取' : '待领取' }}
            </span>
          </td>
        </tr>
      </tbody>
    </table>
    </div>
  </div>
</template>

<style scoped>
.stats-grid { display: grid; grid-template-columns: repeat(5,1fr); gap: 14px; }
.stat-card { text-align: center; padding: 18px 10px; }
.stat-label { font-size: 11px; font-weight: 700; text-transform: uppercase; letter-spacing: .08em; color: var(--ink-soft); }
.stat-num { display: block; font-size: 36px; font-weight: 700; margin-top: 6px; color: var(--pink-deep); }
@media (max-width: 820px) { .stats-grid { grid-template-columns: repeat(3,1fr); } }
@media (max-width: 480px) { .stats-grid { grid-template-columns: repeat(2,1fr); } }
</style>
