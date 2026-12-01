<template>
  <div class="page">
    <Header title="请您选择体检机构" />

    <div class="hospital">
      <el-card
        v-for="hospital in hospitals"
        :key="hospital.name"
        body-style="padding: 4vw"
        style="
          width: 93vw;
          margin: 0 auto 4vw;
          border-radius: 1vw;
        "
      >
        <p class="hospital-name" @click="jump('/home/setmeal')">
          {{ hospital.name }}
          <el-icon><ArrowRight /></el-icon>
        </p>
        <div class="hospita-info">
          <img :src="hospital.img" :alt="hospital.name" />
          <table>
            <tbody>
              <tr v-for="row in hospital.rows" :key="row[0]">
                <td>{{ row[0] }}</td>
                <td>{{ row[1] }}</td>
              </tr>
            </tbody>
          </table>
        </div>
        <div class="about">
          <el-button class="about-btn">
            <el-icon><Phone /></el-icon>
            联系我们
          </el-button>
          <el-button class="about-btn">
            <el-icon><Location /></el-icon>
            查找位置
          </el-button>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from "vue-router";
import { ArrowRight, Location, Phone } from "@element-plus/icons-vue";
import Header from "@/component/Header.vue";
import hospita1 from "../img/hospita1.png";
import hospita2 from "../img/hospita2.png";

const router = useRouter();
const jump = (path) => {
  router.push(path);
};

const hospitals = [
  {
    name: "沈阳熙康云医院-和平院区",
    img: hospita1,
    rows: [
      ["营业时间", "周一至周五 7:30-15:30 （周六截止12:00）"],
      ["采血截止", "采血截止时间 10:30"],
      ["电话", "52433456"],
      ["地址", "文体路7号世贸大厦商都（五里河茶城）四楼西区"],
    ],
  },
  {
    name: "沈阳熙康云医院-浑南院区",
    img: hospita2,
    rows: [
      ["营业时间", "周一至周六 7:30-11:30"],
      ["采血截止", "10:30"],
      ["电话", "52713658"],
      ["地址", "创新路175号（与智慧大厦交汇处）"],
    ],
  },
];
</script>

<style scoped>
.page {
  background-color: #f9f9f9;
  border-bottom: 1px solid #e9e9e9;
  padding-bottom: 14vh;
}
.hospital {
  width: 100%;
  margin-top: 4vw;
}
.hospital .hospital-name {
  font-size: 4vw;
  box-sizing: border-box;
  padding-left: 2vw;
  border-left: solid 3px #157999;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.hospital .hospital-name .el-icon {
  font-size: 5vw;
  color: #333;
}
.hospita-info {
  width: 100%;
  margin-top: 3vw;
  display: flex;
  justify-content: space-between;
}
.hospita-info img {
  width: 22vw;
  height: 22vw;
}
.hospita-info table {
  font-size: 4vw;
  width: 59vw;
  color: #666;
}
.hospita-info table tr {
  height: 6vw;
}
.hospita-info table td {
  vertical-align: top;
}
.hospita-info table td:first-child {
  width: 18vw;
}
.about {
  display: flex;
  justify-content: flex-end;
  margin-top: 2vw;
}
.about .about-btn {
  font-size: 4vw;
  background-color: #fff;
  width: 30vw;
  height: 8vw;
  border: solid 1px #157999;
  border-radius: 2vw;
  color: #157999;
  margin-left: 2vw;
  padding: 0;
}
.about .about-btn + .about-btn {
  margin-left: 2vw;
}
.about .about-btn:hover {
  background-color: #fff;
  border-color: #157999;
  color: #157999;
}
.about .about-btn .el-icon {
  color: #555;
  margin-right: 1vw;
}
</style>
