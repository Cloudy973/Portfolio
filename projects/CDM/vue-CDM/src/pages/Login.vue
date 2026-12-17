<template>
  <el-form
    ref="ruleFormRef"
    style="max-width: 600px"
    :model="ruleForm"
    status-icon
    :rules="rules"
    label-width="auto"
    class="demo-ruleForm"
  >
    <el-form-item label="角色">
      <el-select v-model="user.role" placeholder="">
        <el-option
          v-for="item in role"
          :label="item.name"
          :value="item.value"
        ></el-option>
      </el-select>
    </el-form-item>
    <el-form-item label="账号">
      <el-input v-model="user.account" />
    </el-form-item>
    <el-form-item label="密码">
      <el-input v-model="user.password" type="password" />
    </el-form-item>

    <el-form-item>
      <el-button type="primary" @click="submitForm(ruleFormRef)">
        Submit
      </el-button>
      <el-button @click="resetForm(ruleFormRef)">Reset</el-button>
    </el-form-item>
  </el-form>
</template>

<script setup>
import { reactive, ref } from "vue";
import { useRouter } from "vue-router";

const ruleFormRef = ref();
const router = useRouter();

const user = reactive({
  role: "",
  account: "",
  password: "",
});

const role = [
  {
    name: "居民",
    value: "resident",
  },
  {
    name: "家属/照护者",
    value: "carer",
  },
  {
    name: "家庭医生",
    value: "familyDoctor",
  },
  {
    name: "专科医生",
    value: "specialist",
  },
];

const rules = reactive({
  //   pass: [{ validator: validatePass, trigger: "blur" }],
  //   checkPass: [{ validator: validatePass2, trigger: "blur" }],
  //   age: [{ validator: checkAge, trigger: "blur" }],
});

const submitForm = (formEl) => {
  //   if (!formEl) return;
  //   formEl.validate((valid) => {
  //     if (valid) {
  //       console.log("submit!");
  //     } else {
  //       console.log("error submit!");
  //     }
  //   });
  router.push("home");
};

const resetForm = (formEl) => {
  if (!formEl) return;
  formEl.resetFields();
};
</script>
