<template>
  <button class="back-btn" @click="goBack" v-if="showBack">
    <el-icon :size="16"><ArrowLeft /></el-icon>
    返回
  </button>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()

const showBack = computed(() => {
  const excluded = ['/', '/login', '/register']
  if (excluded.includes(route.path)) return false
  if (route.path.startsWith('/publish/manage/')) return false
  // 阅读页面有自己的顶栏返回链接
  if (route.path.includes('/chapter/')) return false
  return true
})

function goBack() {
  if (window.history.length > 1) {
    router.back()
  } else {
    router.push('/')
  }
}
</script>

<style scoped>
.back-btn {
  display: inline-flex; align-items: center; gap: 6px;
  background: transparent; border: 1px solid var(--border-strong);
  border-radius: 999px; color: var(--text-secondary);
  font-size: 12px; font-weight: 700; font-family: var(--font-family);
  text-transform: uppercase; letter-spacing: 1px;
  padding: 6px 16px; cursor: pointer;
  transition: all .15s; margin-bottom: 12px;
  position: relative; z-index: 10;
}
.back-btn:hover { border-color: var(--text-primary); color: var(--text-primary); }
</style>
