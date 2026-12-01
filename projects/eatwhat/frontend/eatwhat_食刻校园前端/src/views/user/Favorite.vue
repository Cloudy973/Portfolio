<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { favoriteApi, normalizeFood } from '../../api'
const router = useRouter()

const favFoods = ref([])
async function load(){try{const r=await favoriteApi.list();favFoods.value=r.data.map(normalizeFood)}catch(e){alert(e.message)}}
onMounted(load)
async function remove(id){try{await favoriteApi.remove(id);favFoods.value=favFoods.value.filter(f=>f.id!==id)}catch(e){alert(e.message)}}
</script>

<template>
  <div class="page page-inner">
    <div class="back-bar">
      <button class="back-btn" @click="$router.back()">返回</button>
      <h1 class="page-title">我的收藏</h1>
    </div>

    <div v-if="favFoods.length" class="fav-grid">
      <div v-for="f in favFoods" :key="f.id" class="card fav-item">
        <div class="fe" @click="router.push(`/food/detail/${f.id}`)">
          <img :src="f.image" class="food-img-sm" />
        </div>
        <div class="fi" @click="router.push(`/food/detail/${f.id}`)">
          <b>{{f.name}}</b>
          <small>{{f.shop}} · {{f.category}}</small>
          <div class="fp">¥{{f.price}}</div>
        </div>
        <button class="btn btn-danger btn-sm" @click="remove(f.id)">取消收藏</button>
      </div>
    </div>
    <div v-else class="empty card">
      <div class="empty-icon"><SvgIcon name="heart" size="48" stroke="currentColor" /></div>
      还没有收藏任何美食
      <div style="margin-top:14px"><router-link class="btn btn-pink btn-sm" to="/food/list">去探索美食</router-link></div>
    </div>
  </div>
</template>

<style scoped>
.fav-grid { display: grid; grid-template-columns: repeat(2,1fr); gap: 16px; }
.fav-item { display: flex; align-items: center; gap: 14px; padding: 16px; }
.fe { width: 60px; height: 60px; border: 1px solid #fbcfe8; border-radius: 16px; overflow: hidden; flex: none; cursor: pointer; }
.fi { flex: 1; min-width: 0; cursor: pointer; }
.fi b { display: block; font-size: 15px; font-weight: 700; }
.fi small { color: var(--ink-soft); font-size: 12px; }
.fp { color: var(--pink-deep); font-weight: 700; margin-top: 4px; }
@media (max-width: 720px) { .fav-grid { grid-template-columns: 1fr; } }
</style>
