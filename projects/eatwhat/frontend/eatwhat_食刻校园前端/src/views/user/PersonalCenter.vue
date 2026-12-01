<script setup>
import { ref, reactive, onMounted } from 'vue'
import { checkinApi, giftApi, userApi } from '../../api'
import { useRouter } from 'vue-router'
const router = useRouter()
const currentUser=ref({nickname:'',avatar:'',bio:'',totalPoints:0,availablePoints:0,rank:0}),checkinRecords=ref([]),exchangeRecords=ref([])
const profileOpen=ref(false), checkinOpen=ref(false), profilePhotoInput=ref(null), checkinPhotoInput=ref(null), profile=reactive({username:'',avatar:''}), editingCheckin=reactive({id:null,image:'',content:''})
async function load(){try{const [u,c,e]=await Promise.all([userApi.me(),checkinApi.mine(),giftApi.mine()]);currentUser.value={nickname:u.data.username,avatar:u.data.avatar||'',bio:u.data.bio||'',totalPoints:u.data.total_points,availablePoints:u.data.available_points,rank:u.data.rank};checkinRecords.value=c.data.map(x=>({...x,food:{name:x.food,image:x.foodImage,color:'#fce7f3'},time:x.create_time,feeling:x.content||''}));exchangeRecords.value=e.data.map(x=>({...x,gift:{name:x.name,image:x.image,color:'#fce7f3'},time:x.create_time}))}catch(e){alert(e.message)}}
onMounted(load)
function openProfile(){profile.username=currentUser.value.nickname;profile.avatar=currentUser.value.avatar;profileOpen.value=true}
function pickImage(e,target){const file=e.target.files?.[0];if(!file)return;if(file.size>3*1024*1024){alert('图片请控制在3MB以内');e.target.value='';return}const reader=new FileReader();reader.onload=ev=>{target.avatar!==undefined?target.avatar=ev.target.result:target.image=ev.target.result};reader.readAsDataURL(file)}
async function saveProfile(){try{const r=await userApi.updateProfile(profile);currentUser.value.nickname=r.data.username;currentUser.value.avatar=r.data.avatar||'';const stored=JSON.parse(localStorage.getItem('campusUser')||'{}');localStorage.setItem('campusUser',JSON.stringify({...stored,username:r.data.username,avatar:r.data.avatar}));window.dispatchEvent(new Event('campus-profile-updated'));profileOpen.value=false}catch(e){alert(e.message)}}
function openCheckin(c){editingCheckin.id=c.id;editingCheckin.image=c.image||'';editingCheckin.content=c.feeling||'';checkinOpen.value=true}
async function saveCheckin(){try{await checkinApi.update(editingCheckin.id,{image:editingCheckin.image,content:editingCheckin.content});await load();checkinOpen.value=false}catch(e){alert(e.message)}}
async function deleteCheckin(c){if(!confirm('确定删除这条打卡记录吗？已获得的积分不会收回。'))return;try{await checkinApi.remove(c.id);checkinRecords.value=checkinRecords.value.filter(x=>x.id!==c.id)}catch(e){alert(e.message)}}

function logout() {
  if (confirm('确认退出登录吗？')) { localStorage.removeItem('campusUser'); router.push('/login') }
}
</script>

