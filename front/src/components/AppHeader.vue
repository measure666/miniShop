<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { SwitchButton, Tickets, User } from '@element-plus/icons-vue'
import { userApi } from '@/api'
import { clearToken, getToken, userInfo } from '@/utils/request'

const router = useRouter()
const loggingOut = ref(false)

async function logout() {
  if (loggingOut.value) return
  loggingOut.value = true
  const token = getToken()
  try {
    await userApi.logout()
    ElMessage.success('已退出登录')
  } catch (error) {
    if (error.response?.status !== 401) {
      ElMessage.warning('退出请求失败，已清除本页登录信息')
    }
  } finally {
    // 即使退出请求失败，也清理当前标签页。
    if (!getToken() || getToken() === token) {
      clearToken()
      router.replace('/login')
    }
    loggingOut.value = false
  }
}
</script>

<template>
  <header class="topbar">
    <div class="container header-inner">
      <RouterLink to="/todo" class="brand"><img src="/mark.svg" alt="">MiniShop</RouterLink>
      <nav aria-label="主导航">
        <RouterLink to="/todo"><Tickets />我的待办</RouterLink>
        <RouterLink to="/profile"><User />个人中心</RouterLink>
      </nav>
      <div class="account">
        <RouterLink to="/profile" class="account-link" :title="userInfo.username">
          <span class="avatar">{{ Array.from(userInfo.name || '')[0] }}</span>
          <span class="account-name">{{ userInfo.username }}</span>
        </RouterLink>
        <button class="logout" type="button" :disabled="loggingOut" @click="logout">
          <SwitchButton />退出登录
        </button>
      </div>
    </div>
  </header>
</template>

<style scoped>
.topbar { background: white; border-bottom: 1px solid var(--border); }
.header-inner, nav, nav a, .account, .account-link, .logout { display: flex; align-items: center; }
.header-inner { min-height: 76px; gap: clamp(36px, 6vw, 86px); }
nav { gap: 34px; align-self: stretch; }
nav a, .logout { gap: 8px; color: var(--secondary); font-weight: 500; white-space: nowrap; }
nav a { height: 100%; position: relative; font-size: 15px; }
nav .router-link-active, nav a:hover, .logout:hover { color: var(--accent); }
nav .router-link-active { font-weight: 650; }
nav .router-link-active::after {
  position: absolute; content: ""; bottom: -1px; width: 100%; height: 3px;
  background: var(--accent); border-radius: 4px 4px 0 0;
}
svg { width: 18px; height: 18px; }
.account { margin-left: auto; min-width: 0; gap: 20px; }
.account-link { gap: 10px; min-width: 0; }
.account-name { max-width: 140px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.logout { border-left: 1px solid var(--border); padding-left: 20px; }
@media (max-width: 780px) {
  .header-inner { flex-wrap: wrap; gap: 4px; padding-top: 15px; }
  .account { gap: 12px; }
  .logout { padding-left: 12px; font-size: 13px; gap: 5px; }
  .account-name { display: none; }
  nav { order: 3; width: 100%; height: 50px; justify-content: space-around; }
}
</style>
