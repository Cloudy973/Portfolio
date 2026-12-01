<script setup>
import { reactive, onMounted } from 'vue'
import { userApi } from '../../api'
const currentUser=reactive({totalPoints:0,availablePoints:0,rank:0})
onMounted(async()=>{try{const r=await userApi.me();Object.assign(currentUser,{totalPoints:r.data.total_points,availablePoints:r.data.available_points,rank:r.data.rank})}catch(e){alert(e.message)}})
</script>

<template>
  <div class="page page-inner">
    <div class="back-bar">
      <button class="back-btn" @click="$router.back()">返回</button>
      <h1 class="page-title">积分概览</h1>
    </div>

    <div class="points-grid">
      <div class="card card-pink pts-card">
        <span class="pts-label">累计积分</span>
        <span class="pts-num">{{ currentUser.totalPoints }}</span>
        <span class="pts-sub">累计获得的总积分，兑换时扣减可用积分</span>
      </div>
      <div class="card card-yellow pts-card">
        <span class="pts-label">可用积分</span>
        <span class="pts-num">{{ currentUser.availablePoints }}</span>
        <span class="pts-sub">可用于积分商城兑换</span>
      </div>
      <div class="card card-lavender pts-card">
        <span class="pts-label">当前排名</span>
        <span class="pts-num">#{{ currentUser.rank }}</span>
        <span class="pts-sub">累计积分排行榜</span>
      </div>
    </div>

    <div class="entry-grid">
      <router-link class="card entry-card" to="/user/points-record"><SvgIcon name="scroll" size="24" stroke="currentColor" /><div><b>积分记录</b></div></router-link>
      <router-link class="card entry-card" to="/ranking"><SvgIcon name="trophy" size="24" stroke="currentColor" /><div><b>积分排行榜</b></div></router-link>
      <router-link class="card entry-card" to="/gift/list"><SvgIcon name="gift" size="24" stroke="currentColor" /><div><b>前往积分商城</b></div></router-link>
    </div>
  </div>
</template>

<style scoped>
.points-grid { display: grid; grid-template-columns: repeat(3,1fr); gap: 18px; margin-bottom: 22px; }
.pts-card { text-align: center; padding: 26px 14px; }
.pts-label { font-size: 12px; text-transform: uppercase; letter-spacing: .08em; font-weight: 700; color: var(--ink-soft); }
.pts-num { display: block; font-size: 48px; font-weight: 700; margin: 10px 0 6px; color: var(--pink-deep); }
.pts-sub { font-size: 12px; color: var(--ink-soft); }

.entry-grid { display: grid; grid-template-columns: repeat(3,1fr); gap: 14px; }
.entry-card {
  display: flex; align-items: center; gap: 12px; padding: 16px;
  text-decoration: none; color: inherit;
}
.entry-card svg { width: 40px; height: 40px; padding: 8px; border: 1px solid #fbcfe8; border-radius: 16px; background: var(--butter); flex: none; box-shadow: var(--shadow-sm); }
.entry-card b { font-size: 15px; font-weight: 700; }

@media (max-width: 720px) { .points-grid, .entry-grid { grid-template-columns: 1fr; } }
</style>
