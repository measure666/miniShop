<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { userApi } from '@/api'
import { clearToken, getToken } from '@/utils/request'
import { confirmRules, passwordRules, useForm } from '@/utils/forms'

const router = useRouter()
const form = reactive({ oldPassword: '', newPassword: '', confirm: '' })
const { formRef, submitting, submitError, submit } = useForm()
const rules = {
  oldPassword: passwordRules('原密码'),
  newPassword: passwordRules('新密码'),
  confirm: confirmRules(() => form.newPassword)
}

function changePassword() {
  submit(async () => {
    const { oldPassword, newPassword } = form
    const currentToken = getToken()
    await userApi.changePassword({ oldPassword, newPassword })
    if (getToken() !== currentToken) return
    clearToken()
    ElMessage.success('密码已修改，请重新登录')
    await router.replace('/login')
  })
}
</script>

<template>
  <el-form ref="formRef" :model="form" :rules="rules" label-position="top"
    hide-required-asterisk :disabled="submitting" @submit.prevent="changePassword">
    <el-form-item label="原密码" prop="oldPassword">
      <el-input v-model="form.oldPassword" type="password" show-password
        placeholder="请输入原密码" autocomplete="current-password" />
    </el-form-item>
    <el-form-item label="新密码" prop="newPassword">
      <el-input v-model="form.newPassword" type="password" show-password
        placeholder="6 到 32 个字符" autocomplete="new-password" />
    </el-form-item>
    <el-form-item label="确认新密码" prop="confirm">
      <el-input v-model="form.confirm" type="password" show-password
        placeholder="请再次输入新密码" autocomplete="new-password" />
    </el-form-item>
    <p v-if="submitError" role="alert" class="form-error">{{ submitError }}</p>
    <div class="actions">
      <span>修改后需要重新登录</span>
      <el-button type="primary" native-type="submit" :loading="submitting">修改密码</el-button>
    </div>
  </el-form>
</template>

<style scoped>
.actions { justify-content: space-between; }
.actions span { color: var(--secondary); font-size: 13px; }
</style>
