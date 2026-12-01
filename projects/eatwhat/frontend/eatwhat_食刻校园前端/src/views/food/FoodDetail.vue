<script setup>
import { computed, ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { foodApi, favoriteApi, normalizeFood } from '../../api'

const route = useRoute()
const router = useRouter()
const id = Number(route.params.id)
const food = ref(null), shop = ref(null)
onMounted(async()=>{ try { const r=await foodApi.detail(id); food.value=normalizeFood(r.data); shop.value={address:r.data.address}; const fav=await favoriteApi.list(); favIds.value=fav.data.some(f=>Number(f.id)===id)?[id]:[] } catch(e){ console.error(e) } })

const favIds = ref([])
async function toggleFav() {
  const i = favIds.value.indexOf(id)
  try { if (i >= 0) { await favoriteApi.remove(id); favIds.value.splice(i,1) } else { await favoriteApi.add(id); favIds.value.push(id) } } catch(e) { alert(e.message) }
}
</script>

<template>
  <div class="page page-inner" v-if="food">
    <div class="back-bar">
      <button class="back-btn" @click="$router.back()">返回</button>
      <h1 class="page-title">{{ food.name }}</h1>
    </div>

    <div class="detail-grid">
      <div class="card detail-left">
        <img :src="food.image" class="big-img" />
        <div class="price-sticker">¥{{ food.price }}</div>
      </div>

      <div class="card detail-right">
        <h2 class="detail-cat">{{ food.category }}</h2>
        <p class="detail-desc">{{ food.desc }}</p>

        <dl class="info-list">
          <div><dt>所属店铺</dt><dd><a @click="router.push(`/shop/detail/${food.shopId}`)">{{ food.shop }}</a></dd></div>
          <div><dt>店铺地址</dt><dd>{{ shop?.address || '—' }}</dd></div>
          <div><dt>单价</dt><dd class="price">¥{{ food.price }}</dd></div>
        </dl>

        <div class="action-row">
          <router-link class="btn btn-pink btn-decor" :to="`/user/checkin/${food.id}`">去打卡 +10</router-link>
          <button class="btn btn-yellow" @click="toggleFav">
            <SvgIcon :name="favIds.includes(food.id) ? 'heartFill' : 'heart'" size="18" stroke="currentColor" />
            {{ favIds.includes(food.id) ? ' 已收藏' : ' 收藏' }}
          </button>
          <router-link class="btn btn-ghost" to="/food/list">返回列表</router-link>
        </div>
      </div>
    </div>
  </div>
  <div v-else class="page empty card">
    <div class="empty-icon">😿</div>
    这道美食已下架或不存在
    <div style="margin-top:14px"><router-link class="btn btn-pink btn-sm" to="/food/list">去看看别的</router-link></div>
  </div>
</template>

<style scoped>
.detail-grid { display: grid; grid-template-columns: 1fr 1.2fr; gap: 24px; }
.detail-left { padding: 0; position: relative; overflow: hidden; }
.big-img { width: 100%; height: 100%; object-fit: cover; display: block; }
.price-sticker {
  position: absolute; top: 16px; right: 16px;
  border: 1px solid #fbcfe8; border-radius: 16px; background: var(--butter); color: var(--ink);
  padding: 10px 18px; font-weight: 700; font-size: 20px;
  box-shadow: var(--shadow-md); transform: rotate(-4deg);
}
.detail-right { padding: 28px; }
.detail-cat { display: inline-block; margin: 0 0 10px; font-size: 14px; font-weight: 700; color: var(--pink-deep); }
.detail-desc { color: var(--ink-soft); margin: 0 0 18px; line-height: 1.7; }
.info-list { margin: 0 0 22px; }
.info-list div { display: flex; padding: 10px 0; border-bottom: 1px dashed #fbcfe8; }
.info-list dt { width: 90px; font-weight: 700; font-size: 13px; text-transform: uppercase; letter-spacing: .04em; color: var(--ink-soft); }
.info-list dd { margin: 0; font-weight: 700; }
.info-list dd a { color: var(--pink-deep); cursor: pointer; text-decoration: none; }
.info-list dd.price { color: var(--pink-deep); font-size: 20px; font-weight: 700; }
.action-row { display: flex; gap: 12px; flex-wrap: wrap; }
@media (max-width: 820px) {
  .detail-grid { grid-template-columns: 1fr; }
}
</style>
