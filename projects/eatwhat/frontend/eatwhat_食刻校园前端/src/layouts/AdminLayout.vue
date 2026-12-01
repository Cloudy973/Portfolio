<script setup>
import { ref } from 'vue'
import { RouterLink, RouterView } from 'vue-router'
import { useRouter } from 'vue-router'
const router = useRouter()
let signedInUser = null
try { signedInUser = JSON.parse(localStorage.getItem('campusUser') || 'null') } catch {}
function logout() { localStorage.removeItem('campusUser'); router.replace('/login?mode=admin') }
const mobileOpen = ref(false)
const menu = [
  { to: '/admin', label: '后台首页', first: '首' },
  { to: '/admin/shop', label: '店铺管理', first: '店' },
  { to: '/admin/food', label: '美食管理', first: '美' },
  { to: '/admin/category', label: '分类管理', first: '分' },
  { to: '/admin/user', label: '用户管理', first: '用' },
  { to: '/admin/gift', label: '礼品管理', first: '礼' },
  { to: '/admin/exchange', label: '兑换管理', first: '兑' },
]
</script>

<template>
  <div class="admin-shell">
    <!-- 移动端顶部汉堡 -->
    <button class="admin-toggle" @click="mobileOpen = !mobileOpen" :class="{ open: mobileOpen }" aria-label="菜单">
      <span></span><span></span><span></span>
    </button>

    <aside class="admin-sidebar" :class="{ open: mobileOpen }">
      <RouterLink class="admin-brand" to="/admin" @click="mobileOpen = false">
        <span class="admin-brand-mark">管</span>
        <span>食刻管理后台</span>
      </RouterLink>
      <nav class="admin-menu">
        <RouterLink v-for="m in menu" :key="m.to" :to="m.to" @click="mobileOpen = false">
          <span class="am-first">{{ m.first }}</span>
          <span class="am-full">{{ m.label }}</span>
        </RouterLink>
      </nav>
      <button class="btn btn-ghost btn-sm" @click="logout" style="width:100%;margin-top:auto">退出登录</button>
    </aside>

    <!-- 遮罩（移动端） -->
    <div v-if="mobileOpen" class="admin-mask" @click="mobileOpen = false"></div>

    <section class="admin-main">
      <header class="admin-top">
          <span>管理员：{{ signedInUser?.username || '管理员' }}</span>
      </header>
      <div class="admin-content">
        <RouterView />
      </div>
    </section>
  </div>
</template>

<style scoped>
.admin-shell { display: flex; min-height: 100vh; background: var(--cream); position: relative; }
.admin-sidebar {
  width: 220px;
  background: #fff;
  border-right: 1px solid #fce7f3;
  box-shadow: var(--shadow-soft);
  padding: 20px 14px;
  display: flex; flex-direction: column;
  min-height: 100vh;
  transition: transform .25s ease-out;
  z-index: 60;
}
.admin-brand {
  display: flex; align-items: center; gap: 10px;
  text-decoration: none; color: var(--ink); font-weight: 700; font-size: 16px;
  padding: 10px; border-radius: 18px; background: rgba(249,168,212,0.1);
  margin-bottom: 20px;
  transition: transform .2s cubic-bezier(0.34, 1.56, 0.64, 1);
}
.admin-brand:hover { transform: scale(1.03); }
.admin-brand-mark {
  width: 36px; height: 36px; display: grid; place-items: center;
  background: var(--pink); color: #fff; font-weight: 700; font-size: 16px;
  border-radius: 50%; border: 1px solid rgba(255,255,255,.6);
  box-shadow: var(--shadow-sm);
}
.admin-menu { display: flex; flex-direction: column; gap: 8px; flex: 1; }
.admin-menu a {
  text-decoration: none; color: var(--ink); font-weight: 700; font-size: 14px;
  padding: 10px 14px; border-radius: 16px;
  background: #fff;
  transition: all .2s cubic-bezier(0.34, 1.56, 0.64, 1);
  display: flex; align-items: center; gap: 10px;
}
.admin-menu a:hover { background: rgba(249,168,212,0.12); transform: scale(1.03); }
.admin-menu a.router-link-active { background: var(--pink); color: #fff; box-shadow: var(--shadow-soft); }

/* 桌面端：首字图标隐藏 */
.am-first { display: none; }
.am-full { display: inline; }

.admin-main { flex: 1; display: flex; flex-direction: column; min-width: 0; }
.admin-top {
  height: 56px; background: #fff; border-bottom: 1px solid #fce7f3;
  padding: 0 28px; display: flex; align-items: center; justify-content: flex-end;
  font-weight: 700;
}
.admin-content { padding: 24px 28px 60px; }
.admin-content :deep(*) { writing-mode: horizontal-tb; }
.admin-content :deep(.bs-table) { display: table; width: 100%; min-width: 100%; table-layout: auto; white-space: nowrap; }
.admin-content :deep(.bs-table th), .admin-content :deep(.bs-table td) { white-space: nowrap; min-width: 72px; }
.admin-content :deep(.page-title) { margin-bottom: 24px; }

/* 移动端汉堡（桌面端隐藏） */
.admin-toggle { display: none; }
.admin-mask { display: none; }

/* === 移动端适配 === */
@media (max-width: 720px) {
  .admin-shell { flex-direction: column; }

  .admin-toggle {
    display: grid; place-items: center;
    position: fixed; top: 12px; left: 12px; z-index: 100;
    width: 44px; height: 44px;
    border: none; border-radius: 50%;
    background: #fff; cursor: pointer;
    box-shadow: var(--shadow-soft);
  }
  .admin-toggle span {
    display: block; width: 20px; height: 3px;
    background: var(--pink-deep); margin: 2px 0; border-radius: 2px;
    transition: all .2s ease-out;
  }
  .admin-toggle.open span:nth-child(1) { transform: translateY(6px) rotate(45deg); }
  .admin-toggle.open span:nth-child(2) { opacity: 0; }
  .admin-toggle.open span:nth-child(3) { transform: translateY(-6px) rotate(-45deg); }

  .admin-main { padding-top: 68px; }
  .admin-top { display: none; }
  .admin-content { padding: 14px 12px 40px; }
  .admin-content :deep(.bs-table) { display: table; width: max-content; min-width: 100%; table-layout: auto; font-size: 12px; }
  .admin-content :deep(.table-scroll) { width: 100%; max-width: 100%; overflow-x: auto; }
  .admin-content :deep(.bs-table th), .admin-content :deep(.bs-table td) { padding: 9px 10px; }
  .admin-content :deep(.admin-toolbar > *) { max-width: none !important; flex: 1 1 140px; min-width: 0; }

  /* 侧边栏变成抽屉 */
  .admin-sidebar {
    position: fixed; top: 0; left: 0; bottom: 0;
    width: 200px; padding: 16px 10px;
    transform: translateX(-100%);
    box-shadow: 8px 0 24px rgba(249,168,212,0.2);
    border-right: none;
  }
  .admin-sidebar.open { transform: translateX(0); }

  /* 移动端保留完整横向菜单文字 */
  .admin-brand { font-size: 13px; padding: 6px; }
  .admin-brand-mark { width: 30px; height: 30px; font-size: 13px; }
  .admin-menu a {
    padding: 10px; font-size: 13px;
    justify-content: flex-start;
  }
  .am-first { display: none; }
  .am-full { font-size: 13px; }

  .admin-mask {
    display: block;
    position: fixed; inset: 0; z-index: 55;
    background: rgba(87,83,78,.25);
  }
}
</style>
