<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { userApi } from '../../api'
const route = useRoute()
const router = useRouter()
const fromCenter = computed(() => route.query.from === 'center')
function goBack() {
  if (window.history.length > 1) router.back()
  else router.push('/user/center')
}

const rankings=ref([]), currentUser=ref({nickname:'我',avatar:'',totalPoints:0}), loggedIn=ref(false)
onMounted(async()=>{try{const r=await userApi.ranking({page:1,size:100});rankings.value=r.data.map((x,i)=>({...x,rank:i+1,points:x.points}));if(JSON.parse(localStorage.getItem('campusUser')||'null')?.id){try{const u=await userApi.me();loggedIn.value=u.data.role==='USER';currentUser.value={nickname:u.data.username,avatar:u.data.avatar||'',totalPoints:u.data.total_points}}catch{}}}catch(e){alert(e.message)}})
const top3 = computed(()=>rankings.value.slice(0,3))
const rest = computed(()=>rankings.value.slice(3))
const medalColors = ['gold', 'silver', 'bronze']
</script>

<template>
  <div class="page page-inner">
    <div class="back-bar">
      <button v-if="fromCenter" class="back-btn" type="button" @click="goBack">返回</button>
      <h1 class="page-title">累计积分榜</h1>
    </div>

    <div class="card rank-table-card">
      <h2 class="rank-heading">累计积分排行榜</h2>
      <div v-if="rankings.length===0" class="empty">目前还没有排行数据，注册并完成美食打卡后即可上榜。</div>
      <div v-for="r in rankings" :key="r.id" class="rank-row" :class="{ 'top-three': r.rank <= 3, [`medal-${medalColors[r.rank - 1]}`]: r.rank <= 3 }">
        <span v-if="r.rank <= 3" class="medal" :aria-label="`第${r.rank}名`">{{ r.rank }}</span>
        <span v-else class="rn">{{ r.rank }}</span>
        <span class="remoji"><img :src="r.avatar || '/food-placeholder.jpg'" class="avatar-img-sm" :alt="`${r.username}头像`" /></span>
        <span class="runame">{{ r.username }}</span>
        <span class="rpts">{{ r.points }} 分</span>
      </div>
      <div v-if="loggedIn" class="rank-row me">
        <span class="rn">—</span>
        <span class="remoji"><img :src="currentUser.avatar || '/food-placeholder.jpg'" class="avatar-img-sm" :alt="`${currentUser.nickname}头像`" /></span>
        <span class="runame">{{ currentUser.nickname }} <small style="color:var(--pink-deep);font-size:11px">(我)</small></span>
        <span class="rpts">{{ currentUser.totalPoints }} 分</span>
      </div>
    </div>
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

.avatar-img-sm { width: 100%; height: 100%; object-fit: cover; display: block; border-radius: 50%; }

.rank-table-card { padding: 20px; overflow: hidden; }
.rank-heading { margin: 0 0 14px; font-size: 21px; }
.rank-row {
  display: grid; grid-template-columns: 44px 48px minmax(0, 1fr) auto; align-items: center;
  gap: 12px; min-height: 68px; padding: 10px 16px; border-bottom: 1px solid #fce7f3;
}
.rank-row:last-child { border-bottom: none; }
.rank-row.me { background: #fff5fa; font-weight: 700; }
.rank-row.top-three { border-bottom-color: rgba(255,255,255,.65); }
.rank-row.medal-gold { background: #fff5d9; }
.rank-row.medal-silver { background: #f1f4f8; }
.rank-row.medal-bronze { background: #fff0e8; }
.rn { justify-self: center; font-weight: 700; color: var(--ink-soft); font-size: 17px; }
.medal {
  display: grid; place-items: center; justify-self: center;
  width: 38px; height: 42px; color: #fffdf7; font-size: 21px; font-weight: 900;
  line-height: 1; filter: drop-shadow(0 2px 2px rgba(60,45,30,.18));
  clip-path: polygon(50% 0, 95% 23%, 95% 76%, 50% 100%, 5% 76%, 5% 23%);
  -webkit-text-stroke: .35px rgba(90,65,30,.22);
}
.medal-gold .medal { background: linear-gradient(135deg, #fff1a3 0%, #ffc928 42%, #ed8d13 100%); }
.medal-silver .medal { background: linear-gradient(135deg, #f7fbff 0%, #bccbd9 45%, #8295aa 100%); }
.medal-bronze .medal { background: linear-gradient(135deg, #ffd2a9 0%, #ff987d 48%, #e85f62 100%); }
.remoji { width: 36px; height: 36px; text-align: center; display: grid; place-items: center; border: 1px solid rgba(255,255,255,.6); border-radius: 50%; background: #fff; overflow: hidden; }
.runame { font-size: 15px; font-weight: 700; }
.rpts { color: var(--pink-deep); font-weight: 700; white-space: nowrap; }
@media (max-width: 480px) {
  .rank-table-card { padding: 14px 10px; }
  .rank-heading { margin-left: 6px; }
  .rank-row { grid-template-columns: 36px 40px minmax(0, 1fr) auto; gap: 8px; padding: 9px 8px; }
  .medal { width: 34px; height: 38px; font-size: 19px; }
  .runame { font-size: 14px; }
  .rpts { font-size: 13px; }
}
</style>
