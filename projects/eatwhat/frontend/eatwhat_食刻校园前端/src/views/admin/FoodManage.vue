<script setup>
import { reactive, ref, onMounted } from 'vue'
import { adminApi } from '../../api'

const list = ref([]), shops=ref([]), categories=ref([])
const kw = ref(''); const cat = ref('全部'); const shopId = ref(0)
const showForm = ref(false)
const editing = reactive({ id: 0, name: '', color: '#fde68a', category: '面食', price: 10, shopId: 0, onSale: true })

const filtered = ref(list.value)
async function load(){try{const [f,s,c]=await Promise.all([adminApi.foods(),adminApi.shops(),adminApi.categories()]);list.value=f.data.map(x=>({...x,onSale:Number(x.onSale)===1}));shops.value=s.data;categories.value=c.data.map(x=>x.name);search()}catch(e){alert(e.message)}}
onMounted(load)

function search() {
  filtered.value = list.value.filter(f =>
    (!kw.value.trim() || f.name.includes(kw.value))
    && (cat.value === '全部' || f.category === cat.value)
    && (!shopId.value || f.shopId === shopId.value)
  )
}
function openAdd() { editing.id = 0; editing.name = ''; editing.color = '#fde68a'; editing.category = '面食'; editing.price = 10; editing.shopId = shops.value[0]?.id ?? 0; editing.onSale = true; showForm.value = true }
function openEdit(f) { Object.assign(editing, f); showForm.value = true }
async function save() {
  if (!editing.name.trim()) { alert('名称必填'); return }
  try{const cat=list.value.find(f=>f.category===editing.category)?.categoryId;const categoryId=cat??(await adminApi.categories()).data.find(c=>c.name===editing.category)?.id;await adminApi.saveFood({id:editing.id||undefined,name:editing.name,image:editing.image||'/food-placeholder.jpg',price:editing.price,status:editing.onSale?1:0,categoryId,shopId:editing.shopId});await load();showForm.value=false}catch(e){alert(e.message)}
}
async function del(f) {
  if (!confirm(`确认删除 "${f.name}"？`)) return
  try{await adminApi.deleteFood(f.id);await load()}catch(e){alert(e.message)}
}
async function toggleSale(f) { try{await adminApi.saveFood({...f,status:f.onSale?0:1,onSale:undefined});await load()}catch(e){alert(e.message)} }
</script>

<template>
  <div>
    <span class="eyebrow">ADMIN · FOOD</span>
    <h1 class="page-title">美食管理</h1>

    <div class="admin-toolbar">
      <input v-model="kw" class="input" placeholder="美食名称…" style="max-width:180px" />
      <select v-model="cat" class="select" style="max-width:120px">
        <option v-for="c in categories" :key="c">{{ c }}</option>
      </select>
      <select v-model="shopId" class="select" style="max-width:140px">
        <option :value="0">全部店铺</option>
        <option v-for="s in shops" :key="s.id" :value="s.id">{{ s.name }}</option>
      </select>
      <button class="btn btn-pink btn-sm" @click="search">搜索</button>
      <button class="btn btn-pink btn-decor btn-sm admin-add-button" @click="openAdd">+ 新增美食</button>
    </div>

    <div class="table-scroll">
    <table class="bs-table">
      <thead>
        <tr><th>ID</th><th>图片</th><th>名称</th><th>分类</th><th>价格</th><th>店铺</th><th>状态</th><th class="col-actions">操作</th></tr>
      </thead>
      <tbody>
        <tr v-for="f in filtered" :key="f.id">
          <td>#{{ f.id }}</td>
          <td><span class="fe"><img :src="f.image" class="food-img-sm" /></span></td>
          <td class="food-name"><b>{{ f.name }}</b></td>
          <td>{{ f.category }}</td>
          <td>¥{{ f.price }}</td>
          <td class="food-shop">{{ f.shop }}</td>
          <td>
            <span class="pill" :class="f.onSale ? 'pill-mint' : 'pill-yellow'">{{ f.onSale ? '上架' : '下架' }}</span>
          </td>
          <td class="col-actions">
            <div class="row-actions">
              <button class="btn btn-yellow btn-sm" @click="openEdit(f)">编辑</button>
              <button class="btn btn-ghost btn-sm" @click="toggleSale(f)">{{ f.onSale ? '下架' : '上架' }}</button>
              <button class="btn btn-danger btn-sm" @click="del(f)">删除</button>
            </div>
          </td>
        </tr>
      </tbody>
    </table>
    </div>
    <div v-if="!filtered.length" class="empty card">没有数据</div>

    <div class="modal-backdrop" v-if="showForm" @click.self="showForm = false">
      <div class="modal animate-pop" style="text-align:left;min-width:420px">
        <h3 style="text-align:center;margin-bottom:18px">{{ editing.id ? '编辑美食' : '新增美食' }}</h3>
        <div class="form-grid">
          <div class="field"><label>名称</label><input v-model="editing.name" class="input" /></div>
          <div class="field"><label>分类</label><select v-model="editing.category" class="select"><option v-for="c in categories" :key="c">{{ c }}</option></select></div>
          <div class="field"><label>价格</label><input v-model.number="editing.price" type="number" min="0" class="input" /></div>
          <div class="field"><label>店铺</label><select v-model.number="editing.shopId" class="select"><option v-for="s in shops" :key="s.id" :value="s.id">{{ s.name }}</option></select></div>
          <div class="field"><label style="display:flex;gap:6px;align-items:center"><input v-model="editing.onSale" type="checkbox" />上架状态</label></div>
        </div>
        <div class="modal-actions"><button class="btn btn-pink" @click="save">保存</button><button class="btn btn-ghost" @click="showForm = false">取消</button></div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.admin-toolbar { display: flex; align-items: center; gap: 10px; margin-bottom: 16px; flex-wrap: wrap; }
.fe { display: inline-grid; place-items: center; width: 36px; height: 36px; border: 1px solid #fbcfe8; border-radius: 16px; font-size: 18px; }
.table-scroll { width: 100%; overflow-x: auto; border-radius: 20px; -webkit-overflow-scrolling: touch; }
.table-scroll .bs-table { min-width: 860px; }
.food-name { min-width: 150px; }
.food-shop { min-width: 150px; }
.form-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 0 14px; }
@media (max-width: 720px) {
  .form-grid { grid-template-columns: 1fr; }
  .admin-toolbar > .admin-add-button { flex: 0 0 50% !important; width: 50% !important; max-width: 50% !important; height: 48px; margin-left: 0; padding-top: 0; padding-bottom: 0; }
}
</style>
