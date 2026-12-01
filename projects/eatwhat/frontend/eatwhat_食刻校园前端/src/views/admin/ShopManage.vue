<script setup>
import { reactive, ref, onMounted } from 'vue'
import { adminApi } from '../../api'

const list = ref([])
const kw = ref('')
const showForm = ref(false)
const editing = reactive({ id: 0, name: '', address: '' })

const filtered = ref(list.value)
async function load(){try{const r=await adminApi.shops();list.value=r.data;search()}catch(e){alert(e.message)}}
onMounted(load)

function search() {
  filtered.value = list.value.filter(s => !kw.value.trim() || s.name.includes(kw.value))
}
function openAdd() { editing.id = 0; editing.name = ''; editing.address = ''; showForm.value = true }
function openEdit(s) { editing.id = s.id; editing.name = s.name; editing.address = s.address; showForm.value = true }
async function save() {
  if (!editing.name.trim() || !editing.address.trim()) { alert('名称和地址不能为空'); return }
  try{await adminApi.saveShop({...editing});await load();showForm.value=false}catch(e){alert(e.message)}
}
async function del(s) {
  if (!confirm(`确认删除店铺 "${s.name}"？`)) return
  try{await adminApi.deleteShop(s.id);await load()}catch(e){alert(e.message)}
}
</script>

<template>
  <div>
    <span class="eyebrow">ADMIN · SHOP</span>
    <h1 class="page-title">店铺管理</h1>

    <div class="admin-toolbar">
      <div style="display:flex;gap:10px;flex:1">
        <input v-model="kw" class="input" placeholder="按店铺名称搜索…" style="max-width:280px" />
        <button class="btn btn-pink btn-sm" @click="search">搜索</button>
      </div>
      <button class="btn btn-pink btn-decor btn-sm add-shop-button" @click="openAdd">+ 新增店铺</button>
    </div>

    <div class="table-scroll">
    <table class="bs-table">
      <thead>
        <tr><th>ID</th><th>店铺名称</th><th>地址</th><th>状态</th><th class="col-actions">操作</th></tr>
      </thead>
      <tbody>
        <tr v-for="s in filtered" :key="s.id">
          <td>#{{ s.id }}</td>
          <td><b>{{ s.name }}</b></td>
          <td>{{ s.address }}</td>
          <td>
            <span class="pill" :class="s.status ? 'pill-mint' : 'pill-yellow'">{{ s.status ? '营业中' : '已关闭' }}</span>
          </td>
          <td class="col-actions">
            <div class="row-actions">
              <button class="btn btn-yellow btn-sm" @click="openEdit(s)">编辑</button>
              <button class="btn btn-danger btn-sm" @click="del(s)">删除</button>
            </div>
          </td>
        </tr>
      </tbody>
    </table>
    </div>
    <div v-if="!filtered.length" class="empty card">没有数据</div>

    <!-- 表单弹窗 -->
    <div class="modal-backdrop" v-if="showForm" @click.self="showForm = false">
      <div class="modal animate-pop" style="text-align:left;min-width:360px">
        <h3 style="text-align:center;margin-bottom:18px">{{ editing.id ? '编辑店铺' : '新增店铺' }}</h3>
        <div class="field"><label>店铺名称</label><input v-model="editing.name" class="input" /></div>
        <div class="field"><label>店铺地址</label><input v-model="editing.address" class="input" /></div>
        <div class="modal-actions">
          <button class="btn btn-pink" @click="save">保存</button>
          <button class="btn btn-ghost" @click="showForm = false">取消</button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.admin-toolbar { display: flex; align-items: center; gap: 10px; margin-bottom: 16px; flex-wrap: wrap; }
.table-scroll { width: 100%; overflow-x: auto; border-radius: 20px; -webkit-overflow-scrolling: touch; }
.table-scroll .bs-table { min-width: 680px; }
.table-scroll .bs-table .col-actions { min-width: 0; }
@media (max-width: 720px) {
  .admin-toolbar { align-items: stretch; }
  .admin-toolbar > div { flex: 1 1 100% !important; min-width: 100%; }
  .admin-toolbar > .add-shop-button { flex: 0 0 50%; width: 50%; height: 48px; padding-top: 0; padding-bottom: 0; }
}
</style>
