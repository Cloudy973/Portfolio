<template>
  <div class="page">
    <Header :title="isCancel ? '取消预约' : '预约成功'" />

    <section>
      <div class="success">
        <div class="icon-box">
          <div class="icon">
            <el-icon><Check /></el-icon>
          </div>
        </div>
        <p class="success-title">{{ isCancel ? "取消预约成功！" : "恭喜预约成功！" }}</p>
        <p>
          {{
            isCancel
              ? "退款将在24小时之内到账"
              : "请体检用户携带本人身份证到店认证"
          }}
        </p>
      </div>
      <el-button class="order-btn" text @click="jump('/home/appointmentlist')">
        查看订单
      </el-button>
      <el-button class="continue" @click="jump('/home/appointment')">
        继续为家人预约
      </el-button>
      <div class="info">
        <p>您的信息已经发送至体检机构</p>
        <p>
          {{
            isCancel
              ? "取消预约后会发送短信至您的手机"
              : "预约成功后会发送短信至您的手机"
          }}
        </p>
        <p>客服电话<span>4008-XXX-XXX</span></p>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import { Check } from "@element-plus/icons-vue";
import Header from "@/component/Header.vue";

const route = useRoute();
const router = useRouter();
const isCancel = computed(() => route.meta.mode === "cancel");

const jump = (path) => {
  router.push(path);
};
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
.success {
  width: 100%;
  height: 62vw;
  border-bottom: solid 1px #eee;
  background-color: #fff;
}
.success .icon-box {
  width: 100%;
  height: 30vw;
  background-image: linear-gradient(135deg, #01c7a4, #02a6c9, #02a6c9);
  position: relative;
}
.success .icon-box .icon {
  font-size: 8vw;
  width: 16vw;
  height: 16vw;
  border-radius: 8vw;
  background-color: #fff;
  position: absolute;
  left: 42vw;
  bottom: -8vw;
  color: #02a6c9;
  display: flex;
  align-items: center;
  justify-content: center;
}
.success .success-title {
  font-size: 5vw;
  text-align: center;
  color: #02a6c9;
  margin-top: 10vw;
}
.success p {
  font-size: 3vw;
  text-align: center;
  color: #555;
  margin-top: 3vw;
}
.order-btn {
  font-size: 4vw;
  width: 100%;
  height: 14vw;
  display: flex;
  justify-content: center;
  align-items: center;
  color: #02a6c9;
  background-color: #fff;
  border: none;
  padding: 0;
  margin: 0;
}
.order-btn:hover {
  color: #02a6c9;
  background-color: #fff;
}
.continue {
  font-size: 4vw;
  width: 88vw;
  height: 13vw;
  margin: 5vw auto 0;
  display: flex;
  justify-content: center;
  align-items: center;
  background-image: linear-gradient(135deg, #01c7a4, #02a6c9, #02a6c9);
  border: none;
  border-radius: 1vw;
  color: #fff;
  padding: 0;
}
.continue:hover {
  background-image: linear-gradient(135deg, #01c7a4, #02a6c9, #02a6c9);
  color: #fff;
}
.info {
  width: 100%;
  margin-top: 16vw;
  padding-bottom: 8vw;
}
.info p {
  font-size: 3vw;
  text-align: center;
  color: #999;
  margin-top: 1vw;
}
.info p span {
  font-size: 4vw;
  color: #555;
  margin-left: 1vw;
}
</style>
