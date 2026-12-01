<script setup>
import { reactive, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { authApi } from '../api'
const router = useRouter()
const route = useRoute()
const adminMode = computed(() => route.query.mode === 'admin')
const form = reactive({ username: '', password: '' })
const err = reactive({ username: '', password: route.query.denied ? '当前账号不是管理员，请使用管理员账号登录' : '' })
async function login() {
  err.username = !form.username.trim() ? '用户名不能为空' : ''
  err.password = !form.password.trim() ? '密码不能为空' : ''
  if (err.username || err.password) return
  try {
    const result = await authApi.login(form)
    const user = result.data.user
    if (adminMode.value && user.role !== 'ADMIN') { err.password = '该账号没有管理员权限，请使用管理员账号'; return }
    localStorage.setItem('campusUser', JSON.stringify(user))
    const target = user.role === 'ADMIN' ? (route.query.redirect || '/admin') : '/food/wheel'
    await router.replace(target)
  }
  catch (e) { err.password = e.message }
}
</script>

<template>
  <div class="auth-page">
    <div class="auth-card card card-pink animate-pop">
      <div class="auth-logo">食</div>
      <span class="eyebrow">CAMPUS BITES · {{ adminMode ? '管理后台' : '欢迎回来' }}</span>
      <h1 class="auth-title">{{ adminMode ? '管理员登录' : '登录食来运转' }}</h1>
      <p class="auth-sub">{{ adminMode ? '请使用已设置管理员角色的账号登录' : '让幸运替你决定今天的校园美食 ♡' }}</p>

      <div class="field">
        <label>用户名</label>
        <input v-model="form.username" class="input" placeholder="输入你的用户名" />
        <div v-if="err.username" class="auth-err">{{ err.username }}</div>
      </div>
      <div class="field">
        <label>密码</label>
        <input v-model="form.password" class="input" type="password" placeholder="输入密码" @keyup.enter="login" />
        <div v-if="err.password" class="auth-err">{{ err.password }}</div>
      </div>

      <button class="btn btn-pink btn-decor auth-btn" @click="login">登 录</button>

      <p class="auth-foot">
        <template v-if="!adminMode">还没有账号？<router-link to="/register">立即注册</router-link></template>
        <router-link v-else to="/login">返回用户登录</router-link>
      </p>
      <div class="auth-admin">
        <router-link v-if="!adminMode" to="/login?mode=admin" class="btn btn-ghost btn-sm">管理员登录</router-link>
      </div>
    </div>
  </div>
</template>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: grid; place-items: center;
  background: var(--cream);
  padding: 20px;
}
.auth-card { width: min(420px, 100%); text-align: center; padding: 40px 32px 32px; }
.auth-logo {
  width: 64px; height: 64px; margin: 0 auto 14px;
  border: 1px solid rgba(255,255,255,.6); border-radius: 50%;
  background: var(--pink); color: #fff; font-weight: 700; font-size: 28px;
  display: grid; place-items: center;
  box-shadow: var(--shadow-soft);
}
.auth-title { font-size: 26px; margin: 8px 0 4px; font-weight: 700; }
.auth-sub { color: var(--ink-soft); margin: 0 0 26px; font-size: 14px; }
.auth-btn { width: 100%; margin-top: 8px; padding: 15px 20px; font-size: 16px; }
.auth-foot { margin: 20px 0 6px; font-size: 13px; color: var(--ink-soft); }
.auth-foot a { color: var(--pink-deep); font-weight: 700; text-decoration: none; }
.auth-admin { margin-top: 14px; }
.auth-err { color: var(--danger); font-size: 12px; text-align: left; margin-top: 6px; font-weight: 700; }
</style>
