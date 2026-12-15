<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElPagination } from 'element-plus'
import { Calendar, Check, Delete, EditPen, Plus, Search } from '@element-plus/icons-vue'
import 'element-plus/es/components/pagination/style/css.mjs'
import TodoDialog from '@/components/TodoDialog.vue'
import { todoApi } from '@/api'
import { errorMessage } from '@/utils/request'
import { formatTime } from '@/utils/time'

const today = new Intl.DateTimeFormat('zh-CN', { month: 'long', day: 'numeric', weekday: 'long' }).format(new Date())
const search = reactive({ title: '', content: '' })
const query = reactive({ page: 1, pageSize: 10, title: '', content: '' })
const filtered = computed(() => Boolean(query.title || query.content))
const records = ref([])
const total = ref(0)
const loading = ref(true)
const loadError = ref('')
const busy = ref(false)
const dialog = ref(null)
let lastRequest = 0

// 分页只使用上一次已提交的搜索条件，避免把输入到一半的条件带到下一页。
async function loadPage(page = query.page) {
  const requestId = ++lastRequest
  query.page = page
  loading.value = true
  loadError.value = ''
  try {
    const { title, content, pageSize } = query
    const result = await todoApi.page({
      page, pageSize, title: title || undefined, content: content || undefined
    })
    if (requestId !== lastRequest) return

    const lastPage = Math.max(1, Math.ceil(result.total / pageSize))
    if (page > lastPage) return loadPage(lastPage)

    total.value = result.total
    records.value = result.records
  } catch (error) {
    if (requestId === lastRequest) loadError.value = errorMessage(error)
  } finally {
    if (requestId === lastRequest) loading.value = false
  }
}

function applySearch() {
  Object.assign(query, search)
  loadPage(1)
}

function resetSearch() {
  search.title = ''
  search.content = ''
  applySearch()
}

function changePageSize(size) {
  query.pageSize = size
  loadPage(1)
}

async function openDialog(mode, todo) {
  if (busy.value || dialog.value) return
  if (mode === 'create' || mode === 'remove') {
    dialog.value = { mode, todo }
    return
  }

  busy.value = true
  try {
    const detail = await todoApi.detail(todo.id)
    dialog.value = { mode, todo: detail }
  } catch (error) {
    if (error.response?.status !== 401) ElMessage.error(errorMessage(error))
  } finally {
    busy.value = false
  }
}

function afterSave(mode) {
  if (mode === 'create') resetSearch()
  else loadPage()
}

async function toggleStatus(todo) {
  if (busy.value) return
  busy.value = true
  const next = todo.status === 1 ? 0 : 1
  try {
    await todoApi.changeStatus(todo.id, next)
    todo.status = next
    ElMessage.success(next === 1 ? '已标记为完成' : '已恢复为未完成')
  } catch (error) {
    if (error.response?.status !== 401) ElMessage.error(errorMessage(error))
  } finally {
    busy.value = false
  }
}

onMounted(() => loadPage())
</script>

<template>
  <main class="container page">
    <div class="page-title">
      <div>
        <div class="date"><Calendar />{{ today }}</div>
        <h1>我的待办</h1>
      </div>
      <el-button class="add-button" type="primary" :icon="Plus" :disabled="busy" @click="openDialog('create')">
        新增待办
      </el-button>
    </div>
    <section class="panel todo-panel" aria-label="待办清单">
      <form class="search-bar" role="search" @submit.prevent="applySearch">
        <el-input v-model.trim="search.title" placeholder="搜索标题" aria-label="搜索标题" :prefix-icon="Search"
          clearable maxlength="64" />
        <el-input v-model.trim="search.content" placeholder="搜索内容" aria-label="搜索内容" :prefix-icon="Search" clearable />
        <div class="actions">
          <el-button type="primary" native-type="submit" plain>搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </div>
      </form>

      <div v-if="loading" class="empty" role="status">正在加载待办…</div>
      <div v-else-if="loadError" class="empty" role="alert">
        <h2>加载待办失败</h2>
        <p>{{ loadError }}</p>
        <el-button @click="loadPage()">重新加载</el-button>
      </div>
      <div v-else-if="!records.length" class="empty">
        <img src="/checklist.svg" alt="">
        <h2>{{ filtered ? '没有匹配的待办' : '还没有待办' }}</h2>
        <p>{{ filtered ? '换个关键词，或者清空搜索条件。' : '点击「新增待办」，记下你想做的第一件事。' }}</p>
        <el-button v-if="filtered" @click="resetSearch">清空搜索</el-button>
      </div>
      <template v-else>
        <ul class="todo-list">
          <li v-for="todo in records" :key="todo.id" :class="{ completed: todo.status === 1 }">
            <button class="toggle" role="checkbox" :aria-checked="todo.status === 1" :disabled="busy"
              :aria-label="(todo.status === 1 ? '标记为未完成 ' : '标记为已完成 ') + todo.title"
              :title="todo.status === 1 ? '标记为未完成' : '标记为已完成'" @click="toggleStatus(todo)">
              <span><Check v-if="todo.status === 1" /></span>
            </button>
            <button class="summary" :disabled="busy" title="查看待办详情" @click="openDialog('detail', todo)">
              <strong>{{ todo.title }}</strong>
              <span v-if="todo.content">{{ todo.content }}</span>
            </button>
            <span class="status" :class="{ done: todo.status === 1 }">
              {{ todo.status === 1 ? '已完成' : '未完成' }}
            </span>
            <time :datetime="todo.createTime" title="创建时间">{{ formatTime(todo.createTime) }}</time>
            <div class="row-actions">
              <button title="编辑待办" :aria-label="'编辑 ' + todo.title" :disabled="busy" @click="openDialog('edit', todo)">
                <EditPen />
              </button>
              <button title="删除待办" :aria-label="'删除 ' + todo.title" :disabled="busy" @click="openDialog('remove', todo)">
                <Delete />
              </button>
            </div>
          </li>
        </ul>
        <footer class="paging">
          <div class="page-stats">
            <span>共 {{ total }} 条</span>
            <label>每页
              <select :value="query.pageSize" aria-label="每页条数" @change="changePageSize(Number($event.target.value))">
                <option v-for="size in [5, 10, 20, 50]" :key="size" :value="size">{{ size }} 条</option>
              </select>
            </label>
          </div>
          <el-pagination background layout="prev, pager, next" :pager-count="5" :total="total"
            :page-size="query.pageSize" :current-page="query.page" @update:current-page="loadPage" />
        </footer>
      </template>
    </section>
    <TodoDialog v-if="dialog" :mode="dialog.mode" :todo="dialog.todo" @close="dialog = null" @saved="afterSave" />
  </main>
</template>

<style src="./todo.css"></style>
