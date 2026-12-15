import { ref } from 'vue'
import { errorMessage } from './request'

export function required(label) {
  return { required: true, whitespace: true, message: label + '不能为空', trigger: 'blur' }
}

export const usernameRules = [
  required('用户名'),
  { min: 4, max: 32, message: '用户名应为 4 到 32 个字符', trigger: 'blur' }
]

export function passwordRules(label) {
  return [
    required(label),
    { min: 6, max: 32, message: label + '应为 6 到 32 个字符', trigger: 'blur' }
  ]
}

export function confirmRules(getPassword) {
  return [
    required('确认密码'),
    {
      validator: (_, value, done) => {
        if (value !== getPassword()) return done(new Error('两次输入的密码不一致'))
        done()
      },
      trigger: 'blur'
    }
  ]
}

// 每个表单独立管理验证、重复提交与接口错误。
export function useForm() {
  const formRef = ref(null)
  const submitting = ref(false)
  const submitError = ref('')

  async function submit(action) {
    if (submitting.value) return
    submitting.value = true
    submitError.value = ''
    try {
      const valid = await formRef.value.validate().catch(() => false)
      if (valid) await action()
    } catch (error) {
      submitError.value = errorMessage(error)
    } finally {
      submitting.value = false
    }
  }

  return { formRef, submitting, submitError, submit }
}
