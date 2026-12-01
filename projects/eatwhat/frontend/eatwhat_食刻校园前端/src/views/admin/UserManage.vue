<script setup>
import { ref, onMounted } from 'vue'
import { adminApi } from '../../api'

const list = ref([])
const kw = ref('')

const filtered = ref(list.value)
async function load(){try{list.value=(await adminApi.users()).data;filtered.value=list.value}catch(e){alert(e.message)}}
onMounted(load)
function search() { filtered.value = list.value.filter(u => !kw.value.trim() || u.username.includes(kw.value)) }
async function toggleStatus(u) { try{await adminApi.setUserStatus(u.id,u.status?0:1);await load()}catch(e){alert(e.message)} }
</script>

<template>
  <div>
    <span class="eyebrow">ADMIN · USER</span>
    <h1 class="page-title">用户管理</h1>

    <div class="admin-toolbar">
      <input v-model="kw" class="input" placeholder="按用户名搜索…" style="max-width:280px" />
      <button class="btn btn-pink btn-sm" @click="search">搜索</button>
    </div>

    <div class="table-scroll">
    <table class="bs-table">
      <thead><tr><th>ID</th><th>头像</th><th>用户名</th><th>注册时间</th><th>累计积分</th><th>可用积分</th><th>状态</th><th class="col-actions">操作</th></tr></thead>
      <tbody>
        <tr v-for="u in filtered" :key="u.id">
          <td>#{{ u.id }}</td>
          <td><img :src="u.avatar || '/food-placeholder.jpg'" class="user-avatar-cell" :alt="`${u.username}头像`" /></td>
          <td><b>{{ u.username }}</b></td>
          <td>{{ u.regTime }}</td>
          <td>{{ u.totalPoints }}</td>
          <td>{{ u.availablePoints }}</td>
          <td>
            <span class="pill" :class="u.status ? 'pill-mint' : 'pill-yellow'">{{ u.status ? '正常' : '已禁用' }}</span>
          </td>
          <td class="col-actions">
            <div class="row-actions">
              <button class="btn btn-yellow btn-sm" @click="toggleStatus(u)">{{ u.status ? '禁用' : '启用' }}</button>
            </div>
          </td>
        </tr>
      </tbody>
    </table>
    </div>
    <div v-if="!filtered.length" class="empty card">没有数据</div>
  </div>
</template>

<style scoped>
.admin-toolbar { display: flex; align-items: center; gap: 10px; margin-bottom: 16px; }
.user-avatar-cell { width: 38px; height: 38px; border-radius: 50%; object-fit: cover; border: 1px solid #fbcfe8; }
</style>
