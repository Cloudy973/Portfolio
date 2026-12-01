<template>
  <div class="page">
    <Header title="选择体检套餐" />

    <div class="setmeal">
      <el-card
        v-for="(item, index) in packages"
        :key="index"
        body-style="padding: 0"
        style="
          width: 93vw;
          margin: 0 auto 4vw;
          border-radius: 1vw;
        "
      >
        <div class="item">
          <div class="item-left" @click="jump('/home/selectdate')">
            <p class="meal-name">{{ item.name }}</p>
            <p>{{ item.desc }}</p>
          </div>
          <div class="item-right" @click="toggle(index)">
            <p>详情</p>
            <el-icon>
              <ArrowUp v-if="openIndex === index" />
              <ArrowDown v-else />
            </el-icon>
          </div>
        </div>
        <div v-show="openIndex === index" class="item-content">
          <table>
            <tbody>
              <tr>
                <th>检查项目</th>
                <th>检查内容</th>
                <th>检查意义</th>
              </tr>
              <tr v-for="(row, rowIndex) in detailRows" :key="rowIndex">
                <td v-for="(cell, cellIndex) in row" :key="cellIndex">
                  {{ cell }}
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref } from "vue";
import { useRouter } from "vue-router";
import { ArrowDown, ArrowUp } from "@element-plus/icons-vue";
import Header from "@/component/Header.vue";

const router = useRouter();
const jump = (path) => {
  router.push(path);
};

const openIndex = ref(-1);
const toggle = (index) => {
  openIndex.value = openIndex.value === index ? -1 : index;
};

const packages = [
  { name: "男士套餐", desc: "普通男士客户-基础套餐" },
  { name: "男士套餐", desc: "普通男士客户-脑血管系统" },
  { name: "男士套餐", desc: "普通男士客户-肝病检查" },
];

const detailRows = [
  [
    "一般检查",
    "血压、身高、体重、腰围、臀围。",
    "通过仪器测定人体基本健康指标。",
  ],
  [
    "血常规",
    "血常规24项: 中性粒细胞计数绝对值、红细胞压值、血小板比容、单核细胞计数百分比、平均血小板体积、大血小板比例、嗜碱性粒细胞计数百分比、平均血红蛋白含量等。",
    "临床三大常规检测之一，是最基本的血液检验。通过观察血细胞的数量变化及形态分布，从而判断血液状况及相关疾病。",
  ],
  [
    "尿常规",
    "尿维生素C测定、尿比重测定、尿液酮体测定、尿胆红素测定、尿亚硝酸盐测定、尿液颜色、尿白细胞计数、尿蛋白定性、尿液镜检、尿葡萄糖测定、尿液隐血、尿液酸碱度、尿液清晰度、尿胆原。",
    "临床三大常规检测之一，可反映机体的代谢状况，是很多疾病诊断的重要指标。",
  ],
];
</script>

<style scoped>
.page {
  background-color: #f9f9f9;
  border-bottom: 1px solid #e9e9e9;
  padding-bottom: 14vh;
}
.setmeal {
  width: 100%;
  margin-top: 10vw;
}
.setmeal .item {
  width: 100%;
  height: 20vw;
  color: #555;
  display: flex;
  align-items: center;
}
.setmeal .item .item-left {
  width: 78%;
  height: 20vw;
  border-right: solid 1px #eee;
  box-sizing: border-box;
  padding-left: 12vw;
  display: flex;
  flex-direction: column;
  justify-content: center;
}
.setmeal .item .item-left .meal-name {
  font-size: 4vw;
}
.setmeal .item .item-left p {
  font-size: 4vw;
  margin-top: 1vw;
}
.setmeal .item .item-right {
  width: 22%;
  display: flex;
  justify-content: center;
  align-items: center;
}
.setmeal .item .item-right p {
  font-size: 4vw;
  margin-right: 2vw;
}
.setmeal .item .item-right .el-icon {
  font-size: 4vw;
  color: #555;
}
.setmeal .item-content {
  width: 100%;
  background-color: #fff;
}
.setmeal .item-content table {
  font-size: 4vw;
  width: 100%;
  color: #555;
}
.setmeal .item-content table tr {
  display: flex;
}
.setmeal .item-content table tr td,
.setmeal .item-content table tr th {
  width: 33%;
}
.setmeal .item-content table tr th {
  text-align: center;
  background-color: #eee;
  height: 10vw;
  line-height: 10vw;
}
.setmeal .item-content table tr td {
  border: solid 1px #efefef;
  box-sizing: border-box;
  padding: 2vw;
}
</style>
