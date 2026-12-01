<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { foodApi, normalizeFood } from '../../api'

const route = useRoute()
const id = Number(route.params.id)
const shop = ref(null), shopFoods = ref([])
onMounted(async()=>{ try { const r=await foodApi.shop(id); shop.value={id:r.data.id,name:r.data.name,address:r.data.address}; shopFoods.value=(r.data.foods||[]).map(normalizeFood) } catch(e){console.error(e)} })
</script>

<template>
  <div class="page page-inner" v-if="shop">
    <div class="back-bar">
      <button class="back-btn" @click="$router.back()">返回</button>
      <h1 class="page-title">{{ shop.name }}</h1>
    </div>

    <div class="card shop-head">
      <div class="shop-emoji shop-letter">{{ shop.name.charAt(0) }}</div>
      <div>
        <p class="shop-addr">📍 {{ shop.address }}</p>
      </div>
      <span class="pill pill-pink">{{ shopFoods.length }} 道在售</span>
    </div>

    <h2 style="margin:28px 0 14px;font-size:18px;font-weight:700">这家店的美食</h2>

    <div v-if="shopFoods.length" class="food-grid">
      <router-link
        v-for="f in shopFoods" :key="f.id"
        :to="`/food/detail/${f.id}`"
        class="card shop-food"
      >
        <div class="sfe"><img :src="f.image" class="food-img-sm" /></div>
        <div>
          <b>{{f.name}}</b>
          <small>{{f.category}}</small>
        </div>
        <b class="fp">¥{{f.price}}</b>
      </router-link>
    </div>
    <div v-else class="empty card">这家店暂无可售美食</div>
  </div>
  <div v-else class="page empty card">店铺不存在</div>
</template>

<style scoped>
.shop-head { display: flex; align-items: center; gap: 18px; padding: 22px; }
.shop-emoji {
  width: 60px; height: 60px; font-size: 28px;
  border: 1px solid #fbcfe8; border-radius: 16px; background: var(--butter);
  display: grid; place-items: center;
  box-shadow: var(--shadow-sm);
}
.shop-addr { color: var(--ink-soft); margin: 6px 0 0; }
.shop-emoji.shop-letter { font-weight: 800; color: var(--pink-deep); }

.food-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; }
.shop-food {
  display: flex; align-items: center; gap: 12px; padding: 14px;
  text-decoration: none; color: inherit;
}
.sfe { width: 48px; height: 48px; overflow: hidden; border: 1px solid #fbcfe8; border-radius: 16px; }
.shop-food b { display: block; font-size: 14px; }
.shop-food small { color: var(--ink-soft); font-size: 12px; }
.shop-food .fp { color: var(--pink-deep); margin-left: auto; font-size: 16px; }
@media (max-width: 720px) { .food-grid { grid-template-columns: repeat(2, 1fr); } }
@media (max-width: 480px) { .food-grid { grid-template-columns: 1fr; } }
</style>
