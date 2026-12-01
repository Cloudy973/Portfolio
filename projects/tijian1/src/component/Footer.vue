<template>
  <div style="position: fixed; bottom: 0; height: 10vh; width: 100vw">
    <div class="bottom">
      <div @click="jump('/home/his')">
        <p>
          <el-icon>
            <House />
          </el-icon>
        </p>
        <p>云医院</p>
      </div>
      <div @click="jump('/home/shop')">
        <p>
          <el-icon>
            <HomeFilled />
          </el-icon>
        </p>
        <p>商城</p>
      </div>
      <div @click="jump('/home/found')">
        <p>
          <el-icon>
            <Search />
          </el-icon>
        </p>
        <p>发现</p>
      </div>
      <div @click="jump('/home/center')">
        <p>
          <el-icon>
            <Avatar />
          </el-icon>
        </p>
        <p>我</p>
      </div>
    </div>
  </div>
</template>
<script setup>
import { HomeFilled, House, Search, Avatar } from "@element-plus/icons-vue";
import { useRouter } from "vue-router";
const router = useRouter();
const jump = (url) => {
  router.push(url);
};
</script>
<style>
.bottom {
  display: flex;
  justify-content: space-around;
  height: 100%;
  color: #999;
  align-items: center;
}
.bottom > div {
  display: flex;
  flex-direction: column;
  width: 20vw;
  text-align: center;
  height: 5vh;
}
</style>
