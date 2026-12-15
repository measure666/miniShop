<script setup>
import { required } from '@/utils/forms'

const name = defineModel('name', { required: true, type: String })
const phone = defineModel('phone', { required: true, type: String })
const sex = defineModel('sex', { required: true, type: String })

const nameRules = [required('姓名'), { max: 32, message: '姓名最多 32 个字符', trigger: 'blur' }]
const phoneRules = [
  required('手机号'),
  { pattern: /^[0-9]{11}$/, message: '手机号必须为 11 位数字', trigger: 'blur' }
]
const sexRules = [{ required: true, message: '请选择性别', trigger: 'change' }]
</script>

<template>
  <div class="identity-fields">
    <el-form-item label="姓名" prop="name" :rules="nameRules">
      <el-input v-model.trim="name" autocomplete="name" maxlength="32" placeholder="请输入姓名" />
    </el-form-item>
    <el-form-item label="性别" prop="sex" :rules="sexRules">
      <el-radio-group v-model="sex" aria-label="性别">
        <el-radio-button value="男">男</el-radio-button>
        <el-radio-button value="女">女</el-radio-button>
      </el-radio-group>
    </el-form-item>
  </div>
  <el-form-item label="手机号" prop="phone" :rules="phoneRules">
    <el-input v-model.trim="phone" type="tel" autocomplete="tel" inputmode="numeric"
      maxlength="11" placeholder="请输入 11 位手机号" />
  </el-form-item>
</template>

<style scoped>
.identity-fields { display: grid; grid-template-columns: 1fr 126px; gap: 18px; }
.el-radio-group { display: flex; width: 100%; flex-wrap: nowrap; }
.el-radio-button { flex: 1; }
.el-radio-group :deep(.el-radio-button__inner) {
  width: 100%; height: var(--field-height); display: grid; place-items: center; padding: 0;
}
@media (max-width: 390px) {
  .identity-fields { grid-template-columns: 1fr 98px; gap: 12px; }
}
</style>