<template>
  <div class="page page-inner">
    <h1 class="page-title">个人中心</h1>

    <div class="card user-head">
      <div class="avatar"><img :src="currentUser.avatar || '/food-placeholder.jpg'" class="avatar-img" /></div>
      <div class="user-info">
        <h2>{{ currentUser.nickname }}</h2>
        <p>{{ currentUser.bio }}</p>
        <button class="btn btn-ghost btn-sm" style="margin-top:8px" @click="openProfile">修改头像和用户名</button>
      </div>
      <div class="user-stats">
        <div class="stat"><b>{{ currentUser.totalPoints }}</b><small>累计积分</small></div>
        <div class="stat"><b>{{ currentUser.availablePoints }}</b><small>可用积分</small></div>
        <div class="stat"><b>#{{ currentUser.rank }}</b><small>排行榜</small></div>
      </div>
    </div>

    <div class="func-grid">
      <router-link class="card func-card" to="/user/favorite"><SvgIcon name="heart" size="20" stroke="currentColor" />我的收藏</router-link>
      <router-link class="card func-card" to="/user/points-record"><SvgIcon name="scroll" size="20" stroke="currentColor" />积分记录</router-link>
      <router-link class="card func-card" to="/user/exchange-record"><SvgIcon name="box" size="20" stroke="currentColor" />兑换记录</router-link>
      <router-link class="card func-card" to="/ranking?from=center"><SvgIcon name="trophy" size="20" stroke="currentColor" />积分排行榜</router-link>
      <router-link class="card func-card" to="/gift/list?from=center"><SvgIcon name="gift" size="20" stroke="currentColor" />积分商城</router-link>
      <button class="card func-card danger" @click="logout"><SvgIcon name="door" size="20" stroke="currentColor" />退出登录</button>
    </div>

    <h2 style="margin:26px 0 14px;font-size:18px;font-weight:700">最近打卡</h2>
    <div v-if="checkinRecords.length" class="ck-list">
      <div v-for="c in checkinRecords" :key="c.id" class="card ck-item">
        <div class="ce" :style="{ background: c.food.color }">
          <img :src="c.image || c.food.image || '/food-placeholder.jpg'" class="food-img" />
        </div>
        <div>
          <b>{{ c.food.name }}</b>
          <small>{{ c.time }}</small>
          <p>{{ c.feeling }}</p>
        </div>
        <div class="ck-actions"><button class="btn btn-yellow btn-sm" @click="openCheckin(c)">编辑</button><button class="btn btn-danger btn-sm" @click="deleteCheckin(c)">删除</button></div>
      </div>
    </div>
    <div v-else class="empty card">还没有打卡记录</div>

    <div v-if="profileOpen" class="modal-backdrop" @click.self="profileOpen=false"><div class="modal animate-pop profile-modal"><h3>修改个人资料</h3><label class="field-label">头像（选填）</label><div class="profile-avatar"><img :src="profile.avatar || '/food-placeholder.jpg'" /><button class="btn btn-ghost btn-sm" @click="profilePhotoInput?.click()">选择图片</button></div><input ref="profilePhotoInput" type="file" accept="image/*" hidden @change="pickImage($event,profile)"/><div class="field"><label>用户名</label><input v-model="profile.username" class="input" maxlength="50" /></div><div class="modal-actions"><button class="btn btn-pink" @click="saveProfile">保存</button><button class="btn btn-ghost" @click="profileOpen=false">取消</button></div></div></div>
    <div v-if="checkinOpen" class="modal-backdrop" @click.self="checkinOpen=false"><div class="modal animate-pop profile-modal"><h3>管理打卡记录</h3><label class="field-label">打卡照片（选填）</label><div class="profile-avatar"><img :src="editingCheckin.image || '/food-placeholder.jpg'"/><button class="btn btn-ghost btn-sm" @click="checkinPhotoInput?.click()">更换照片</button></div><input ref="checkinPhotoInput" type="file" accept="image/*" hidden @change="pickImage($event,editingCheckin)"/><div class="field"><label>体验感受</label><textarea v-model="editingCheckin.content" class="textarea" maxlength="500" /></div><div class="modal-actions"><button class="btn btn-pink" @click="saveCheckin">保存</button><button class="btn btn-ghost" @click="checkinOpen=false">取消</button></div></div></div>

    <h2 style="margin:26px 0 14px;font-size:18px;font-weight:700">最近兑换</h2>
    <div v-if="exchangeRecords.length" class="ck-list">
      <div v-for="r in exchangeRecords" :key="r.id" class="card ck-item">
        <div class="ce" :style="{ background: r.gift.color }">
          <img :src="r.gift.image" class="food-img" />
        </div>
        <div>
          <b>{{ r.gift.name }}</b>
          <small>{{ r.time }}</small>
          <p>{{ r.status ? '已领取' : '待领取' }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.page-title {
  margin: 10px 0 28px;
  font-size: 34px;
  font-weight: 700;
  line-height: 1.25;
  letter-spacing: -.02em;
}
@media (max-width: 820px) { .page-title { font-size: 28px; } }

.user-head { display: flex; align-items: center; gap: 22px; padding: 24px; margin-bottom: 22px; }
.avatar { width: 80px; height: 80px; border: 1px solid rgba(255,255,255,.6); border-radius: 50%; background: #fff; box-shadow: var(--shadow-md); overflow: hidden; flex: none; }
.avatar-img { width: 100%; height: 100%; object-fit: cover; display: block; }
.user-info h2 { margin: 4px 0 6px; font-size: 22px; font-weight: 700; }
.user-info p { margin: 0; color: var(--ink-soft); }
.user-stats { display: flex; gap: 18px; margin-left: auto; flex-wrap: wrap; }
.stat { text-align: center; min-width: 72px; }
.stat b { display: block; font-size: 22px; font-weight: 700; color: var(--pink-deep); }
.stat small { color: var(--ink-soft); font-size: 11px; }

.func-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 14px; }
.func-card {
  display: flex; align-items: center; gap: 12px; padding: 16px;
  text-decoration: none; color: inherit; font-weight: 700; font-size: 14px;
  background: #fff; border: 1px solid #fbcfe8; box-shadow: var(--shadow-sm);
  cursor: pointer; transition: all .15s;
}
.func-card:hover { transform: scale(1.05); box-shadow: var(--shadow-md); }
.func-card svg { width: 40px; height: 40px; padding: 9px; border: 1px solid #fbcfe8; border-radius: 16px; background: var(--butter); flex: none; box-shadow: var(--shadow-sm); }
.func-card.danger { background: #fecaca; color: var(--ink); border-color: #fbcfe8; }

.ck-list { display: flex; flex-direction: column; gap: 12px; }
.ck-item { display: flex; gap: 14px; padding: 14px; align-items: center; }
.ce { width: 56px; height: 56px; border: 1px solid #fbcfe8; border-radius: 16px; overflow: hidden; flex: none; }
.ck-item b { display: block; font-size: 15px; font-weight: 700; }
.ck-item small { color: var(--ink-soft); font-size: 12px; }
.ck-item p { margin: 6px 0 0; font-size: 13px; color: var(--ink); }
.profile-modal { text-align:left; min-width:min(360px,90vw); }
.profile-modal h3 { text-align:center; margin:0 0 18px; }
.profile-avatar { display:flex; align-items:center; gap:12px; margin:10px 0 18px; }
.profile-avatar img { width:72px; height:72px; object-fit:cover; border-radius:50%; border:1px solid #fbcfe8; }
.ck-actions { display:flex; gap:8px; margin-left:auto; }

@media (max-width: 720px) {
  .user-head { flex-wrap: wrap; }
  .user-stats { margin-left: 0; width: 100%; }
  .func-grid { grid-template-columns: repeat(2, 1fr); }
}
@media (max-width: 480px) { .func-grid { grid-template-columns: 1fr; } }
</style>
