<template>
  <div class="page">
    <Header title="个人中心" />

    <section>
      <div class="info">
        <div class="content">
          <img src="../img/user.png" alt="用户头像" />
          <div>
            <p>黄药师</p>
            <p>账号: 156****4589</p>
          </div>
        </div>
      </div>
      <div class="menu-list">
        <div v-for="item in menus" :key="item.label" @click="open(item)">
          <div class="left">
            <el-icon v-if="item.label === '我的预约'"><UserFilled /></el-icon>
            <el-icon v-else-if="item.label === '我的服务'"><Phone /></el-icon>
            <el-icon v-else-if="item.label === '我的医生'"><FirstAidKit /></el-icon>
            <el-icon v-else-if="item.label === '问诊订单'"><List /></el-icon>
            <el-icon v-else-if="item.label === '商城订单'"><ShoppingCart /></el-icon>
            <el-icon v-else><SwitchButton /></el-icon>
            <p>{{ item.label }}</p>
          </div>
          <div class="right">
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { useRouter } from "vue-router";
import {
  ArrowRight,
  FirstAidKit,
  List,
  Phone,
  ShoppingCart,
  SwitchButton,
  UserFilled,
} from "@element-plus/icons-vue";
import Header from "@/component/Header.vue";

const router = useRouter();
const open = (item) => {
  if (item.path) {
    router.push(item.path);
  }
};

const menus = [
  { label: "我的预约", path: "/home/appointmentlist" },
  { label: "我的服务" },
  { label: "我的医生" },
  { label: "问诊订单" },
  { label: "商城订单" },
  { label: "退出登录", path: "/login" },
];
</script>

<style scoped>
.page {
  background-color: #f9f9f9;
  border-bottom: 1px solid #e9e9e9;
  padding-bottom: 14vh;
}
section {
  width: 100%;
}
.info {
  width: 100%;
  height: 30vw;
  background-image: linear-gradient(135deg, #7db35d, #02a6c9, #02a6c9);
  display: flex;
  align-items: center;
}
.info .content {
  width: 90vw;
  margin: 0 auto;
  display: flex;
}
.info .content img {
  width: 14vw;
  height: 14vw;
  border-radius: 7vw;
}
.info .content > div {
  height: 14vw;
  margin-left: 3vw;
  color: #fff;
}
.info .content > div p:first-child {
  font-size: 5vw;
}
.info .content > div p:last-child {
  font-size: 3vw;
  margin-top: 3vw;
}
.menu-list {
  width: 86vw;
  margin: 0 auto;
}
.menu-list > div {
  font-size: 4vw;
  width: 100%;
  height: 14vw;
  border-bottom: solid 1px #eee;
  color: #555;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.menu-list > div .left {
  display: flex;
  align-items: center;
}
.menu-list > div .left .el-icon {
  font-size: 5vw;
}
.menu-list > div .left p {
  margin-left: 3vw;
}
.menu-list > div .right {
 }
.menu-list > div .right .el-icon {
  font-size: 5vw;
  color: #999;
}
</style>
