<script setup>
import { computed, ref, reactive } from 'vue'
import { ElDialog, ElMessage } from 'element-plus'
import 'element-plus/es/components/dialog/style/css.mjs'
import { todoApi } from '@/api'
import { required, useForm } from '@/utils/forms'
import { formatTime } from '@/utils/time'

const props = defineProps({
  mode: { type: String, required: true },
  todo: { type: Object, default: () => ({}) }
})
const emit = defineEmits(['close', 'saved'])
const visible = ref(true)
const mode = ref(props.mode)
const titles = { create: '新增待办', edit: '编辑待办', detail: '待办详情', remove: '删除待办' }
const editing = computed(() => mode.value === 'create' || mode.value === 'edit')
const form = reactive({ title: props.todo.title || '', content: props.todo.content ?? '' })
const { formRef, submit, submitting, submitError } = useForm()
const titleInput = ref(null)

const rules = {
  title: [required('标题'), { max: 64, message: '标题最多 64 个字符', trigger: 'blur' }],
  content: [{
    validator: (_, value, done) => {
      // MySQL TEXT 的上限按字节计算，一个汉字可能占多个字节。
      if (new TextEncoder().encode(value).length > 65535) return done(new Error('内容过长，请缩短后重试'))
      done()
    },
    trigger: 'blur'
  }]
}

function save() {
  submit(async () => {
    const { id } = props.todo
    if (mode.value === 'create') {
      await todoApi.create(form)
      ElMessage.success('已新增待办')
    } else if (mode.value === 'edit') {
      // 保留空字符串，让 MyBatis 可以清空已有内容。
      await todoApi.update({ id, ...form })
      ElMessage.success('待办已更新')
    } else {
      await todoApi.remove(id)
      ElMessage.success('待办已删除')
    }

    visible.value = false
    emit('saved', mode.value)
  })
}
</script>

<template>
  <el-dialog v-model="visible" :title="titles[mode]" class="todo-dialog" width="500px"
    align-center :close-on-click-modal="false" :show-close="!submitting"
    :close-on-press-escape="!submitting" @closed="emit('close')" @opened="titleInput?.focus()">
    <div v-if="mode === 'detail'" class="detail">
      <span class="status" :class="{ done: todo.status === 1 }">
        {{ todo.status === 1 ? '已完成' : '未完成' }}
      </span>
      <h3>{{ todo.title }}</h3>
      <p>{{ todo.content || '暂无内容' }}</p>
      <div class="time">创建时间　{{ formatTime(todo.createTime) }}</div>
      <div class="time">更新时间　{{ formatTime(todo.updateTime) }}</div>
      <div class="actions">
        <el-button @click="visible = false">关闭</el-button>
        <el-button type="primary" @click="mode = 'edit'">编辑待办</el-button>
      </div>
    </div>

    <el-form v-else ref="formRef" :model="form" :rules="rules" label-position="top"
      hide-required-asterisk :disabled="submitting" @submit.prevent="save">
      <template v-if="editing">
        <el-form-item label="标题" prop="title">
          <el-input ref="titleInput" v-model.trim="form.title" placeholder="要做什么？"
            maxlength="64" show-word-limit />
        </el-form-item>
        <el-form-item label="内容（选填）" prop="content">
          <el-input v-model="form.content" type="textarea" placeholder="补充一些细节…" :rows="5" />
        </el-form-item>
      </template>
      <p v-else class="confirm-text">确定删除「{{ todo.title }}」吗？删除后无法恢复。</p>
      <p v-if="submitError" role="alert" class="form-error">{{ submitError }}</p>
      <div class="actions">
        <el-button @click="visible = false">取消</el-button>
        <el-button native-type="submit" :type="editing ? 'primary' : 'danger'" :loading="submitting">
          {{ mode === 'create' ? '添加待办' : editing ? '保存修改' : '确认删除' }}
        </el-button>
      </div>
    </el-form>
  </el-dialog>
</template>

<style>
.el-dialog.todo-dialog { border-radius: 20px; padding: 26px; max-width: calc(100vw - 30px); max-height: 90dvh; overflow: auto; }
.todo-dialog .el-dialog__title { font-size: 20px; font-weight: 650; }
.todo-dialog .el-dialog__header { padding-bottom: 24px; }
.todo-dialog .el-dialog__headerbtn { top: 12px; right: 10px; }
.todo-dialog .actions { margin-top: 24px; }
.todo-dialog .confirm-text, .todo-dialog .detail { overflow-wrap: anywhere; }
.todo-dialog .confirm-text { margin-bottom: 18px; line-height: 1.9; font-size: 15px; }
.todo-dialog h3 { font-size: 20px; margin: 14px 0 8px; color: var(--ink); }
.todo-dialog .detail p { white-space: pre-wrap; line-height: 1.8; margin-bottom: 22px; max-height: 40vh; overflow: auto; }
.todo-dialog .time { color: var(--secondary); font-size: 13px; margin-top: 4px; }
</style>
