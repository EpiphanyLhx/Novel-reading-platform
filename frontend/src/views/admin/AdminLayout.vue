<template>
  <div class="admin-layout">
    <!-- Mobile overlay -->
    <div
      class="sidebar-overlay"
      :class="{ active: sidebarOpen }"
      @click="sidebarOpen = false"
    />
    <!-- Sidebar -->
    <aside class="admin-sidebar" :class="{ open: sidebarOpen }">
      <div class="sidebar-header">
        <div class="logo-icon">
          <el-icon :size="22"><Setting /></el-icon>
        </div>
        <span class="logo-text">管理后台</span>
      </div>
      <nav class="sidebar-nav">
        <router-link to="/admin/dashboard" class="nav-item" @click="closeSidebar">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据概览</span>
        </router-link>
        <router-link to="/admin/novels" class="nav-item" @click="closeSidebar">
          <el-icon><Document /></el-icon>
          <span>小说管理</span>
        </router-link>
        <router-link to="/admin/users" class="nav-item" @click="closeSidebar">
          <el-icon><UserFilled /></el-icon>
          <span>用户管理</span>
        </router-link>
      </nav>
      <div class="sidebar-footer">
        <div class="admin-info">
          <el-icon><Avatar /></el-icon>
          <span>{{ adminStore.adminUser?.nickname || '管理员' }}</span>
        </div>
        <button class="logout-btn" @click="handleLogout">
          <el-icon><SwitchButton /></el-icon>
          <span>退出登录</span>
        </button>
      </div>
    </aside>

    <!-- Main content -->
    <main class="admin-main">
      <header class="admin-topbar">
        <button class="menu-toggle" @click="sidebarOpen = !sidebarOpen">
          <el-icon :size="22"><Expand v-if="!sidebarOpen" /><Fold v-else /></el-icon>
        </button>
        <div class="topbar-right">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/admin/dashboard' }">管理后台</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentTitle">{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
      </header>
      <div class="admin-content">
        <router-view />
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAdminStore } from '../../stores/admin'
import { ElMessageBox } from 'element-plus'
import {
  Setting, DataAnalysis, Document, UserFilled,
  SwitchButton, Expand, Fold, Avatar
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const adminStore = useAdminStore()
const sidebarOpen = ref(false)

const currentTitle = computed(() => {
  const map = {
    Dashboard: '数据概览',
    NovelManage: '小说管理',
    UserManage: '用户管理'
  }
  return map[route.name] || ''
})

function closeSidebar() {
  sidebarOpen.value = false
}

async function handleLogout() {
  try {
    await ElMessageBox.confirm('确定要退出管理后台吗？', '退出确认', {
      confirmButtonText: '确定退出',
      cancelButtonText: '取消',
      type: 'warning'
    })
    adminStore.logout()
    router.push('/admin/login')
  } catch {}
}
</script>

<style scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
  background: #f0f2f5;
}
/* Sidebar */
.admin-sidebar {
  width: 240px;
  min-width: 240px;
  background: linear-gradient(180deg, #1a1a2e 0%, #16213e 100%);
  color: #fff;
  display: flex;
  flex-direction: column;
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  z-index: 100;
  transition: transform 0.3s ease;
}
.sidebar-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 24px 20px;
  border-bottom: 1px solid rgba(255,255,255,0.08);
}
.logo-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}
.logo-text {
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 0.5px;
}
.sidebar-nav {
  flex: 1;
  padding: 16px 12px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: 8px;
  color: rgba(255,255,255,0.65);
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.2s;
}
.nav-item:hover {
  background: rgba(255,255,255,0.08);
  color: #fff;
}
.nav-item.router-link-active {
  background: linear-gradient(135deg, #667eea44, #764ba244);
  color: #fff;
  border-left: 3px solid #667eea;
  padding-left: 13px;
}
.sidebar-footer {
  padding: 16px 20px;
  border-top: 1px solid rgba(255,255,255,0.08);
}
.admin-info {
  display: flex;
  align-items: center;
  gap: 10px;
  color: rgba(255,255,255,0.7);
  font-size: 13px;
  margin-bottom: 12px;
}
.logout-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
  padding: 10px 16px;
  background: rgba(255,255,255,0.06);
  border: 1px solid rgba(255,255,255,0.1);
  border-radius: 8px;
  color: rgba(255,255,255,0.6);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}
.logout-btn:hover {
  background: rgba(255,77,77,0.15);
  border-color: rgba(255,77,77,0.3);
  color: #ff4d4f;
}
/* Sidebar overlay */
.sidebar-overlay {
  display: none;
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.5);
  z-index: 99;
}
.sidebar-overlay.active {
  display: block;
}
/* Main */
.admin-main {
  flex: 1;
  margin-left: 240px;
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}
.admin-topbar {
  height: 60px;
  background: #fff;
  border-bottom: 1px solid #e8e8e8;
  display: flex;
  align-items: center;
  padding: 0 24px;
  gap: 16px;
  position: sticky;
  top: 0;
  z-index: 50;
}
.menu-toggle {
  display: none;
  background: none;
  border: none;
  color: #333;
  cursor: pointer;
  padding: 4px;
  border-radius: 6px;
}
.menu-toggle:hover {
  background: #f0f0f0;
}
.topbar-right {
  flex: 1;
}
.admin-content {
  flex: 1;
  padding: 24px;
}

/* Responsive */
@media (max-width: 768px) {
  .admin-sidebar {
    transform: translateX(-100%);
  }
  .admin-sidebar.open {
    transform: translateX(0);
  }
  .admin-main {
    margin-left: 0;
  }
  .menu-toggle {
    display: block;
  }
  .admin-content {
    padding: 16px;
  }
}
</style>
