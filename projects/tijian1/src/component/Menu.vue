<template>
  <div style="margin: 0 2vh">
    <el-row :gutter="6">
      <el-col :span="12">
        <el-card style="--el-card-padding: 13px">
          <el-row>
            <el-col style="" :span="6">
              <img src="../img/menu01.png" alt="" />
            </el-col>
            <el-col style="" :span="18">
              <p>免费咨询</p>
              <p style="font-size: 13px">新型冠状病毒肺炎</p>
            </el-col>
          </el-row>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card style="--el-card-padding: 13px">
          <el-row :gutter="6">
            <el-col style="" :span="6">
              <img src="../img/menu02.png" alt="" />
            </el-col>
            <el-col style="" :span="18">
              <p>网络问诊</p>
              <p style="font-size: 13px">图文视频网络咨询</p>
            </el-col>
          </el-row>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card style="--el-card-padding: 13px">
          <el-row :gutter="6">
            <el-col style="" :span="6">
              <img src="../img/menu03.png" alt="" />
            </el-col>
            <el-col style="" :span="18">
              <p>e心门诊</p>
              <p style="font-size: 13px">复旦医科大学专家</p>
            </el-col>
          </el-row>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card style="--el-card-padding: 13px">
          <el-row :gutter="6">
            <el-col style="" :span="6">
              <img src="../img/menu04.png" alt="" />
            </el-col>
            <el-col style="" :span="18">
              <p>慢病管理</p>
              <p style="font-size: 13px">血压血糖健康管理</p>
            </el-col>
          </el-row>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card style="--el-card-padding: 13px">
          <el-row :gutter="6">
            <el-col style="" :span="6">
              <img src="../img/menu05.png" alt="" />
            </el-col>
            <el-col style="" :span="18">
              <p>上门护理</p>
              <p style="font-size: 13px">网上购买上门服务</p>
            </el-col>
          </el-row>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card style="--el-card-padding: 13px" @click="goAppointment">
          <el-row :gutter="6">
            <el-col style="" :span="6">
              <img src="../img/menu06.png" alt="" />
            </el-col>
            <el-col style="" :span="18">
              <p>团检预约</p>
              <p style="font-size: 13px">团体体检套餐定制</p>
            </el-col>
          </el-row>
        </el-card>
      </el-col>

    </el-row>
  </div>
</template>
<script setup>
import { useRouter } from "vue-router";

const router = useRouter();
const goAppointment = () => {
  router.push("/home/appointment");
};
</script>
<style scoped>
.card {
}
</style>
