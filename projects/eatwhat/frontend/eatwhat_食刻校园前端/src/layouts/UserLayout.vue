<script setup>
import { useRoute, RouterLink, RouterView } from 'vue-router'
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { userApi } from '../api'

const route = useRoute()
const userAvatar = ref('/food-placeholder.jpg')
function applyUserAvatar(user){ userAvatar.value=user?.avatar||'/food-placeholder.jpg' }
async function refreshUserAvatar(){try{if(JSON.parse(localStorage.getItem('campusUser')||'null')?.id){const r=await userApi.me();applyUserAvatar(r.data)}}catch{}}
onMounted(()=>{refreshUserAvatar();window.addEventListener('campus-profile-updated',refreshUserAvatar)})
onBeforeUnmount(()=>window.removeEventListener('campus-profile-updated',refreshUserAvatar))

const menu = [
  { to: '/food/wheel', label: '转盘',     first: '转', tone: 'lilac' },
  { to: '/food/list',  label: '美食',     first: '美', tone: 'lemon' },
  { to: '/ranking',    label: '排行',     first: '榜', tone: 'blue' },
  { to: '/gift/list',  label: '积分商城', first: '商', tone: 'cyan' },
]

function isActive(to) {
  if (to === '/food/wheel') return route.path === '/food/wheel' || route.path === '/'
  return route.path.startsWith(to)
}
</script>

<template>
  <div class="app-shell">
    <!-- 固定顶栏：滚动时始终吸附在页面顶部 -->
    <header class="topbar-shell">
      <div class="topbar">
        <!-- 品牌 logo -->
        <RouterLink class="brand" to="/food/wheel" aria-label="食来运转首页">
          <span class="brand-mark" aria-hidden="true">食</span>
          <span class="brand-text">食来运转<small>校园美食探索</small></span>
        </RouterLink>

        <!-- 导航：艺术字首字徽章 + 文字 -->
        <nav class="nav" aria-label="主导航">
          <RouterLink
            v-for="m in menu"
            :key="m.to"
            :to="m.to"
            class="nav-item"
            :class="[`tone-${m.tone}`, { active: isActive(m.to) }]"
          >
            <span class="mi-first" aria-hidden="true">{{ m.first }}</span>
            <span class="mi-full">{{ m.label }}</span>
          </RouterLink>
        </nav>

        <!-- 用户头像（圆形） -->
        <RouterLink class="user-avatar" to="/user/center" aria-label="个人中心">
          <img :src="userAvatar" class="avatar-circle" alt="用户头像" />
        </RouterLink>
      </div>
    </header>

    <main>
      <RouterView />
    </main>

    <footer class="app-footer">
      用一顿好饭，收集校园里的小快乐 <span>♡</span>
    </footer>
  </div>
</template>

<style scoped>
/* ============= 固定顶栏 ============= */
.topbar-shell {
  --font-logo: '华文琥珀', 'STHupo', '方正舒体', 'FZShuTi', '幼圆', 'YouYuan', 'STKaiti', 'KaiTi', serif;
  --font-marker: 'LXGW Marker Gothic', '华文琥珀', 'STHupo', '幼圆', 'YouYuan', 'STKaiti', 'KaiTi', serif;
  position: sticky;
  top: 0;
  z-index: 80;
  background: rgba(255, 247, 237, 0.84);
  -webkit-backdrop-filter: blur(16px) saturate(1.4);
  backdrop-filter: blur(16px) saturate(1.4);
  border-bottom: 1px solid rgba(251, 207, 232, 0.6);
  box-shadow: 0 8px 30px rgba(244, 122, 189, 0.06);
}

.topbar {
  height: 116px;
  max-width: 960px;
  margin: 0 auto;
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
}

/* ============= 品牌 ============= */
.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: none;
  color: inherit;
  text-decoration: none;
}

