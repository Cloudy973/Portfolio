<template>
  <div class="common-layout">
    <el-container style="height: 100%">
      <el-header class="app-header" style="background-color: #434a52">
        <span class="app-header__brand">东软居民健康管理慢病干预平台</span>
        <div class="app-header__right">
          <span class="app-header__org">城东社区卫生服务中心 · 张医生</span>
          <span class="app-header__bell">消息</span>
        </div>
      </el-header>

      <el-container>
        <el-aside width="200px" style="background-color: #545c64">
          <el-menu
            active-text-color="#ffd04b"
            background-color="#545c64"
            class="el-menu-vertical-demo"
            :default-active="activePath"
            text-color="#fff"
            router
          >
            <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
              <span>{{ item.name }}</span>
            </el-menu-item>
          </el-menu>
        </el-aside>

        <el-main class="app-main">
          <router-view></router-view>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()

const menus = [
  { name: '工作台', path: '/home/work' },
  { name: '我的居民', path: '/home/person' },
  { name: '体征监测', path: '/home/ps' },
  { name: '健康报告', path: '/home/report' },
  { name: '趋势分析', path: '/home/trend' },
  { name: '干预服务', path: '/home/intervention' },
  { name: '转诊协同', path: '/home/referral' },
  { name: '统计报表', path: '/home/dashboard' },
]

const activePath = computed(() => route.path)
</script>

<style scoped>
.common-layout {
  height: 100vh;
}

.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #fff;
}

.app-header__brand {
  font-size: 15px;
  letter-spacing: 0.5px;
}

.app-header__right {
  display: flex;
  align-items: center;
  gap: 18px;
}

.app-header__org {
  font-size: 12px;
  color: #cfd6de;
}

.app-header__bell {
  font-size: 12px;
  color: #cfd6de;
  cursor: pointer;
}

.app-main {
  padding: 0;
  background: #f5f6f8;
  overflow-y: auto;
}
</style>
