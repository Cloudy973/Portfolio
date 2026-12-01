<template>
  <div class="home">
    <div class="top">
      <div class="city">
        <p>沈阳云医院</p>
        <el-icon><ArrowDownBold /></el-icon>
      </div>
      <el-icon class="message">
        <Message />
      </el-icon>
    </div>

    <div class="content">
      <div class="logo-box">
        <img src="../img/logo.png" alt="" />
      </div>

      <div class="menu-box">
        <Menu />
      </div>

      <div class="section">
        <div class="section-title">
          <p>我的健康报告</p>
        </div>
        <div class="report-row">
          <p>随时随地查看体检报告</p>
          <el-button class="report-btn" @click="goReport">立即查看</el-button>
        </div>
      </div>

      <div class="section">
        <div class="section-title">
          <p>推荐医生</p>
        </div>
        <div class="doctor-grid">
          <div class="doctor" v-for="doctor in doctors" :key="doctor.name">
            <img :src="doctor.img" :alt="doctor.name" />
            <p class="doctor-name">{{ doctor.name }}</p>
            <p class="doctor-title">{{ doctor.title }}</p>
          </div>
        </div>
      </div>

      <div class="section">
        <div class="section-title">
          <p>健康评估</p>
          <span>更多</span>
        </div>
        <div class="assess-grid">
          <img v-for="(item, index) in assesses" :key="index" :src="item" alt="" />
        </div>
      </div>

      <div class="section">
        <div class="section-title">
          <p>健康咨询</p>
        </div>
        <div class="news-list">
          <div class="news-item" v-for="article in articles" :key="article.title">
            <img :src="article.img" alt="" />
            <div class="news-text">
              <p class="news-title">{{ article.title }}</p>
              <p class="news-desc">{{ article.desc }}</p>
              <p class="news-comment">
                <el-icon><ChatDotRound /></el-icon>{{ article.comments }}
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from "vue-router";
import { ArrowDownBold, ChatDotRound, Message } from "@element-plus/icons-vue";
import Menu from "@/component/Menu.vue";

import doctor1 from "../img/doctor1.jpg";
import doctor2 from "../img/doctor2.jpg";
import doctor3 from "../img/doctor3.jpg";
import doctor4 from "../img/doctor4.jpg";
import doctor5 from "../img/doctor5.jpg";
import doctor6 from "../img/doctor6.jpg";
import doctor7 from "../img/doctor7.jpg";
import doctor8 from "../img/doctor8.jpg";
import assess1 from "../img/assess1.png";
import assess2 from "../img/assess2.png";
import assess3 from "../img/assess3.png";
import assess4 from "../img/assess4.png";
import assess5 from "../img/assess5.png";
import assess6 from "../img/assess6.png";
import info1 from "../img/info1.png";
import info2 from "../img/info2.png";

const router = useRouter();
const goReport = () => {
  router.push("/home/reportlist");
};

const doctors = [
  { img: doctor1, name: "刘长胜", title: "主任医师" },
  { img: doctor2, name: "孙鹿", title: "主任医师" },
  { img: doctor3, name: "吕文达", title: "主任医师" },
  { img: doctor4, name: "李若辰", title: "主任医师" },
  { img: doctor5, name: "张石凡", title: "主任医师" },
  { img: doctor6, name: "赵桂凤", title: "副主任医师" },
  { img: doctor7, name: "李文", title: "主任医师" },
  { img: doctor8, name: "吴晓梦", title: "主任医师" },
];

const assesses = [assess1, assess2, assess3, assess4, assess5, assess6];

const articles = [
  {
    img: info1,
    title: "查出肺结核，我是不是要得肺癌了？",
    desc: "肺结核一定会导致肺癌吗？",
    comments: 3699,
  },
  {
    img: info2,
    title: "体检发现甲状腺结节，怎么办？",
    desc: "日常需注意什么？",
    comments: 4256,
  },
];
</script>

<style scoped>
.home {
  width: 100%;
  background-color: #f9f9f9;
}
.top {
  height: 10vh;
  background-color: aquamarine;
  display: flex;
  justify-content: space-between;
  font-size: 20px;
  margin: 2vh;
  position: fixed;
  top: 0;
  width: 93vw;
}
.city {
  display: flex;
  align-items: center;
  gap: 2vw;
}
.top p {
  line-height: 10vh;
  font-size: 22px;
  margin: 0;
}
.message {
  margin-left: auto;
  font-size: 28px;
}
.content {
  margin-top: 13vh;
  padding-bottom: 14vh;
}
.logo-box {
  height: 15vh;
  margin: 2vh;
}
.logo-box img {
  width: 100%;
  height: 100%;
  display: block;
}
.menu-box {
  margin-bottom: 2vh;
}
.section {
  width: 100%;
  background-color: #fff;
  margin-bottom: 2vh;
}
.section-title {
  height: 10vw;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 4vw;
  border-bottom: 1px solid #f0f0f0;
}
.section-title p {
  font-size: 4vw;
  border-left: 2px solid #127a90;
  padding-left: 2vw;
}
.section-title span {
  color: #666;
  font-size: 3vw;
}
.report-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 4vw;
}
.report-row p {
  font-size: 4vw;
}
.report-btn {
  background-color: #127a90;
  border: none;
  color: #fff;
  font-size: 4vw;
  border-radius: 2vw;
  padding: 2vw 4vw;
}
.report-btn:hover {
  background-color: #127a90;
  color: #fff;
}
.doctor-grid {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  padding: 4vw;
}
.doctor {
  width: 22%;
  text-align: center;
  margin-bottom: 4vw;
}
.doctor img {
  width: 14vw;
  height: 14vw;
  border-radius: 7vw;
  display: block;
  margin: 0 auto;
}
.doctor-name {
  font-size: 4vw;
  margin-top: 2vw;
}
.doctor-title {
  font-size: 3vw;
  color: #888;
  margin-top: 1vw;
}
.assess-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 4vw;
  padding: 4vw;
}
.assess-grid img {
  width: 46%;
  height: auto;
  display: block;
  border-radius: 2vw;
}
.news-item {
  display: flex;
  gap: 3vw;
  padding: 4vw;
  border-bottom: 1px solid #f0f0f0;
}
.news-item:last-child {
  border-bottom: none;
}
.news-item img {
  width: 30vw;
  height: auto;
  display: block;
  border-radius: 2vw;
}
.news-text {
  width: 59vw;
}
.news-title {
  font-size: 4vw;
}
.news-desc {
  font-size: 3vw;
  color: #999;
  margin-top: 2vw;
}
.news-comment {
  font-size: 3vw;
  color: #999;
  text-align: right;
  margin-top: 2vw;
}
</style>
