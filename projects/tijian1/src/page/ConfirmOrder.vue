<template>
  <div class="page">
    <Header title="确认您的订单" />

    <section>
      <div class="title"><p>体检人信息</p></div>
      <table>
        <tbody>
          <tr v-for="row in personRows" :key="row[0]">
            <td>{{ row[0] }}</td>
            <td>{{ row[1] }}</td>
          </tr>
        </tbody>
      </table>

      <div class="title"><p>体检日期</p></div>
      <table>
        <tbody>
          <tr>
            <td>2021年11月28日</td>
          </tr>
        </tbody>
      </table>

      <div class="title"><p>体检机构</p></div>
      <table>
        <tbody>
          <tr>
            <td colspan="2">沈阳熙康云医院-和平院区</td>
          </tr>
          <tr v-for="row in hospitalRows" :key="row[0]">
            <td>{{ row[0] }}</td>
            <td>{{ row[1] }}</td>
          </tr>
        </tbody>
      </table>

      <div class="title"><p>套餐类型</p></div>
      <table>
        <tbody>
          <tr>
            <td>普通男士客户-基础套餐</td>
          </tr>
        </tbody>
      </table>
    </section>

    <div class="bottom-btn">
      <div class="first">实付款: <span>￥350</span></div>
      <el-button class="last" @click="jump('/home/appointmentsuccess')">
        确认支付
      </el-button>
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

const personRows = [
  ["姓名:", "黄药师"],
  ["证件号码:", "210106587452156897"],
  ["出生日期:", "1999-10-23"],
  ["手机号码:", "15698745214"],
];

const hospitalRows = [
  ["营业时间:", "周一至周五 7:30-15:30 （周六截止12:00）"],
  ["采血截止:", "采血截止时间10:30"],
  ["机构电话:", "98745214"],
  ["机构地址:", "文体路7号世贸商都（五里河茶城）四楼西区"],
];
</script>

<style scoped>
.page {
  background-color: #f9f9f9;
  border-bottom: 1px solid #e9e9e9;
  padding-bottom: 26vw;
}
section {
  width: 86vw;
  margin: 0 auto;
}
section .title {
  width: 100%;
  height: 12vw;
  border-bottom: solid 1px #eee;
  display: flex;
  align-items: center;
}
section .title p {
  font-size: 4vw;
  box-sizing: border-box;
  padding-left: 3vw;
  border-left: solid 2px #127a90;
}
section table {
  font-size: 4vw;
  color: #555;
  margin-top: 2vw;
}
section table tr {
  line-height: 8vw;
}
section table tr td:first-child {
  width: 22%;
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
.bottom-btn .first {
  font-size: 5vw;
  width: 67%;
  line-height: 12vw;
  box-sizing: border-box;
  padding-left: 6vw;
}
.bottom-btn .first span {
  color: #f77b2d;
}
.bottom-btn .last {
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
.bottom-btn .last:hover {
  background-color: #117c94;
  color: #fff;
}
</style>
