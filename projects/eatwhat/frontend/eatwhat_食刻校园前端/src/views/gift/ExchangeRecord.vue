<script setup>
import { ref, onMounted } from 'vue'
import { giftApi } from '../../api'
const exchangeRecords=ref([])
onMounted(async()=>{try{const r=await giftApi.mine();exchangeRecords.value=r.data.map(x=>({...x,gift:{name:x.name,image:x.image,color:'#fce7f3'},cost:x.points,time:x.create_time,status:Number(x.status)}))}catch(e){alert(e.message)}})
</script>

<template>
  <div class="page page-inner">
    <div class="back-bar">
      <button class="back-btn" @click="$router.back()">返回</button>
      <h1 class="page-title">兑换记录</h1>
    </div>

    <div v-if="exchangeRecords.length" class="ex-list">
      <div v-for="r in exchangeRecords" :key="r.id" class="card ex-item">
        <div class="ex-eph" :style="{ background: r.gift.color }">
          <img :src="r.gift.image" class="food-img" />
        </div>
        <div class="ex-info">
          <b>{{ r.gift.name }}</b>
          <small>{{ r.time }}</small>
        </div>
        <span class="ex-cost">-{{ r.cost }} 积分</span>
        <span class="pill" :class="r.status ? 'pill-mint' : 'pill-yellow'">{{ r.status ? '已领取' : '待领取' }}</span>
      </div>
    </div>
    <div v-else class="empty card">还没有兑换记录</div>
  </div>
</template>

<style scoped>
.page-inner { padding-top: 10px; }
.back-bar { margin-bottom: 16px; }

.ex-list { display: flex; flex-direction: column; gap: 12px; }
.ex-item { display: flex; align-items: center; gap: 14px; padding: 14px; }
.ex-eph { width: 56px; height: 56px; border: 1px solid #fbcfe8; border-radius: 16px; overflow: hidden; }
.ex-info b { display: block; font-size: 15px; font-weight: 700; }
.ex-info small { color: var(--ink-soft); font-size: 12px; }
.ex-cost { color: var(--danger); font-weight: 700; margin-left: auto; margin-right: 10px; }
</style>
