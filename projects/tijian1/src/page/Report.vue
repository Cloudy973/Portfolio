<template>
  <div class="page">
    <Header title="体检报告" />

    <nav class="report-nav">
      <div :class="{ active: activeTab === 0 }" @click="activeTab = 0">
        总检结论
      </div>
      <div :class="{ active: activeTab === 1 }" @click="activeTab = 1">
        报告详情
      </div>
    </nav>

    <div class="report-body">
      <div v-show="activeTab === 0">
        <div class="item">
          <div class="title">异常项</div>
          <div class="item-list">
            <div v-for="row in abnormalRows" :key="row.name">
              <div class="indications">
                <div class="left">
                  <div>异</div>
                  <p>{{ row.name }}</p>
                </div>
                <div class="right">
                  <p>{{ row.value }}</p>
                  <p>{{ row.range }}</p>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="item">
          <div class="title">一、尊敬的顾客，您本次体检结论如下：</div>
          <div class="item-list">
            <div
              v-for="item in conclusionTitles"
              :key="item"
              class="conclusion-title"
            >
              {{ item }}
            </div>
          </div>
        </div>

        <div class="item">
          <div class="title">二、尊敬的顾客，您本次体检建议信息日下：</div>
          <div class="item-list">
            <div
              v-for="item in suggestions"
              :key="item.title"
              class="conclusion-content"
            >
              <p class="suggestion-title">{{ item.title }}</p>
              <p>{{ item.content }}</p>
            </div>
          </div>
        </div>
      </div>

      <div v-show="activeTab === 1">
        <div v-for="group in detailGroups" :key="group.title" class="item">
          <div class="title">{{ group.title }}</div>
          <div class="item-list">
            <template v-if="group.type === 'desc'">
              <div v-for="row in group.rows" :key="row.name">
                <div class="indications-type-4">
                  <div>
                    <p>{{ row.name }}</p>
                  </div>
                  <div>
                    <p>{{ row.value }}</p>
                  </div>
                </div>
              </div>
            </template>
            <template v-else>
              <div v-for="row in group.rows" :key="row.name">
                <div class="indications">
                  <div class="left">
                    <div v-if="row.flag">异</div>
                    <p>{{ row.name }}</p>
                  </div>
                  <div class="right">
                    <p>{{ row.value }}</p>
                    <p v-if="row.range">{{ row.range }}</p>
                  </div>
                </div>
              </div>
            </template>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from "vue";
import Header from "@/component/Header.vue";

const activeTab = ref(0);

const abnormalRows = [
  { name: "收缩压", value: "149", range: "正常值范围：<140" },
  { name: "白细胞计数", value: "3.56 10^9/L", range: "正常值范围：4-10" },
];

const conclusionTitles = ["1、超重", "2、血压增高", "3、血常规异常"];

const suggestions = [
  {
    title: "1、超重",
    content:
      "您的体重指标属超重。体内脂肪过度增加，使体重超过正常范围，可引起高血压、高血脂、糖尿病、冠心病以及免疫功能降低等并发症。 建议: 合理膳食，以低盐、低脂、高纤维为原则；三餐定时，不吃零食；根据自身情况适量运动，以消耗体内脂肪，维持正常体重。",
  },
  {
    title: "2、血压增高",
    content:
      "此次检测血压增高，已经达到高血压的诊断标准，建议就诊心血管内科进一步明确高血压诊断，积极控制好血压。低盐、低脂、低胆固醇饮食。 戒烟酒，避免情绪激动，长期过度紧张工作或劳累，保存心境平和，保证充足睡眠。定期到医院系统复查，预防并发症。",
  },
  {
    title: "3、血常规异常",
    content:
      "此次检测白细胞减少，将会导致免疫功能的下降。建议就诊做进一步诊断。 同时注意：胆固醇高不要吃油的，甜的，多吃水果和蔬菜，多吃富含蛋白质的食物，如牛奶和豆奶。注意锻炼，坚持每天三次，超过10分钟，中等强度，每周锻炼不少于5次。",
  },
];

