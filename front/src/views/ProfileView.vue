<script setup>
import { reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import PasswordForm from '@/components/PasswordForm.vue'
import UserFields from '@/components/UserFields.vue'
import { userApi } from '@/api'
import { getToken, userInfo } from '@/utils/request'
import { useForm } from '@/utils/forms'

const form = reactive({ name: '', phone: '', sex: '' })
const { formRef, submitting, submitError, submit } = useForm()

function resetInfo() {
  const { name, phone, sex } = userInfo.value
  Object.assign(form, { name, phone, sex })
  submitError.value = ''
  formRef.value?.clearValidate()
}

resetInfo()

function saveInfo() {
  submit(async () => {
    const changes = { ...form }
    const token = getToken()
    await userApi.updateInfo(changes)
    if (token !== getToken()) return
    Object.assign(userInfo.value, changes)
    ElMessage.success('个人信息已保存')
  })
}
</script>

<template>
  <main class="container page">
    <div class="page-title">
      <h1>个人中心</h1>
      <RouterLink to="/todo" class="back-link"><ArrowLeft />返回待办</RouterLink>
    </div>
    <div class="profile-grid">
      <section class="panel">
        <h2>基本信息</h2>
        <div class="identity">
          <div class="avatar">{{ Array.from(userInfo.name || '')[0] }}</div>
          <div>
            <strong>{{ userInfo.username }}</strong>
            <p>用户 ID&ensp;{{ userInfo.id }}</p>
          </div>
        </div>
        <el-form ref="formRef" :model="form" label-position="top" hide-required-asterisk
          :disabled="submitting" @submit.prevent="saveInfo">
          <UserFields v-model:name="form.name" v-model:phone="form.phone" v-model:sex="form.sex" />
          <p v-if="submitError" role="alert" class="form-error">{{ submitError }}</p>
          <div class="actions">
            <el-button @click="resetInfo">重置</el-button>
            <el-button type="primary" :loading="submitting" native-type="submit">保存修改</el-button>
          </div>
        </el-form>
      </section>
      <section class="panel">
        <h2>修改密码</h2>
        <PasswordForm />
      </section>
    </div>
  </main>
</template>

<style scoped>
.profile-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 24px; }
.panel { padding: 32px; display: flex; flex-direction: column; min-width: 0; }
h2 { margin-bottom: 24px; }
.identity { display: flex; gap: 14px; align-items: center; padding: 16px; border-radius: 12px; background: #f6f5ff; margin-bottom: 24px; }
.avatar { width: 48px; height: 48px; font-size: 20px; background: #e7e1ff; }
.identity strong { font-size: 16px; overflow-wrap: anywhere; }
.identity p { color: var(--secondary); }
.profile-grid :deep(form) { display: flex; flex-direction: column; flex: 1; }
.profile-grid :deep(.actions) { margin-top: auto; padding-top: 8px; }
.back-link { color: var(--accent); display: flex; align-items: center; gap: 5px; }
.back-link svg { width: 15px; }
@media (max-width: 900px) {
  .panel { padding: 22px; }
  .profile-grid { gap: 16px; }
}
@media (max-width: 780px) {
  .profile-grid { grid-template-columns: 100%; }
}
</style>
