<template>
  <div class="page">
    <Header title="选择体检日期" />

    <section>
      <div class="date-box">
        <el-icon><ArrowLeftBold /></el-icon>
        <p>2022年1月</p>
        <el-icon><ArrowRightBold /></el-icon>
      </div>
      <table>
        <tbody>
          <tr>
            <th>日</th>
            <th>一</th>
            <th>二</th>
            <th>三</th>
            <th>四</th>
            <th>五</th>
            <th>六</th>
          </tr>
        </tbody>
      </table>
      <div class="days">
        <div v-for="(item, index) in days" :key="index">
          <p
            :class="{
              fontcolor: item.enabled,
              pselect: selected === Number(item.day),
            }"
            @click="choose(item)"
          >
            {{ item.day }}
          </p>
          <p>{{ item.rest }}</p>
        </div>
      </div>
    </section>

    <div class="bottom-btn">
      <div></div>
      <el-button class="next-btn" @click="jump('/home/confirmorder')">
        下一步
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref } from "vue";
import { useRouter } from "vue-router";
import { ArrowLeftBold, ArrowRightBold } from "@element-plus/icons-vue";
import Header from "@/component/Header.vue";

const router = useRouter();
const jump = (path) => {
  router.push(path);
};

const selected = ref(18);

const days = [];
for (let i = 0; i < 6; i++) {
  days.push({ day: "", rest: "", enabled: false });
}
for (let d = 1; d <= 31; d++) {
  let rest = "";
  if (d === 18) rest = "余56";
  else if (d === 19) rest = "余66";
  else if (d === 20) rest = "余123";
  else if (d === 21) rest = "余178";
  else if (d >= 22) rest = "余200";
  days.push({ day: String(d), rest, enabled: d >= 18 });
}

const choose = (item) => {
  if (item.enabled) {
    selected.value = Number(item.day);
  }
};
</script>

<style scoped>
.page {
  background-color: #f9f9f9;
  border-bottom: 1px solid #e9e9e9;
  padding-bottom: 20vw;
}
section {
  width: 94vw;
  margin: 0 auto;
  margin-top: 12vw;
}
.date-box {
  font-size: 5vw;
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.date-box p {
  color: #000;
}
.date-box .el-icon {
  font-size: 5vw;
  color: #999;
}
section table {
  font-size: 4vw;
  width: 100%;
}
section table tr th {
  text-align: center;
  line-height: 12vw;
}
.days {
  width: 100%;
  display: flex;
  flex-wrap: wrap;
}
.days > div {
  width: 14%;
  height: 12vw;
  color: #999;
}
.days > div p:first-child {
  font-size: 4vw;
  width: 6vw;
  height: 6vw;
  margin: 0 auto;
  border-radius: 3vw;
  display: flex;
  justify-content: center;
  align-items: center;
}
.days > div p:last-child {
  font-size: 3vw;
  text-align: center;
}
.fontcolor {
  color: #333;
}
.pselect {
  background-color: #fb902b;
  color: #fff;
}
.bottom-btn {
  width: 100%;
  height: 12vw;
  background-color: #fff;
  position: fixed;
  left: 0;
  bottom: 10vh;
  display: flex;
}
.bottom-btn div:first-child {
  width: 67%;
}
.bottom-btn .next-btn {
  font-size: 5vw;
  width: 33%;
  height: 12vw;
  background-color: #117c94;
  border: none;
  border-radius: 0;
  color: #fff;
  padding: 0;
  margin: 0;
}
.bottom-btn .next-btn:hover {
  background-color: #117c94;
  color: #fff;
}
</style>
