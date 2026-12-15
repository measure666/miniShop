<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { Lock, User } from '@element-plus/icons-vue'
import AuthLayout from '@/components/AuthLayout.vue'
import { userApi } from '@/api'
import { setToken } from '@/utils/request'
import { passwordRules, usernameRules, useForm } from '@/utils/forms'

const router = useRouter()
const form = reactive({ username: history.state?.username || '', password: '' })
const { formRef, submit, submitting, submitError } = useForm()
const rules = { username: usernameRules, password: passwordRules('密码') }

function login() {
  submit(async () => {
    const user = await userApi.login(form)
    if (!user?.token) throw new Error('登录凭据缺失，请重新登录')
    setToken(user.token)
    await router.replace('/todo')
  })
}
</script>

<template>
  <AuthLayout>
    <h1>欢迎回来</h1>
    <p class="intro">登录 MiniShop，继续管理你的待办。</p>
    <el-form ref="formRef" :model="form" :rules="rules" label-position="top"
      hide-required-asterisk :disabled="submitting" @submit.prevent="login">
      <el-form-item label="用户名" prop="username">
        <el-input v-model="form.username" :prefix-icon="User" autocomplete="username"
          placeholder="请输入用户名" clearable />
      </el-form-item>
      <el-form-item label="密码" prop="password">
        <el-input v-model="form.password" :prefix-icon="Lock" type="password" autocomplete="current-password"
          placeholder="请输入密码" show-password />
      </el-form-item>
      <p v-if="submitError" role="alert" class="form-error">{{ submitError }}</p>
      <el-button class="auth-submit login-btn" type="primary" native-type="submit" :loading="submitting">
        登录
      </el-button>
    </el-form>
    <p class="switch-page">还没有账号？<RouterLink to="/register">立即注册</RouterLink></p>
  </AuthLayout>
</template>
