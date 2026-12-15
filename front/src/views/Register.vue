<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AuthLayout from '@/components/AuthLayout.vue'
import UserFields from '@/components/UserFields.vue'
import { userApi } from '@/api'
import { usernameRules, passwordRules, confirmRules, useForm } from '@/utils/forms'

const router = useRouter()
const form = reactive({ username: '', name: '', phone: '', sex: '', password: '', confirm: '' })
const { formRef, submit, submitting, submitError } = useForm()
const rules = {
  username: usernameRules,
  password: passwordRules('密码'),
  confirm: confirmRules(() => form.password)
}

function register() {
  submit(async () => {
    const { username, name, phone, sex, password } = form
    await userApi.register({ username, name, phone, sex, password })
    ElMessage.success('注册成功，请登录')
    // 只带回用户名，不在网址或存储中保存密码。
    await router.replace({ path: '/login', state: { username } })
  })
}
</script>

<template>
  <AuthLayout>
    <h1>注册账号</h1>
    <p class="intro">创建你的 MiniShop 个人待办清单。</p>
    <el-form ref="formRef" :model="form" :rules="rules" label-position="top"
      hide-required-asterisk :disabled="submitting" @submit.prevent="register">
      <el-form-item label="用户名" prop="username">
        <el-input v-model.trim="form.username" autocomplete="username" placeholder="4 到 32 个字符" />
      </el-form-item>
      <UserFields v-model:name="form.name" v-model:sex="form.sex" v-model:phone="form.phone" />
      <el-form-item label="密码" prop="password">
        <el-input v-model="form.password" type="password" autocomplete="new-password"
          placeholder="6 到 32 个字符" show-password />
      </el-form-item>
      <el-form-item label="确认密码" prop="confirm">
        <el-input v-model="form.confirm" type="password" autocomplete="new-password"
          placeholder="请再次输入密码" show-password />
      </el-form-item>
      <p v-if="submitError" role="alert" class="form-error">{{ submitError }}</p>
      <el-button type="primary" native-type="submit" class="auth-submit" :loading="submitting">注册</el-button>
    </el-form>
    <p class="switch-page">已有账号？<RouterLink to="/login">去登录</RouterLink></p>
  </AuthLayout>
</template>
