<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { foods } from '../../mock'
import { checkinApi } from '../../api'

const route = useRoute()
const router = useRouter()
const foodId = Number(route.params.foodId)
const food = computed(() => foods.find(f => f.id === foodId))

const photo = ref(null)
const feeling = ref('')
const submitting = ref(false)
const result = ref(null)

function onPick(e) {
  const f = e.target.files?.[0]
  if (!f) return
  const reader = new FileReader()
  reader.onload = ev => { photo.value = ev.target.result }
  reader.readAsDataURL(f)
}

async function submit() {
  if (!food.value || submitting.value) return
  submitting.value = true
  try { const r = await checkinApi.create({ foodId, image: photo.value, content: feeling.value }); result.value = { ok: true, firstTime: r.data.rewarded, earnedPoints: r.data.earnedPoints } }
  catch (e) { alert(e.message) }
  finally { submitting.value = false }
}
</script>

<template>
  <div class="page page-inner" v-if="food">

    <!-- 结果：独立视图 -->
    <div v-if="result" class="result-wrap">
      <div class="back-bar">
        <button class="back-btn" @click="router.push('/user/points')">返回积分</button>
      </div>
      <div class="card result-card">
        <div class="result-icon"><SvgIcon name="spark" size="64" stroke="#f47abd" /></div>
        <h2 class="result-title">打卡成功！</h2>
        <p class="result-info" v-if="result.firstTime">首次打卡 <b>+10 积分</b> 已到账！</p>
        <p class="result-info" v-else>你已打卡过这道美食，本次不再获得积分～</p>
        <div class="result-food">
          <div class="rf-img"><img :src="food.image" class="food-img" /></div>
          <div>
            <b>{{ food.name }}</b>
            <small>{{ food.shop }}</small>
          </div>
        </div>
        <div class="result-actions">
          <button class="btn btn-pink" @click="router.push('/user/points')">查看积分</button>
          <button class="btn btn-yellow" @click="router.push('/food/list')">继续探索</button>
          <button class="btn btn-ghost" @click="router.push('/user/center')">回个人中心</button>
        </div>
      </div>
    </div>

    <!-- 表单视图 -->
    <div v-else>
      <div class="back-bar">
        <button class="back-btn" @click="$router.back()">返回</button>
        <h1 class="page-title">打卡 · {{ food.name }}</h1>
      </div>

      <div class="checkin-grid">
        <div class="card food-brief">
          <div class="big-photo"><img :src="food.image" class="food-img" /></div>
          <div class="fb-info">
            <b>{{ food.name }}</b>
            <small>{{ food.shop }} · ¥{{ food.price }}</small>
          </div>
        </div>

        <div class="card checkin-form">
          <label class="field-label">打卡照片（选填）</label>
          <label class="uploader" for="photo">
            <template v-if="photo">
              <img :src="photo" />
              <span>点击更换</span>
            </template>
            <template v-else>
              <SvgIcon name="camera" size="32" stroke="currentColor" />
              <span>点击上传照片</span>
            </template>
          </label>
          <input id="photo" type="file" accept="image/*" style="display:none" @change="onPick" />
          <button v-if="photo" class="btn btn-ghost btn-sm" style="margin-top:8px" @click="photo = null">移除照片</button>

          <div class="field" style="margin-top:20px">
            <label class="field-label">体验感受（选填）</label>
            <textarea v-model="feeling" class="textarea" placeholder="今天吃这道菜心情如何？一句话就好 ♡"></textarea>
          </div>

          <button class="btn btn-pink btn-decor" style="margin-top:14px" :disabled="submitting" @click="submit">
            {{ submitting ? '打卡中…' : '提交打卡 +10' }}
          </button>
          <p class="tip">提示：首次打卡该美食可以获得 10 积分 ✦</p>
        </div>
      </div>
    </div>

  </div>

  <div v-if="!food" class="page empty card">
    <div class="empty-icon">😿</div>美食不存在或已下架
  </div>
</template>

<style scoped>
.checkin-grid { display: grid; grid-template-columns: 1fr 1.4fr; gap: 24px; }
.food-brief { padding: 18px; display: flex; flex-direction: column; align-items: center; gap: 12px; }
.big-photo { width: 100%; aspect-ratio: 1/1; border: 1px solid #fbcfe8; border-radius: 24px; overflow: hidden; }
.fb-info b { display: block; font-size: 18px; font-weight: 700; }
.fb-info small { color: var(--ink-soft); }

.checkin-form { padding: 24px; }
.field-label { font-weight: 700; font-size: 13px; text-transform: uppercase; letter-spacing: .04em; display: block; margin-bottom: 8px; }
.uploader {
  display: grid; place-items: center; gap: 6px;
  border: 1px dashed #fbcfe8; border-radius: 24px; background: #fff8fc;
  padding: 20px; cursor: pointer; min-height: 120px;
}
.uploader:hover { background: #fef3f8; box-shadow: var(--shadow-sm); transform: scale(1.05); }
.uploader img { max-height: 180px; border: 1px solid #fbcfe8; border-radius: 16px; box-shadow: var(--shadow-sm); }
.uploader span { font-size: 12px; color: var(--ink-soft); font-weight: 700; }
.tip { margin: 10px 0 0; color: var(--ink-soft); font-size: 12px; }
@media (max-width: 820px) { .checkin-grid { grid-template-columns: 1fr; } }

/* === 打卡成功结果页 === */
.result-wrap { max-width: 520px; margin: 0 auto; }
.result-card { text-align: center; padding: 40px 28px 32px; }
.result-icon { margin: 0 auto 14px; width: 100px; height: 100px; border: 1px solid rgba(255,255,255,.6); border-radius: 50%; background: #fff5fa; display: grid; place-items: center; box-shadow: var(--shadow-soft); }
.result-title { font-size: 28px; font-weight: 700; margin: 0 0 10px; }
.result-info { color: var(--ink-soft); margin: 0 0 20px; font-size: 15px; }
.result-info b { color: var(--pink-deep); font-weight: 700; }
.result-food {
  display: flex; align-items: center; gap: 14px; justify-content: flex-start;
  padding: 14px; border: 1px solid #fbcfe8; border-radius: 16px; background: #fff; margin: 0 0 24px;
}
.rf-img { width: 60px; height: 60px; border: 1px solid #fbcfe8; border-radius: 16px; overflow: hidden; flex: none; }
.result-food b { display: block; font-size: 16px; font-weight: 700; }
.result-food small { color: var(--ink-soft); }
.result-actions { display: flex; gap: 12px; justify-content: center; flex-wrap: wrap; }
</style>
