<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { giftApi, userApi } from '../../api'
const route = useRoute()
const router = useRouter()
const fromCenter = computed(() => route.query.from === 'center')
const gifts=ref([]), currentUser=ref({availablePoints:0})
onMounted(async()=>{try{const g=await giftApi.list();gifts.value=g.data.map(x=>({...x,onSale:Number(x.onSale)===1}));if(JSON.parse(localStorage.getItem('campusUser')||'null')?.id){try{const u=await userApi.me();currentUser.value={availablePoints:u.data.available_points}}catch{}}}catch(e){alert(e.message)}})
function goBack() {
  if (window.history.length > 1) router.back()
  else router.push('/user/center')
}

</script>

<template>
  <div class="page page-inner">
    <div class="back-bar">
      <button v-if="fromCenter" class="back-btn" type="button" @click="goBack">返回</button>
      <h1 class="page-title">积分商城</h1>
    </div>

    <div class="mall-header">
      <div class="avail card card-pink">
        可用积分：<b>{{ currentUser.availablePoints }}</b>
      </div>
      <router-link class="btn btn-ghost btn-sm" to="/user/exchange-record">兑换记录</router-link>
    </div>

    <div class="gift-list">
      <div v-for="g in gifts.filter(x => x.onSale)" :key="g.id" class="card gift-row">
        <div class="g-img-wrap">
          <img :src="g.image" class="food-img" />
        </div>
        <div class="g-info">
          <b>{{ g.name }}</b>
          <small>库存 {{ g.stock }}</small>
        </div>
        <div class="g-right">
          <span class="g-pts">{{ g.points }} 积分</span>
          <router-link class="btn btn-pink btn-sm" :to="`/gift/detail/${g.id}`">兑换</router-link>
        </div>
      </div>
    </div>

    <div v-if="!gifts.some(g => g.onSale)" class="empty card">暂无可兑换礼品</div>
  </div>
</template>

<style scoped>
.back-bar { margin-bottom: 0; }
.back-bar .page-title {
  margin: 10px 0 28px;
  font-size: 34px;
  font-weight: 700;
  line-height: 1.25;
  letter-spacing: -.02em;
}
@media (max-width: 820px) { .back-bar .page-title { font-size: 28px; } }

.mall-header { display: flex; align-items: center; justify-content: space-between; gap: 12px; margin-bottom: 20px; }
.avail { padding: 10px 16px; font-weight: 700; font-size: 14px; border: 1px solid #fbcfe8; border-radius: 16px; box-shadow: var(--shadow-sm); }
.avail b { color: var(--pink-deep); font-size: 20px; margin-left: 6px; }

.gift-list { display: flex; flex-direction: column; gap: 12px; }
.gift-row {
  display: flex; align-items: center; gap: 14px; padding: 9px 16px;
}
.g-img-wrap {
  width: 64px; height: 64px; flex: none; overflow: hidden;
  border: 1px solid #fbcfe8; border-radius: 16px; background: #fff;
}
.g-info { flex: 1; min-width: 0; }
.g-info b { display: block; font-size: 16px; font-weight: 700; }
.g-info small { color: var(--ink-soft); font-size: 12px; }

.g-right { display: flex; flex-direction: column; align-items: flex-end; gap: 6px; flex: none; }
.g-pts {
  display: inline-block;
  background: var(--butter); color: var(--ink);
  border: 1px solid #fbcfe8; border-radius: 999px; padding: 6px 14px; font-weight: 700;
  box-shadow: var(--shadow-sm);
}

@media (max-width: 600px) {
  .gift-row { flex-wrap: wrap; }
  .g-right { width: 100%; flex-direction: row; justify-content: flex-end; }
}
</style>
