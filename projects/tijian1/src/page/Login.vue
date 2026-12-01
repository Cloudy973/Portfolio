<template>
    <div class="wrapper">
        <p>
            体检预约-登录
        </p >
        <div class="form">
            <el-input class="input" placeholder="输入手机号" v-model="user.tel"></el-input>
             <el-input class="input" type="password" show-password placeholder="输入登录密码"
                v-model="user.password" @keyup.enter="user.tel.length != 11 ? ElMessage.warning('请输入 11 位手机号') : user.password == '' ? ElMessage.warning('请输入登录密码') : $router.push('/home')"></el-input>
             <div class="content">
                <RouterLink class="a" to="/reg">注册</RouterLink>
                <span class="a">忘记密码？</span>
             </div>
             <el-button class="input" color="#008899" @click="user.tel.length != 11 ? ElMessage.warning('请输入 11 位手机号') : user.password == '' ? ElMessage.warning('请输入登录密码') : $router.push('/home')">登录</el-button>
        </div>
        <!-- 底部的客服信息 -->
        <div class="footer">
            <div class="line-box">
                <div class="line"></div>
                <p>有疑问请联系客服</p >
                <div class="line"></div>
            </div>
            <p class="tel">4008-XXX-XXX</p >
        </div>
    </div>
    </template>
    
    <script setup>
import { reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
const router = useRouter()
const user = reactive({
    tel: "",
    password: "",
})</script>
<style scoped>
.content{
    display:flex;
    justify-content: space-between;
    width: 87%;
    margin-left: 20px;
    margin-top: 10px;
}
.a{
    font-size:3.3vw;
    color:#2D727E;
    text-decoration: none;
}
.input{
    margin-left: 20px;
    margin-top: 15px;
    height: 20%;
    width: 87%;
}
.wrapper{
    width:100vw;
    height: 100vh;
    overflow-y: auto;
    background-image: linear-gradient(45deg, #266C9F, #266C9F, #7EB059);
}
p{
    color: white;
    font-size: 9.5vw;
    text-align: center;
    padding-top: 13vh;
    padding-bottom: 2vh;
}
.form{
    background-color: white;
    padding-top: 20px;
    width: 86vw;
    height: 40vh;
    margin: auto;
    border-radius: 2vh;
    }
.footer{
    width: 86vw;
    margin: 0 auto;
    margin-top: 12vw;
    font-size: 3.8vw;
}
.line-box{
    width: 100%;
    display: flex;
    align-items: center;
    justify-content: space-between;
}
.line-box p{
    font-size: 3.8vw;
    padding: 0;
    margin: 0;
}
.line{
    width: 22vw;
    height: 1px;
    background-color: #FFF;
}
.footer .tel{
    font-size: 3.8vw;
    padding: 0;
    margin-top: 2vw;
}
</style>