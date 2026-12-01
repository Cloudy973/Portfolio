<script setup>
import { ref, onMounted } from 'vue'
import { userApi } from '../../api'
const pointsRecords=ref([]), currentUser=ref({availablePoints:0})
onMounted(async()=>{try{const [p,u]=await Promise.all([userApi.points(),userApi.me()]);pointsRecords.value=p.data;currentUser.value.availablePoints=u.data.available_points}catch(e){alert(e.message)}})
</script>

<template>
  <div class="page page-inner">
    <div class="back-bar">
      <button class="back-btn" @click="$router.back()">返回</button>
      <h1 class="page-title">积分记录</h1>
    </div>

    <div class="avail-box">当前可用积分：<b>{{ currentUser.availablePoints }}</b></div>

    <div class="rec-list" v-if="pointsRecords.length">
      <div v-for="r in pointsRecords" :key="r.id" class="card rec-item" :class="{ gain: r.delta > 0 }">
        <div class="rec-left">
          <span class="rec-type">{{ r.type }}</span>
          <span class="rec-time">{{ r.time }}</span>
        </div>
        <div class="rec-delta" :class="{ plus: r.delta > 0, minus: r.delta < 0 }">
          {{ r.delta > 0 ? '+' : '' }}{{ r.delta }}
        </div>
      </div>
    </div>
    <div v-else class="empty card">暂无积分记录</div>
  </div>
</template>

<style scoped>
.avail-box {
  border: 1px solid #fbcfe8; border-radius: 16px; box-shadow: var(--shadow-sm);
  background: var(--butter); padding: 10px 16px;
  font-weight: 700; font-size: 14px; margin-bottom: 22px;
  display: inline-block;
}
.avail-box b { color: var(--pink-deep); font-size: 18px; margin-left: 6px; }

.rec-list { display: flex; flex-direction: column; gap: 12px; }
.rec-item {
  display: flex; justify-content: space-between; align-items: center;
  padding: 16px; background: #fff;
}
.rec-item.gain { background: #fff5fa; }
.rec-type { display: block; font-weight: 700; font-size: 15px; }
.rec-time { color: var(--ink-soft); font-size: 12px; }
.rec-delta { font-size: 24px; font-weight: 700; }
.rec-delta.plus { color: var(--ok); }
.rec-delta.minus { color: var(--danger); }
</style>
