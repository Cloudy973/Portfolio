<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { giftApi, userApi } from '../../api'

const route = useRoute()
const router = useRouter()
const id = Number(route.params.id)
const gift = ref(null), currentUser=ref({availablePoints:0})
onMounted(async()=>{try{const [g,u]=await Promise.all([giftApi.list(),userApi.me()]);gift.value=g.data.find(x=>Number(x.id)===id);if(gift.value)gift.value={...gift.value,name:gift.value.name,desc:gift.value.description,onSale:Number(gift.value.onSale)===1};currentUser.value={availablePoints:u.data.available_points}}catch(e){errMsg.value=e.message}})

const showConfirm = ref(false)
const showSuccess = ref(false)
const errMsg = ref('')

function exchange() {
  errMsg.value = ''
  if (currentUser.availablePoints < gift.value.points) errMsg.value = '可用积分不足'
  else if (gift.value.stock <= 0) errMsg.value = '礼品库存不足'
  if (errMsg.value) return
  showConfirm.value = true
}
async function confirmOk() {
  showConfirm.value = false
  try { await giftApi.exchange(gift.value.id); const u=await userApi.me();currentUser.value.availablePoints=u.data.available_points;showSuccess.value=true }
  catch(e) { errMsg.value=e.message }
}
function done() { showSuccess.value = false; router.push('/gift/list') }
</script>

<template>
  <div class="page page-inner" v-if="gift">
    <div class="back-bar">
      <button class="back-btn" @click="$router.back()">返回</button>
      <h1 class="page-title">{{ gift.name }}</h1>
    </div>

    <div class="detail-grid">
      <div class="card detail-left" :style="{ background: gift.color }">
        <img :src="gift.image" class="big-img" />
      </div>

      <div class="card detail-right">
        <dl class="info-list">
          <div><dt>兑换所需</dt><dd class="pts">{{ gift.points }} 积分</dd></div>
          <div><dt>剩余库存</dt><dd>{{ gift.stock }} 件</dd></div>
          <div><dt>当前可用</dt><dd>{{ currentUser.availablePoints }} 积分</dd></div>
        </dl>

        <div class="action-row">
          <button class="btn btn-pink btn-decor" :disabled="!gift.onSale || currentUser.availablePoints < gift.points" @click="exchange">立即兑换</button>
          <router-link class="btn btn-ghost" to="/gift/list">返回商城</router-link>
        </div>
        <p v-if="!gift.onSale" class="err-hint">该礼品已下架</p>
        <p v-else-if="currentUser.availablePoints < gift.points" class="err-hint">积分还差 {{ gift.points - currentUser.availablePoints }}，先去打卡吧 ♡</p>
      </div>
    </div>

    <div class="modal-backdrop" v-if="showConfirm" @click.self="showConfirm = false">
      <div class="modal animate-pop" style="text-align:left;min-width:360px">
        <h3 style="text-align:center;margin-bottom:18px">确认兑换？</h3>
        <p style="margin:0 0 6px">礼品：<b>{{ gift.name }}</b></p>
        <p style="margin:0 0 6px">消耗积分：<b style="color:var(--pink-deep)">{{ gift.points }}</b></p>
        <p style="margin:0 0 16px">兑换后剩余：{{ currentUser.availablePoints - gift.points }} 积分</p>
        <div class="modal-actions"><button class="btn btn-pink" @click="confirmOk">确认兑换</button><button class="btn btn-ghost" @click="showConfirm = false">取消</button></div>
      </div>
    </div>

    <div class="modal-backdrop" v-if="showSuccess" @click.self="done">
      <div class="modal animate-pop">
        <span style="font-size:56px"><SvgIcon name="spark" size="56" stroke="currentColor" /></span>
        <h3>兑换成功！</h3>
        <p style="line-height:1.6">
          恭喜你成功兑换校园文创礼品！<br>
          具体领取地点请联系：<br>
          <b style="color:var(--pink-deep);font-size:18px">175XXXX3637</b>
        </p>
        <div class="modal-actions"><button class="btn btn-pink" @click="done">知道了</button></div>
      </div>
    </div>
  </div>
  <div v-else class="page empty card">礼品不存在</div>
</template>

<style scoped>
.detail-grid { display: grid; grid-template-columns: 1fr 1.2fr; gap: 24px; }
.detail-left { padding: 0; overflow: hidden; }
.big-img { width: 100%; height: 100%; object-fit: cover; display: block; min-height: 300px; }
.detail-right { padding: 28px; }
.info-list { margin: 0 0 22px; }
.info-list div { display: flex; padding: 10px 0; border-bottom: 1px dashed #fbcfe8; }
.info-list dt { width: 90px; font-weight: 700; font-size: 13px; text-transform: uppercase; letter-spacing: .04em; color: var(--ink-soft); }
.info-list dd { margin: 0; font-weight: 700; }
.info-list dd.pts { color: var(--pink-deep); font-size: 20px; font-weight: 700; }
.action-row { display: flex; gap: 12px; flex-wrap: wrap; }
.err-hint { margin: 10px 0 0; font-size: 12px; color: var(--danger); font-weight: 700; }
@media (max-width: 820px) { .detail-grid { grid-template-columns: 1fr; } }
</style>