const detailGroups = [
  {
    title: "一般检测",
    rows: [
      { name: "收缩压", value: "149", range: "正常值范围：<140", flag: true },
      { name: "舒张压", value: "90", range: "正常值范围：<90" },
      { name: "身高", value: "177.00 cm" },
      { name: "体重", value: "80 kg" },
    ],
  },
  {
    title: "血常规",
    rows: [
      {
        name: "白细胞计数",
        value: "3.56 10^9/L",
        range: "正常值范围：4-10",
        flag: true,
      },
      {
        name: "红细胞压值",
        value: "47.4 %",
        range: "正常值范围：36-50",
      },
      {
        name: "淋巴细胞计数百分比",
        value: "19.03 %",
        range: "正常值范围：18.3-47.9",
      },
      {
        name: "单核细胞计数百分比",
        value: "8.00 %",
        range: "正常值范围：4.2-15.2",
      },
      {
        name: "嗜酸性粒细胞计数百分比",
        value: "1.20 %",
        range: "正常值范围：0.2-7.6",
      },
    ],
  },
  {
    title: "尿常规",
    rows: [
      { name: "尿白细胞", value: "- /ul", range: "正常值范围：-" },
      { name: "尿亚硝酸盐", value: "-", range: "正常值范围：阴性" },
      { name: "尿液酸碱度", value: "6.0", range: "正常值范围：5.5-6.5" },
    ],
  },
  {
    title: "妇科检查",
    type: "desc",
    rows: [
      {
        name: "盆腔检查",
        value:
          "盆腔检查结果内容，盆腔检查结果内容，盆腔检查结果内容，盆腔检查结果内容，盆腔检查结果内容，盆腔检查结果内容，盆腔检查结果内容。",
      },
      { name: "乳腺检查", value: "正常" },
      { name: "子宫检查", value: "正常" },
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
.report-nav {
  width: 100%;
  height: 16vw;
  display: flex;
  background-color: #f9f9f9;
  position: fixed;
  left: 0;
  top: 16vw;
}
.report-nav div {
  font-size: 4vw;
  flex: 1;
  height: 14vw;
  box-sizing: border-box;
  text-align: center;
  line-height: 14vw;
  color: #555;
  cursor: pointer;
}
.report-nav div.active {
  border-bottom: solid 2px #137e92;
  color: #137e92;
}
.report-body {
  padding-top: 16vw;
  padding-bottom: 4vw;
}
.item {
  width: 92vw;
  margin: 0 auto;
  margin-top: 3vw;
  margin-bottom: 3vw;
  background-color: #fff;
}
.item .title {
  font-size: 4vw;
  width: 100%;
  min-height: 10vw;
  background-color: #7bafd7;
  line-height: 10vw;
  box-sizing: border-box;
  padding: 2vw 4vw;
  color: #fff;
}
.item .item-list {
  width: 100%;
}
.item .item-list > div {
  border-bottom: solid 1px #eee;
}
.item .item-list > div:last-child {
  border-bottom: none;
}
.indications {
  font-size: 3vw;
  width: 100%;
  height: 14vw;
  padding: 0 3vw;
  display: flex;
  align-items: center;
  color: #333;
  box-sizing: border-box;
}
.indications .left {
  flex: 1;
  display: flex;
}
.indications .left div {
  background-color: #ba634e;
  color: #fff;
  padding: 0vw 1vw;
}
.indications .left p {
  margin-left: 2vw;
}
.indications .right {
  flex: 1;
}
.indications .right p:last-child {
  color: #999;
}
.indications-type-4 {
  font-size: 3vw;
  width: 100%;
  box-sizing: border-box;
  padding: 0 3vw;
  color: #333;
}
.indications-type-4 div {
  margin: 5vw 0;
}
.indications-type-4 div:first-child {
}
.indications-type-4 div:last-child {
  color: #999;
}
.conclusion-title {
  font-size: 4vw;
  width: 100%;
  height: 12vw;
  box-sizing: border-box;
  border-bottom: solid 1px #eee;
  padding: 0 3vw;
  display: flex;
  align-items: center;
  color: #555;
}
.conclusion-title:last-child {
  border-bottom: none;
}
.conclusion-content {
  font-size: 4vw;
  width: 100%;
  box-sizing: border-box;
  border-bottom: solid 1px #eee;
  padding: 4vw 3vw;
  color: #555;
}
.conclusion-content:last-child {
  border-bottom: none;
}
.conclusion-content .suggestion-title {
  font-size: 4vw;
  margin-bottom: 2vw;
}
.conclusion-content p {
  text-indent: 8vw;
  line-height: 2;
}
</style>
