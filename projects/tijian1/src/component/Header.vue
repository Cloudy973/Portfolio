<template>
  <header class="page-header">
    <el-icon class="back" @click="back"><ArrowLeft /></el-icon>
    <p>{{ title }}</p>
    <div class="holder"></div>
  </header>
  <div class="top-ban"></div>
</template>

<script setup>
import { ArrowLeft } from "@element-plus/icons-vue";

defineProps({
  title: {
    type: String,
    default: "",
  },
});

const back = () => {
  window.history.go(-1);
};
</script>

<style scoped>
.page-header {
  position: fixed;
  left: 0;
  top: 0;
  width: 100%;
  height: 16vw;
  background-color: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-sizing: border-box;
  padding: 0 4vw;
}
.page-header .back {
  font-size: 7vw;
  color: #333;
}
.page-header p {
  font-size: 4vw;
  color: #333;
}
.page-header .holder {
  width: 7vw;
  height: 7vw;
}
.top-ban {
  width: 100%;
  height: 16vw;
}
</style>
