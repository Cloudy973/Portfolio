<template>
  <div class="page">
    <Header title="我的预约" />

    <div class="list">
      <div v-for="item in appointments" :key="item.date">
        <div class="left">
          <p>{{ item.date }}</p>
          <p>{{ item.name }}</p>
        </div>
        <div
          v-if="item.cancel"
          class="cancel-btn"
          @click="jump('/home/appointmentcancel')"
        >
          取消预约
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from "vue-router";
import Header from "@/component/Header.vue";

const router = useRouter();
const jump = (path) => {
  router.push(path);
};

const appointments = [
  { date: "2022-03-22", name: "普通男士客户-基础套餐", cancel: true },
  { date: "2021-11-22", name: "普通男士客户-脑血管系统", cancel: false },
];
</script>

<style scoped>
.page {
  background-color: #f9f9f9;
  border-bottom: 1px solid #e9e9e9;
  padding-bottom: 14vh;
}
.list {
  width: 86vw;
  margin: 0 auto;
}
.list > div {
  width: 100%;
  height: 14vw;
  border-bottom: solid 1px #eee;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.list > div .left {
}
.list > div .left p:first-child {
  font-size: 3vw;
  color: #555;
}
.list > div .left p:last-child {
  font-size: 4vw;
  color: #333;
}
.cancel-btn {
  font-size: 4vw;
  color: #e6a23c;
  padding: 0;
}
.cancel-btn:hover {
  color: #e6a23c;
}
</style>
