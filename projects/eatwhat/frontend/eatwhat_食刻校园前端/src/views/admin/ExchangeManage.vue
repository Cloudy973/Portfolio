<script setup>
import { ref, onMounted } from 'vue'
import { adminApi } from '../../api'

const list = ref([])
const userKw = ref(''); const giftKw = ref(''); const status = ref(-1)

const filtered = ref(list.value)
async function load(){try{list.value=(await adminApi.exchanges()).data.map(e=>({...e,gift:{name:e.giftName},status:Number(e.status)}));search()}catch(e){alert(e.message)}}
onMounted(load)
function search() {
  filtered.value = list.value.filter(e =>
    (!userKw.value.trim() || e.username.includes(userKw.value))
    && (!giftKw.value.trim() || e.gift.name.includes(giftKw.value))
    && (status.value === -1 || e.status === status.value)
  )
}
async function confirm领取(e) {
  if (!confirm(`确认 ${e.username} 已领取 "${e.gift.name}"？`)) return
  try{await adminApi.receive(e.id);await load()}catch(err){alert(err.message)}
}
</script>

<template>
  <div>
    <span class="eyebrow">ADMIN · EXCHANGE</span>
    <h1 class="page-title">兑换管理</h1>

    <div class="admin-toolbar">
      <input v-model="userKw" class="input" placeholder="用户名…" style="max-width:160px" />
      <input v-model="giftKw" class="input" placeholder="礼品名…" style="max-width:160px" />
      <select v-model="status" class="select" style="max-width:120px">
        <option :value="-1">全部状态</option>
        <option :value="0">待领取</option>
        <option :value="1">已领取</option>
      </select>
      <button class="btn btn-pink btn-sm" @click="search">搜索</button>
    </div>

    <div class="table-scroll">
    <table class="bs-table">
      <thead><tr><th>ID</th><th>用户</th><th>礼品</th><th>消耗积分</th><th>时间</th><th>状态</th><th class="col-actions">操作</th></tr></thead>
      <tbody>
        <tr v-for="e in filtered" :key="e.id">
          <td>#{{ e.id }}</td>
          <td>{{ e.username }}</td>
          <td>{{ e.gift.name }}</td>
          <td style="color:var(--pink-deep);font-weight:700">-{{ e.cost }}</td>
          <td>{{ e.time }}</td>
          <td>
            <span class="pill" :class="e.status ? 'pill-mint' : 'pill-yellow'">{{ e.status ? '已领取' : '待领取' }}</span>
          </td>
          <td class="col-actions">
            <div class="row-actions">
              <button v-if="!e.status" class="btn btn-yellow btn-sm" @click="confirm领取(e)">确认领取</button>
              <span v-else style="color:var(--ink-soft);font-size:12px">—</span>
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
.admin-toolbar { display: flex; align-items: center; gap: 10px; margin-bottom: 16px; flex-wrap: wrap; }
</style>
