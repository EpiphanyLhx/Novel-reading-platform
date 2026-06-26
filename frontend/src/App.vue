<template>
  <div id="app" class="spotify-app">
    <!-- Top Header -->
    <header class="app-header">
      <div class="header-inner">
        <router-link to="/" class="logo">
          <span class="logo-icon">起</span>
          <span class="logo-text">起点中文网</span>
        </router-link>
        <div class="search-box">
          <el-icon class="search-icon" :size="18"><Search /></el-icon>
          <input
            v-model="searchKeyword"
            placeholder="搜索小说..."
            @keyup.enter="doSearch"
          />
        </div>
        <nav class="header-actions">
          <template v-if="userStore.user">
            <el-dropdown trigger="click">
              <button class="user-pill">
                <span class="user-avatar">{{ (userStore.user.nickname || userStore.user.username).charAt(0) }}</span>
                <span class="user-name">{{ userStore.user.nickname || userStore.user.username }}</span>
                <el-icon :size="12"><ArrowDown /></el-icon>
              </button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="$router.push('/bookshelf')">
                    <el-icon><Collection /></el-icon> 我的书架
                  </el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/history')">
                    <el-icon><Clock /></el-icon> 阅读历史
                  </el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/profile')">
                    <el-icon><User /></el-icon> 个人中心
                  </el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/publish')">
                    <el-icon><Edit /></el-icon> 创作中心
                  </el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">
                    <el-icon><SwitchButton /></el-icon> 退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <button class="btn-text" @click="$router.push('/login')">登录</button>
            <button class="btn-pill" @click="$router.push('/register')">注册</button>
          </template>
        </nav>
      </div>
    </header>

    <!-- Category Nav Bar -->
    <nav class="cat-nav">
      <div class="cat-nav-inner">
        <button
          v-for="cat in categories"
          :key="cat.id"
          class="cat-pill"
          :class="{ active: currentCatId === cat.id }"
          @click="$router.push(`/category/${cat.id}`)"
        >
          {{ cat.name }}
        </button>
      </div>
    </nav>

    <!-- Main Content -->
    <main class="app-main">
      <div class="main-inner">
          <BackButton />
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </div>
    </main>

    <!-- Footer -->
    <footer class="app-footer">
      <div class="footer-inner">
        <p>© 2024 起点中文网 — Vue 3 + SpringCloud 微服务架构</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import BackButton from "./components/BackButton.vue"
import { ref, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from './store/user'
import { getCategories } from './api/novel'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const searchKeyword = ref('')
const categories = ref([])
const currentCatId = ref(null)

onMounted(async () => {
  try {
    const res = await getCategories()
    categories.value = res.data || []
  } catch (e) {}
})

watch(() => route.params.id, (v) => { currentCatId.value = Number(v) || null })
watch(() => route.query, () => { searchKeyword.value = '' })

function doSearch() {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/search', query: { q: searchKeyword.value.trim() } })
    searchKeyword.value = ''
  }
}
function handleLogout() {
  userStore.logout()
  router.push('/')
}
</script>

<style scoped>
/* ---- App Shell ---- */
.spotify-app {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: var(--bg-deep);
  overflow-x: hidden;
}

/* ---- Header ---- */
.app-header {
  position: sticky; top: 0; z-index: 1000;
  background: var(--bg-deep);
  border-bottom: 1px solid var(--border-subtle);
  padding: 0 24px;
  height: 64px;
  display: flex;
  align-items: center;
}
.header-inner {
  width: 100%; max-width: 1200px; margin: 0 auto;
  display: flex; align-items: center; gap: 24px;
}
.logo {
  display: flex; align-items: center; gap: 10px;
  text-decoration: none; flex-shrink: 0; min-width: 160px;
}
.logo-icon {
  width: 36px; height: 36px; border-radius: var(--radius-circle);
  background: var(--spotify-green);
  color: #000;
  font-weight: 800; font-size: 18px;
  display: flex; align-items: center; justify-content: center;
}
.logo-text {
  font-size: 20px; font-weight: 700; color: var(--text-primary);
  letter-spacing: 1px;
}

