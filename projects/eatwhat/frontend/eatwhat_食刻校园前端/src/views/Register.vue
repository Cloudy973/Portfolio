<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { authApi } from '../api'
const router = useRouter()
const form = reactive({ username: '', password: '', confirm: '' })
const err = reactive({ username: '', password: '', confirm: '' })
async function submit() {
  err.username = !form.username.trim() ? '用户名不能为空' : ''
  err.password = form.password.length < 6 ? '密码至少 6 位' : ''
  err.confirm = form.password !== form.confirm ? '两次密码不一致' : ''
  if (err.username || err.password || err.confirm) return
  try { await authApi.register({ username: form.username.trim(), password: form.password }); alert('注册成功！即将跳转登录页'); router.push('/login') }
  catch (e) { err.username = e.message }
}
</script>

<template>
  <div class="auth-page">
    <div class="auth-card card card-yellow animate-pop">
      <div class="auth-logo" style="background:var(--butter);color:var(--ink)">食</div>
      <span class="eyebrow">CAMPUS BITES · 新同学好</span>
      <h1 class="auth-title">注册食来运转</h1>
      <p class="auth-sub">开启你的校园美食打卡之旅 <SvgIcon name="bowl" size="18" stroke="currentColor" /></p>

      <div class="field">
        <label>用户名</label>
        <input v-model="form.username" class="input" placeholder="给自己取个昵称" />
        <div v-if="err.username" class="auth-err">{{ err.username }}</div>
      </div>
      <div class="field">
        <label>密码</label>
        <input v-model="form.password" class="input" type="password" placeholder="至少 6 位" />
        <div v-if="err.password" class="auth-err">{{ err.password }}</div>
      </div>
      <div class="field">
        <label>确认密码</label>
        <input v-model="form.confirm" class="input" type="password" placeholder="再输入一次密码" @keyup.enter="submit" />
        <div v-if="err.confirm" class="auth-err">{{ err.confirm }}</div>
      </div>

      <button class="btn btn-yellow btn-decor auth-btn" @click="submit">注 册</button>

      <p class="auth-foot">已有账号？<router-link to="/login">返回登录</router-link></p>
    </div>
  </div>
</template>

<style scoped>
.auth-page { min-height: 100vh; display: grid; place-items: center; padding: 20px; }
.auth-card { width: min(420px, 100%); text-align: center; padding: 40px 32px 32px; }
.auth-logo {
  width: 64px; height: 64px; margin: 0 auto 14px;
  border: 1px solid rgba(255,255,255,.6); border-radius: 50%;
  font-weight: 700; font-size: 28px;
  display: grid; place-items: center;
  box-shadow: var(--shadow-soft);
}
.auth-title { font-size: 26px; margin: 8px 0 4px; font-weight: 700; }
.auth-sub { color: var(--ink-soft); margin: 0 0 26px; font-size: 14px; }
.auth-sub :deep(svg) { display: inline-block; vertical-align: -4px; color: var(--pink-deep); }
.auth-btn { width: 100%; margin-top: 8px; padding: 15px 20px; font-size: 16px; }
.auth-foot { margin: 20px 0 6px; font-size: 13px; color: var(--ink-soft); }
.auth-foot a { color: var(--pink-deep); font-weight: 700; text-decoration: none; }
.auth-err { color: var(--danger); font-size: 12px; text-align: left; margin-top: 6px; font-weight: 700; }
</style>
