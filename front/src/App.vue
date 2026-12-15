<script setup>
import { ElConfigProvider } from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn.mjs'
import AppHeader from '@/components/AppHeader.vue'
</script>

<template>
  <el-config-provider :locale="zhCn" :message="{ placement: 'bottom', duration: 2000, grouping: true }">
    <AppHeader v-if="$route.meta.requiresAuth" />
    <RouterView />
  </el-config-provider>
</template>
