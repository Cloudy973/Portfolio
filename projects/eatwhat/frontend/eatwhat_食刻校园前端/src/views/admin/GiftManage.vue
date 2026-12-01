<script setup>
import { reactive, ref, onMounted } from 'vue'
import { adminApi } from '../../api'

const list = ref([])
const kw = ref('')
const showForm = ref(false)
const editing = reactive({ id: 0, name: '', color: '#f9a8d4', points: 50, stock: 10, desc: '', onSale: true })

const filtered = ref(list.value)
async function load(){try{list.value=(await adminApi.gifts()).data.map(g=>({...g,onSale:Number(g.onSale)===1,desc:g.description}));search()}catch(e){alert(e.message)}}
onMounted(load)
function search() { filtered.value = list.value.filter(g => !kw.value.trim() || g.name.includes(kw.value)) }
function openAdd() { editing.id = 0; editing.name = ''; editing.color = '#f9a8d4'; editing.points = 50; editing.stock = 10; editing.desc = ''; editing.onSale = true; showForm.value = true }
function openEdit(g) { Object.assign(editing, g); showForm.value = true }
async function save() {
  if (!editing.name.trim()) { alert('名称必填'); return }
  try{await adminApi.saveGift({id:editing.id||undefined,name:editing.name,image:editing.image||'/food-placeholder.jpg',description:editing.desc,points:editing.points,stock:editing.stock,status:editing.onSale?1:0});await load();showForm.value=false}catch(e){alert(e.message)}
}
async function del(g) {
  if (!confirm(`确认删除礼品 "${g.name}"？`)) return
  try{await adminApi.deleteGift(g.id);await load()}catch(e){alert(e.message)}
}
async function toggleSale(g) { try{await adminApi.saveGift({id:g.id,name:g.name,image:g.image,description:g.desc,points:g.points,stock:g.stock,status:g.onSale?0:1});await load()}catch(e){alert(e.message)} }
</script>

<template>
  <div>
    <span class="eyebrow">ADMIN · GIFT</span>
    <h1 class="page-title">礼品管理</h1>

    <div class="admin-toolbar">
      <input v-model="kw" class="input" placeholder="礼品名称…" style="max-width:240px" />
      <button class="btn btn-pink btn-sm" @click="search">搜索</button>
      <button class="btn btn-pink btn-decor btn-sm admin-add-button" @click="openAdd">+ 新增礼品</button>
    </div>

    <div class="table-scroll">
    <table class="bs-table">
      <thead><tr><th>ID</th><th>图片</th><th>名称</th><th>所需积分</th><th>库存</th><th>状态</th><th class="col-actions">操作</th></tr></thead>
      <tbody>
        <tr v-for="g in filtered" :key="g.id">
          <td>#{{ g.id }}</td>
          <td><span class="fe"><img :src="g.image" class="food-img-sm" /></span></td>
          <td><b>{{ g.name }}</b></td>
          <td style="color:var(--pink-deep);font-weight:700">{{ g.points }}</td>
          <td>{{ g.stock }}</td>
          <td>
            <span class="pill" :class="g.onSale ? 'pill-mint' : 'pill-yellow'">{{ g.onSale ? '上架' : '下架' }}</span>
          </td>
          <td class="col-actions">
            <div class="row-actions">
              <button class="btn btn-yellow btn-sm" @click="openEdit(g)">编辑</button>
              <button class="btn btn-ghost btn-sm" @click="toggleSale(g)">{{ g.onSale ? '下架' : '上架' }}</button>
              <button class="btn btn-danger btn-sm" @click="del(g)">删除</button>
            </div>
          </td>
        </tr>
      </tbody>
    </table>
    </div>
    <div v-if="!filtered.length" class="empty card">没有数据</div>

    <div class="modal-backdrop" v-if="showForm" @click.self="showForm = false">
      <div class="modal animate-pop" style="text-align:left;min-width:420px">
        <h3 style="text-align:center;margin-bottom:14px">{{ editing.id ? '编辑礼品' : '新增礼品' }}</h3>
        <div class="form-grid">
          <div class="field"><label>名称</label><input v-model="editing.name" class="input" /></div>
          <div class="field"><label>所需积分</label><input v-model.number="editing.points" type="number" min="1" class="input" /></div>
          <div class="field"><label>库存</label><input v-model.number="editing.stock" type="number" min="0" class="input" /></div>
          <div class="field" style="grid-column:1/-1"><label>介绍</label><textarea v-model="editing.desc" class="textarea" /></div>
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
.form-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 0 14px; }
@media (max-width: 720px) {
  .form-grid { grid-template-columns: 1fr; }
  .admin-toolbar > .admin-add-button { flex: 0 0 50%; width: 50%; height: 48px; margin-left: 0; padding-top: 0; padding-bottom: 0; }
}
</style>
