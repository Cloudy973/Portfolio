<template>
  <div style="margin: 5vw">
  <RouterLink to="/login">
    <el-icon style="color: black; font-size: 24px"><ArrowLeft /></el-icon>
  </RouterLink>

  <p class="reg-title" style="margin-top: 10vh; margin-bottom: 5vh; font-size: 8vw">
    欢迎注册
  </p>
  <el-form
    label-width="auto"
    style="max-width: 600px; width: 90vw; margin: auto"
  >
    <el-form-item label="手机号">
      <el-input placeholder="请输入手机号" v-model="user.tel" />
    </el-form-item>

    <el-form-item label="真实姓名">
      <el-input
        placeholder="真实姓名用于查看体检报告"
        v-model="user.realName"
      />
    </el-form-item>

    <el-form-item label="生日">
      <el-date-picker type="date" v-model="user.birthday" />
    </el-form-item>

    <el-form-item label="性别">
      <el-radio value="boy" v-model="user.sex">男</el-radio>
      <el-radio value="girl" v-model="user.sex">女</el-radio>
    </el-form-item>

    <el-form-item label="身份证号">
      <el-input placeholder="请输入身份证号" v-model="user.id" />
    </el-form-item>

    <el-form-item label="密码">
      <el-input
        type="password"
        placeholder="请输入密码"
        v-model="user.password"
      />
    </el-form-item>

    <el-form-item label="确认密码">
      <el-input
        type="password"
        placeholder="请再次输入密码"
        v-model="user.confirmPassword"
      />
    </el-form-item>

    <el-form-item>
      <el-button type="primary" style="width: 100%" @click="addUser"
        >完成</el-button
      >
    </el-form-item>
  </el-form>  
  </div>
</template>
<script setup>
import { reactive } from "vue";
import { useRouter } from "vue-router";
import { ArrowLeft } from "@element-plus/icons-vue";
const router = useRouter();
const user = reactive({
  tel: "",
  realName: "",
  birthday: "",
  sex: "girl",
  id: "",
  password: "",
  confirmPassword: "",
});
const back = () => {};
const addUser = () => {
  console.log(user.tel);
  router.push("/login");
};
</script>
