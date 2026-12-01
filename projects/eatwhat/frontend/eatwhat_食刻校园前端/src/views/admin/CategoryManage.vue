<script setup>
import { reactive, ref, onMounted } from 'vue'
import { adminApi } from '../../api'
const list = ref([])
const showForm = ref(false)
const editing = reactive({ id: 0, name: '' })
async function load(){try{list.value=(await adminApi.categories()).data}catch(e){alert(e.message)}}
onMounted(load)

function openAdd() { editing.id = 0; editing.name = ''; showForm.value = true }
function openEdit(c) { editing.id = c.id; editing.name = c.name; showForm.value = true }
async function save() {
  if (!editing.name.trim()) { alert('分类名称必填'); return }
  try{await adminApi.saveCategory({...editing});await load();showForm.value=false}catch(e){alert(e.message)}
}
async function del(c) {
  if (!confirm(`确认删除分类 "${c.name}"？`)) return
  try{await adminApi.deleteCategory(c.id);await load()}catch(e){alert(e.message)}
}
</script>

<template>
  <div>
    <span class="eyebrow">ADMIN · CATEGORY</span>
    <h1 class="page-title">分类管理</h1>

    <div class="category-toolbar"><button class="btn btn-pink btn-decor btn-sm admin-add-button" @click="openAdd">+ 新增分类</button></div>

    <div class="table-scroll">
    <table class="bs-table">
      <thead><tr><th>ID</th><th>分类名称</th><th class="col-actions">操作</th></tr></thead>
      <tbody>
        <tr v-for="c in list" :key="c.id">
          <td>#{{ c.id }}</td>
          <td><b>{{ c.name }}</b></td>
          <td class="col-actions">
            <div class="row-actions">
              <button class="btn btn-yellow btn-sm" @click="openEdit(c)">编辑</button>
              <button class="btn btn-danger btn-sm" @click="del(c)">删除</button>
            </div>
          </td>
        </tr>
      </tbody>
    </table>
    </div>

    <div class="modal-backdrop" v-if="showForm" @click.self="showForm = false">
      <div class="modal animate-pop" style="text-align:left;min-width:300px">
        <h3 style="text-align:center;margin-bottom:14px">{{ editing.id ? '编辑分类' : '新增分类' }}</h3>
        <div class="field"><label>分类名称</label><input v-model="editing.name" class="input" /></div>
        <div class="modal-actions"><button class="btn btn-pink" @click="save">保存</button><button class="btn btn-ghost" @click="showForm = false">取消</button></div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.category-toolbar { margin-bottom: 16px; }
@media (max-width: 720px) {
  .category-toolbar .admin-add-button { width: 50%; height: 48px; padding-top: 0; padding-bottom: 0; }
}
</style>