/* Search */
.search-box {
  flex: 1; max-width: 480px; position: relative;
}
.search-box input {
  width: 100%; height: 40px;
  background: var(--bg-elevated);
  border: none; border-radius: var(--radius-large);
  box-shadow: var(--inset-border);
  color: var(--text-primary);
  font-size: 14px; font-family: var(--font-family);
  padding: 0 16px 0 44px;
  outline: none;
  transition: box-shadow .2s;
}
.search-box input:focus {
  box-shadow: rgb(30, 215, 96) 0px 0px 0px 2px inset;
}
.search-box input::placeholder { color: var(--text-muted); }
.search-icon {
  position: absolute; left: 14px; top: 50%; transform: translateY(-50%);
  color: var(--text-muted); pointer-events: none;
}

/* Header Actions */
.header-actions {
  margin-left: auto; display: flex; align-items: center; gap: 12px;
  min-width: 160px; justify-content: flex-end;
}
.user-pill {
  display: flex; align-items: center; gap: 8px;
  background: var(--bg-elevated); border: none;
  border-radius: var(--radius-pill); padding: 6px 14px 6px 6px;
  cursor: pointer; transition: background .2s;
  color: var(--text-primary); font-family: var(--font-family);
}
.user-pill:hover { background: var(--bg-hover); }
.user-avatar {
  width: 28px; height: 28px; border-radius: var(--radius-circle);
  background: var(--spotify-green); color: #000;
  font-weight: 700; font-size: 13px;
  display: flex; align-items: center; justify-content: center;
}
.user-name { font-size: 14px; font-weight: 600; }
.btn-text {
  background: none; border: none; color: var(--text-secondary);
  font-size: 14px; font-weight: 700; font-family: var(--font-family);
  cursor: pointer; padding: 8px 16px;
  text-transform: uppercase; letter-spacing: var(--letter-spacing-btn);
  transition: color .2s;
}
.btn-text:hover { color: var(--text-primary); }
.btn-pill {
  background: var(--spotify-green); border: none;
  border-radius: var(--radius-pill);
  color: #000; font-size: 14px; font-weight: 700;
  font-family: var(--font-family);
  text-transform: uppercase; letter-spacing: var(--letter-spacing-btn);
  padding: 8px 24px; cursor: pointer;
  transition: transform .2s, background .2s;
}
.btn-pill:hover { transform: scale(1.04); background: var(--spotify-green-alt); }


/* ---- Category Nav ---- */
.cat-nav {
  position: sticky; top: 64px; z-index: 999;
  background: var(--bg-deep);
  border-bottom: 1px solid var(--border-subtle);
  padding: 0 24px; height: 48px;
  display: flex; align-items: center;
  overflow-x: auto;
}
.cat-nav-inner {
  max-width: 1200px; margin: 0 auto; width: 100%;
  display: flex; gap: 8px; white-space: nowrap;
  justify-content: center;
}
.cat-pill {
  background: var(--bg-elevated); border: none;
  border-radius: var(--radius-pill);
  color: var(--text-secondary);
  font-size: 13px; font-weight: 600;
  font-family: var(--font-family);
  padding: 6px 18px; cursor: pointer;
  transition: all .2s; flex-shrink: 0;
}
.cat-pill:hover { color: var(--text-primary); background: var(--bg-hover); }
.cat-pill.active {
  background: var(--spotify-green); color: #000;
}

/* ---- Main ---- */
.app-main {
  flex: 1; padding: 24px;
}
.main-inner {
  max-width: 1200px; margin: 0 auto;
}

/* ---- Footer ---- */
.app-footer {
  padding: 16px 24px;
  border-top: 1px solid var(--border-subtle);
}
.footer-inner {
  max-width: 1200px; margin: 0 auto; text-align: center;
}
.footer-inner p {
  color: var(--text-muted); font-size: 12px; letter-spacing: 0.5px;
}

/* ---- Transition ---- */
.fade-enter-active, .fade-leave-active { transition: opacity .15s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; }

/* ---- Responsive ---- */
@media (max-width: 768px) {
  .app-header { padding: 0 16px; height: 56px; }
  .logo-text { display: none; }
  .search-box { max-width: 240px; }
  .cat-nav { top: 56px; padding: 0 16px; }
  .app-main { padding: 16px; }
  .btn-text, .btn-pill { padding: 6px 12px; font-size: 12px; letter-spacing: 1.2px; }
}
</style>
