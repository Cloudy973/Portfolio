<template>
  <div class="page">
    <Header title="用户体检预约" />
    <section>
      <img class="banner" src="../img/yuyue.png" alt="体检预约" />
      <p class="buttons">
        <img
          src="../img/benrenyuyue.png"
          alt="本人预约"
          @click="jump('/home/hospital')"
        />
        <img
          src="../img/jiashuyuyue.png"
          alt="家属预约"
          @click="jump('/home/hospital')"
        />
      </p>
    </section>
  </div>
</template>

<script setup>
import { useRouter } from "vue-router";
import Header from "@/component/Header.vue";

const router = useRouter();
const jump = (path) => {
  router.push(path);
};
</script>

<style scoped>
.page {
  background-color: #fff;
  border-bottom: 1px solid #e9e9e9;
  padding-bottom: 14vh;
}
section {
  width: 100%;
}
section .banner {
  width: 100vw;
  display: block;
}
section .buttons {
  box-sizing: border-box;
  padding: 0 4vw;
  margin-top: 10vw;
  display: flex;
  justify-content: space-between;
}
section .buttons img {
  width: 44vw;
  border-radius: 2vw;
  display: block;
}
</style>
