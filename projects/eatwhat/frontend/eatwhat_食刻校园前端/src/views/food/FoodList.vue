<script setup>
import { computed, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { foodApi, favoriteApi, normalizeFood } from '../../api'
const router = useRouter()
const foods = ref([]), categories = ref(['全部']), shops = ref([])

const kw = ref('')
const cat = ref('全部')
const maxPrice = ref(30)
const favIds = ref([])
const expandedShopIds = ref([])

let searchTimer
async function load() { try { const [fs,cs] = await Promise.all([foodApi.list({keyword:kw.value||undefined,category:cat.value==='全部'?undefined:cat.value,maxPrice:Number(maxPrice.value)}),foodApi.categories()]); foods.value=fs.data.map(normalizeFood); categories.value=['全部',...cs.data.map(c=>c.name)]; const user=JSON.parse(localStorage.getItem('campusUser')||'null'); if(user?.id){try{const favs=await favoriteApi.list();favIds.value=favs.data.map(f=>Number(f.id))}catch{favIds.value=[]}} else favIds.value=[]; const sm=new Map(); foods.value.forEach(f=>sm.set(f.shopId,{id:f.shopId,name:f.shop,address:f.address})); shops.value=[...sm.values()] } catch(e) { console.error(e); alert(e.message) } }
watch([kw,cat,maxPrice],()=>{clearTimeout(searchTimer);searchTimer=setTimeout(load,250)},{immediate:true})
const list = computed(() => foods.value)
const groupedShops = computed(() => shops.value
  .map(shop => ({
    ...shop,
    foods: list.value.filter(food => food.shopId === shop.id),
  }))
  .filter(shop => shop.foods.length)
)

async function toggleFav(id) {
  const i = favIds.value.indexOf(id)
  try { if (i >= 0) { await favoriteApi.remove(id); favIds.value.splice(i,1) } else { await favoriteApi.add(id); favIds.value.push(id) } } catch(e) { alert(e.message) }
}
function reset() { kw.value = ''; cat.value = '全部'; maxPrice.value = 30 }
function toggleShop(shopId) {
  const index = expandedShopIds.value.indexOf(shopId)
  if (index >= 0) expandedShopIds.value.splice(index, 1)
  else expandedShopIds.value.push(shopId)
}
</script>

<template>
  <div class="page page-inner">
    <h1 class="page-title">发现校园美味</h1>

    <div class="card filter-row">
      <div class="filter-main">
        <input v-model="kw" class="input" placeholder="搜美食或店铺…" />
        <select v-model="cat" class="select" style="max-width:140px">
          <option v-for="c in categories" :key="c">{{ c }}</option>
        </select>
        <input v-model="maxPrice" type="number" min="1" max="50" class="input" style="max-width:100px" placeholder="最高价" />
        <button class="btn btn-pink btn-sm" @click="reset">重置</button>
      </div>
    </div>

    <div v-if="groupedShops.length" class="shop-list">
      <section v-for="shop in groupedShops" :key="shop.id" class="card shop-group">
        <button
          class="shop-heading"
          :class="{ expanded: expandedShopIds.includes(shop.id) }"
          :aria-expanded="expandedShopIds.includes(shop.id)"
          @click="toggleShop(shop.id)"
        >
          <span class="shop-mark shop-letter">{{ shop.name.charAt(0) }}</span>
          <span class="shop-title"><b>{{ shop.name }}</b><small>{{ shop.foods.length }} 道符合条件的菜品 · 校南门小吃街</small></span>
          <span class="shop-arrow">{{ expandedShopIds.includes(shop.id) ? '收起' : '展开' }} <span class="chevron">⌄</span></span>
        </button>
        <div v-if="expandedShopIds.includes(shop.id)" class="food-grid">
          <div v-for="f in shop.foods" :key="f.id" class="food-item" @click="router.push(`/food/detail/${f.id}`)">
            <div class="fe"><img :src="f.image" class="food-img-sm" /></div>
            <div class="fi">
              <b>{{ f.name }}</b>
              <small>{{ f.category }}</small>
            </div>
            <div class="fp-col">
              <b class="fp">¥{{ f.price }}</b>
              <button class="fav-btn" :class="{ active: favIds.includes(f.id) }" @click.stop="toggleFav(f.id)">
                <SvgIcon :name="favIds.includes(f.id) ? 'heartFill' : 'heart'" size="18" />
              </button>
            </div>
          </div>
        </div>
      </section>
    </div>
    <div v-else class="empty card">
      <div class="empty-icon"><SvgIcon name="search" size="48" stroke="currentColor" /></div>
      暂时没有符合条件的美食
    </div>
  </div>
</template>

<style scoped>
.page-title { font-size: 34px; font-weight: 700; line-height: 1.25; letter-spacing: -.02em; margin: 10px 0 28px; }
@media (max-width: 820px) { .page-title { font-size: 28px; } }
.filter-row { padding: 16px; margin-bottom: 20px; }
.filter-main { display: flex; gap: 10px; flex-wrap: wrap; }
.shop-list { display: grid; gap: 16px; }
.shop-group { overflow: hidden; }
.shop-heading { display: flex; align-items: center; gap: 12px; width: 100%; padding: 16px 20px; border: 0; border-bottom: 1px solid #fce7f3; background: linear-gradient(100deg, #fff8fb, #fff); text-align: left; cursor: pointer; }
.shop-heading:hover { background: #fff5fa; }
.shop-heading.expanded { border-bottom-color: #fbcfe8; }
.shop-mark { display: grid; place-items: center; width: 40px; height: 40px; flex: none; border-radius: 13px; color: var(--pink-deep); background: #fce7f3; }
.shop-letter { font-size: 20px; font-weight: 800; line-height: 1; }
.shop-title { display: grid; gap: 3px; flex: 1; min-width: 0; }
.shop-title b { font-size: 16px; }
.shop-title small { color: var(--ink-soft); font-size: 12px; }
.shop-arrow { color: var(--pink-deep); font-size: 12px; font-weight: 700; white-space: nowrap; }
.chevron { display: inline-block; margin-left: 3px; font-size: 16px; transition: transform .2s ease; }
.shop-heading.expanded .chevron { transform: rotate(180deg); }
.food-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 0 16px; padding: 4px 16px; }
.food-item {
  display: flex; align-items: center; gap: 12px; padding: 12px 4px; cursor: pointer;
  border-bottom: 1px solid #fce7f3;
}
.fe {
  width: 60px; height: 60px; flex: none; overflow: hidden;
  border: 1px solid #fbcfe8; border-radius: 16px; background: #fff;
}
.fi { flex: 1; min-width: 0; }
.fi b { display: block; font-size: 15px; font-weight: 700; }
.fi small { color: var(--ink-soft); font-size: 12px; }
.fp-col { text-align: right; display: flex; flex-direction: column; align-items: flex-end; gap: 6px; }
.fp { color: var(--pink-deep); font-size: 18px; font-weight: 700; }
.fav-btn {
  width: 32px; height: 32px; border: 1px solid #fbcfe8; border-radius: 999px;
  background: #fff; cursor: pointer; font-size: 18px; line-height: 1;
  box-shadow: var(--shadow-sm); transition: all .15s ease-out;
}
.fav-btn:hover { transform: scale(1.05); box-shadow: var(--shadow-soft-hover); }
.fav-btn.active { background: var(--pink); color: #fff; }
@media (max-width: 720px) { .food-grid { grid-template-columns: 1fr; } .shop-heading { padding: 14px; } .food-grid { padding: 4px 14px; } }
</style>
