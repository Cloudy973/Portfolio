<template>
  <div class="page">
    <Header title="健康档案" />

    <section>
      <img src="../img/report.png" alt="健康档案" />
      <div class="list">
        <div v-for="item in reports" :key="item.date">
          <div class="left">
            <el-icon><Document /></el-icon>
            <div>
              <p>{{ item.date }} 体检报告</p>
              <p>{{ item.hospital }}</p>
            </div>
          </div>
          <div class="right" @click="jump('/home/report')">
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { useRouter } from "vue-router";
import { ArrowRight, Document } from "@element-plus/icons-vue";
import Header from "@/component/Header.vue";

const router = useRouter();
const jump = (path) => {
  router.push(path);
};

const reports = [
  { date: "2021年11月24日", hospital: "沈阳世贸熙康健康管理中心" },
  { date: "2019年10月11日", hospital: "沈阳熙康云医院" },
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
section > img {
  width: 100%;
  display: block;
}
.list {
  width: 86vw;
  margin: 0 auto;
}
.list > div {
  width: 100%;
  height: 18vw;
  border-bottom: solid 1px #eee;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.list > div .left {
  display: flex;
  align-items: center;
}
.list > div .left .el-icon {
  font-size: 8vw;
  color: #6bb9b6;
  margin-right: 3vw;
}
.list > div .left p:first-child {
  font-size: 4vw;
  color: #555;
}
.list > div .left p:last-child {
  font-size: 3vw;
  color: #999;
  margin-top: 1vw;
}
.list > div .right {
}
.list > div .right .el-icon {
  font-size: 6vw;
  color: #999;
}
</style>