.brand-mark {
  position: relative;
  display: grid;
  place-items: center;
  width: 46px;
  height: 46px;
  border-radius: 50%;
  font-family: var(--font-logo);
  font-size: 25px;
  font-weight: 400;
  line-height: 1;
  color: #fff;
  background: linear-gradient(145deg, #fbcfe8 0%, #f9a8d4 42%, #f47abd 100%);
  box-shadow:
    inset 0 2px 0 rgba(255, 255, 255, 0.55),
    inset 0 -2px 0 rgba(202, 63, 132, 0.12),
    0 8px 18px rgba(244, 122, 189, 0.26);
  transition: transform .25s var(--ease-bounce), box-shadow .25s ease;
}
.brand-mark::before {
  content: '';
  position: absolute;
  inset: 4px;
  border-radius: 50%;
  border: 1px solid rgba(255, 255, 255, 0.55);
  pointer-events: none;
}
.brand-mark::after {
  content: '✦';
  position: absolute;
  top: -3px;
  right: -2px;
  font-family: var(--font-logo);
  font-size: 12px;
  color: #fde68a;
  text-shadow: 0 1px 3px rgba(190, 60, 120, 0.45);
  pointer-events: none;
}
.brand:hover .brand-mark {
  transform: rotate(-7deg) scale(1.06);
  box-shadow:
    inset 0 2px 0 rgba(255, 255, 255, 0.55),
    0 10px 22px rgba(244, 122, 189, 0.34);
}
.brand:active .brand-mark { transform: scale(0.96); }

.brand-text {
  font-family: inherit;
  font-size: 22px;
  font-weight: 800;
  letter-spacing: .02em;
  color: #5d3b4d;
  line-height: 1.05;
}
.brand-text small {
  display: block;
  margin-top: 3px;
  font-family: 'Nunito', 'PingFang SC', 'Microsoft YaHei', sans-serif;
  font-size: 9.5px;
  font-weight: 800;
  letter-spacing: .16em;
  text-transform: uppercase;
  color: #c092a4;
  line-height: 1;
}

/* ============= 导航 ============= */
.nav {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
}

.nav-item {
  position: relative;
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 6px 14px 6px 7px;
  border-radius: 999px;
  color: var(--nav-ink, var(--ink-soft));
  background: transparent;
  font-size: 15px;
  font-weight: 800;
  letter-spacing: .01em;
  text-decoration: none;
  white-space: nowrap;
  transition:
    background .2s ease,
    color .2s ease,
    box-shadow .2s ease,
    transform .2s var(--ease-bounce);
}
.nav-item:hover {
  color: var(--nav-ink, #51406f);
  background: var(--nav-fill, #f1c0e8);
}
.nav-item:hover .mi-first { transform: scale(1.05); }

.nav-item.active {
  color: var(--nav-ink, #51406f);
  background: transparent;
  box-shadow: 0 4px 14px color-mix(in srgb, var(--nav-fill, #f1c0e8) 45%, transparent);
}

/* 首字徽章：双同心圆 —— 内圈大、外圈细，字用 LXGW Marker Gothic */
.mi-first {
  position: relative;
  display: grid;
  place-items: center;
  width: 38px;
  height: 38px;
  border: 1.5px solid var(--ring, #f9a8d4);
  border-radius: 50%;
  padding: 2px;
  background: var(--fill, #fff1f7) content-box;
  color: var(--char, #d6458c);
  font-family: var(--font-marker);
  font-size: 22px;
  font-weight: 400;
  line-height: 1;
  box-shadow: 0 2px 7px rgba(244, 122, 189, 0.08);
  transition:
    transform .2s var(--ease-bounce),
    box-shadow .2s ease;
}

.tone-lilac { --nav-fill: #f1c0e8; --nav-ink: #704568; }
.tone-lemon { --nav-fill: #fbf8cc; --nav-ink: #675f32; }
.tone-blue { --nav-fill: #a3c4f3; --nav-ink: #344f78; }
.tone-cyan { --nav-fill: #90dbf4; --nav-ink: #28586b; }
.tone-lemon .mi-first { --fill: #fbf8cc; --ring: #d7ce83; --char: #675f32; }
.tone-lilac .mi-first { --fill: #f1c0e8; --ring: #d998ca; --char: #704568; }
.tone-blue .mi-first { --fill: #a3c4f3; --ring: #759dd8; --char: #344f78; }
.tone-cyan .mi-first { --fill: #90dbf4; --ring: #5eb9d5; --char: #28586b; }
.tone-lemon .mi-first,
.tone-lilac .mi-first,
.tone-blue .mi-first,
.tone-cyan .mi-first { box-shadow: 0 2px 8px color-mix(in srgb, var(--nav-fill) 55%, transparent); }

.nav-item.active .mi-first {
  --fill: var(--nav-fill);
  --ring: var(--nav-ink);
  --char: var(--nav-ink);
  box-shadow: 0 4px 11px color-mix(in srgb, var(--nav-fill) 65%, transparent);
}

.mi-full { line-height: 1; }

/* ============= 头像 ============= */
.user-avatar {
  flex: none;
  display: grid;
  place-items: center;
  width: 38px;
  height: 38px;
  border: 1.5px solid #f9a8d4;
  border-radius: 50%;
  padding: 2px;
  background: transparent;
  box-shadow: 0 3px 9px rgba(244, 122, 189, 0.16);
  overflow: hidden;
  transition: transform .2s var(--ease-bounce), box-shadow .2s ease;
}
.user-avatar:hover {
  transform: rotate(-5deg) scale(1.06);
  box-shadow: 0 6px 16px rgba(244, 122, 189, 0.28);
}
.user-avatar:active { transform: scale(0.95); }
.avatar-circle {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 50%;
  display: block;
}

/* ============= 移动端 ============= */
@media (max-width: 720px) {
  .topbar {
    height: 88px;
    padding: 0 10px;
    gap: 8px;
  }

  .brand { gap: 6px; }
  .brand-mark { width: 36px; height: 36px; font-size: 20px; }
  .brand-mark::before { inset: 3px; }
  .brand-mark::after { top: -2px; right: -1px; font-size: 9px; }
  .brand-text { font-size: 15px; letter-spacing: .01em; }
  .brand-text small { display: none; }

  /* 四个导航项等宽分布，图标在上、文字在下 */
  .nav {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 0;
  }
  .nav-item {
    position: relative;
    height: 64px;
    flex-direction: column;
    justify-content: center;
    gap: 0;
    padding: 0;
    border-radius: 14px;
    font-size: 10px;
    letter-spacing: 0;
  }
  .nav-item:hover { background: transparent; }
  .nav-item.active {
    background: transparent;
    box-shadow: none;
    transform: none;
  }

  .mi-first { font-size: 21px; }
  .mi-full {
    position: absolute;
    left: 50%;
    bottom: 1px;
    transform: translateX(-50%);
    font-size: 11px;
    font-weight: 800;
    white-space: nowrap;
  }

  .user-avatar { width: 38px; height: 38px; }
}

/* 更小屏 */
@media (max-width: 380px) {
  .topbar { height: 84px; padding: 0 4px; gap: 2px; }
  .brand { gap: 5px; }
  .brand-text { display: block; font-size: 13px; letter-spacing: 0; }
  .brand-text small { display: none; }
  .brand-mark { width: 32px; height: 32px; font-size: 18px; }
  .nav-item { height: 60px; }
  .mi-first { font-size: 20px; }
  .mi-full { font-size: 10px; bottom: 2px; }
  .user-avatar { width: 32px; height: 32px; }
}
</style>
