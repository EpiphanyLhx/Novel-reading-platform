<template>
  <section class="reader" :data-reading-theme="currentTheme" v-loading="loading">
    <div class="reader-topbar">
      <router-link :to="`/novel/${novelId}`" class="back-link">
        <el-icon :size="16"><ArrowLeft /></el-icon> {{ novelTitle }}
      </router-link>
      <span class="chapter-label">{{ chapter?.title }}</span>
    </div>

    <!-- Locked Chapter -->
    <div class="reader-locked" v-if="chapter && chapter.price > 0 && !chapter.purchased">
      <div class="lock-card">
        <el-icon :size="56" color="#f39c12"><Lock /></el-icon>
        <h2>本章为付费章节</h2>
        <p class="lock-price">
          <span class="price-coin">🪙 {{ chapter.price }} 书币</span>
        </p>
        <p class="lock-hint">购买后可永久阅读，支持翻页与阅读记录</p>
        <button class="btn-purchase" :disabled="purchasing" @click="handlePurchase">
          {{ purchasing ? '购买中…' : '立即解锁' }}
        </button>
        <div class="lock-nav">
          <button class="nav-mini" :disabled="!chapter.hasPrev" @click="go(chapter.prevChapterId)">← 上一章</button>
          <button class="nav-mini" @click="$router.push(`/novel/${novelId}`)">返回目录</button>
          <button class="nav-mini" :disabled="!chapter.hasNext" @click="go(chapter.nextChapterId)">下一章 →</button>
        </div>
      </div>
    </div>

    <!-- Content -->
    <div class="reader-body" v-else-if="chapter">
      <p v-for="(p, i) in paragraphs" :key="i" class="para">{{ p }}</p>
    </div>

    <!-- Nav -->
    <div class="reader-nav" v-if="chapter && (!chapter.price || chapter.purchased)">
      <button class="nav-btn" :disabled="!chapter?.hasPrev"
              @click="go(chapter?.prevChapterId)">
        <el-icon :size="16"><ArrowLeft /></el-icon> 上一章
      </button>
      <button class="nav-btn" @click="$router.push(`/novel/${novelId}`)">
        <el-icon :size="16"><List /></el-icon> 目录
      </button>
      <button class="nav-btn" :disabled="!chapter?.hasNext"
              @click="go(chapter?.nextChapterId)">
        下一章 <el-icon :size="16"><ArrowRight /></el-icon>
      </button>
    </div>

    <!-- Bottom Reading Toolbar (Theme Switcher) -->
    <div class="reader-toolbar" v-if="chapter && chapter.content">
      <div class="toolbar-inner">
        <el-popover
          v-model:visible="showThemeMenu"
          placement="top-end"
          :width="240"
          trigger="click"
          :offset="12"
          popper-class="theme-popover"
          :teleported="true"
        >
          <template #reference>
            <button class="toolbar-btn" @click.stop>
              <el-icon :size="18"><Setting /></el-icon>
              <span>主题</span>
            </button>
          </template>
          <div class="theme-options">
            <div
              v-for="theme in themes"
              :key="theme.key"
              class="theme-option"
              :class="{ active: currentTheme === theme.key }"
              @click="applyTheme(theme.key)"
            >
              <div class="theme-preview" :style="{ background: theme.previewBg }">
                <span class="theme-preview-text" :style="{ color: theme.previewText }">Aa</span>
              </div>
              <div class="theme-info">
                <span class="theme-name">{{ theme.name }}</span>
                <span class="theme-desc">{{ theme.desc }}</span>
              </div>
              <el-icon v-if="currentTheme === theme.key" :size="16" color="#1ed760"><Check /></el-icon>
            </div>
          </div>
        </el-popover>
      </div>
    </div>
  </section>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getChapterContent, getNovelDetail, purchaseChapter } from '../api/novel'
import { saveReadingRecord } from '../api/reading'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const novelId = ref(Number(route.params.novelId))
const chapterId = ref(Number(route.params.chapterId))
const chapter = ref(null)
const novelTitle = ref('')
const loading = ref(false)
const purchasing = ref(false)

// Theme
const THEME_STORAGE_KEY = 'reading-theme'
const currentTheme = ref(localStorage.getItem(THEME_STORAGE_KEY) || 'dark')
const showThemeMenu = ref(false)

const themes = [
  { key: 'dark',      name: '夜间黑',  desc: '暗色护眼',   previewBg: '#1a1a1a', previewText: '#d0d0d0' },
  { key: 'white',     name: '默认白',  desc: '清晰明亮',   previewBg: '#f5f5f5', previewText: '#333333' },
  { key: 'green',     name: '护眼绿',  desc: '柔和舒适',   previewBg: '#c8dcc8', previewText: '#3b4d3b' },
  { key: 'parchment', name: '羊皮纸',  desc: '古典温暖',   previewBg: '#f4e4c1', previewText: '#4a3728' },
]

function applyTheme(key) {
  currentTheme.value = key
  localStorage.setItem(THEME_STORAGE_KEY, key)
  showThemeMenu.value = false
}

const paragraphs = computed(() => {
  if (!chapter.value?.content) return []
  return chapter.value.content.split('\n').filter(p => p.trim())
})

onMounted(load)
watch(() => route.params.chapterId, () => {
  chapterId.value = Number(route.params.chapterId)
  load()
})

async function load() {
  loading.value = true
  try {
    const [cr, nr] = await Promise.all([
      getChapterContent(novelId.value, chapterId.value),
      getNovelDetail(novelId.value)
    ])
    chapter.value = cr.data
    novelTitle.value = nr.data?.title || ''

    if (chapter.value && (chapter.value.price === 0 || chapter.value.purchased)) {
      if (localStorage.getItem('token')) {
        saveReadingRecord({
          novelId: novelId.value,
          chapterId: chapterId.value,
          position: 0
        }).catch(() => {})
      }
    }
  } finally {
    loading.value = false
  }
}

async function handlePurchase() {
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  purchasing.value = true
  try {
    await purchaseChapter(chapterId.value)
    ElMessage.success('购买成功！')
    await load()
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '购买失败')
  } finally {
    purchasing.value = false
  }
}

function go(id) {
  if (id) router.push(`/novel/${novelId.value}/chapter/${id}`)
  else router.push(`/novel/${novelId.value}`)
}
</script>

<style scoped>
.reader {
  min-height: 100vh;
  margin: -24px;
  padding: 24px 16px 100px;
  background: var(--reader-bg);
  transition: background-color 0.4s ease;
  position: relative;
  z-index: 0;
}
.reader-topbar {
  display: flex; align-items: center; gap: 16px;
  max-width: 780px; margin: 0 auto;
  padding: 12px 0; margin-bottom: 24px;
  border-bottom: 1px solid var(--reader-topbar-border);
  transition: border-color 0.4s ease;
}
.back-link {
  display: inline-flex; align-items: center; gap: 6px;
  color: var(--reader-text-secondary); text-decoration: none;
  font-size: 13px; font-weight: 600; white-space: nowrap;
  transition: color 0.4s ease;
}
.back-link:hover { color: var(--spotify-green); }
.chapter-label {
  font-size: 14px; color: var(--reader-text-muted); flex: 1; text-align: right;
  transition: color 0.4s ease;
}

/* Locked */
.reader-locked {
  display: flex; justify-content: center; padding: 40px 0;
}
.lock-card {
  background: var(--reader-surface); border-radius: 16px;
  padding: 48px 56px; text-align: center;
  border: 1px solid var(--reader-border); max-width: 420px;
  transition: background-color 0.4s ease, border-color 0.4s ease;
}
.lock-card h2 { font-size: 22px; color: var(--reader-text); margin: 16px 0 8px; font-weight: 700; transition: color 0.4s ease; }
.lock-price { margin: 16px 0 10px; }
.price-coin { font-size: 28px; font-weight: 800; color: #f39c12; }
.lock-hint { font-size: 13px; color: var(--reader-text-muted); margin-bottom: 28px; transition: color 0.4s ease; }
.btn-purchase {
  background: linear-gradient(135deg, #f39c12, #e67e22);
  border: none; border-radius: 999px; color: #fff;
  font-size: 15px; font-weight: 700; font-family: var(--font-family);
  text-transform: uppercase; letter-spacing: 1.4px;
  padding: 14px 48px; cursor: pointer;
  transition: transform .2s, opacity .2s;
}
.btn-purchase:hover { transform: scale(1.04); }
.btn-purchase:disabled { opacity: .6; transform: none; }

.lock-nav {
  display: flex; justify-content: center; gap: 16px; margin-top: 24px;
}
.nav-mini {
  background: transparent; border: 1px solid var(--reader-border-strong);
  border-radius: 999px; color: var(--reader-text-secondary);
  font-size: 12px; font-weight: 600; font-family: var(--font-family);
  padding: 6px 16px; cursor: pointer;
  transition: all .15s, border-color 0.4s ease, color 0.4s ease;
}
.nav-mini:hover:not(:disabled) { border-color: var(--reader-text); color: var(--reader-text); }
.nav-mini:disabled { opacity: .3; cursor: default; }

/* Body */
.reader-body {
  background: var(--reader-surface); border-radius: 12px;
  max-width: 780px; margin: 0 auto;
  padding: 40px 48px; border: 1px solid var(--reader-border);
  margin-bottom: 24px;
  transition: background-color 0.4s ease, border-color 0.4s ease;
}
.para {
  font-size: 16px; line-height: 2.2; color: var(--reader-text);
  text-indent: 2em; margin-bottom: 6px;
  transition: color 0.4s ease;
}
.reader-nav {
  display: flex; justify-content: space-between; align-items: center;
  max-width: 780px; margin: 0 auto;
  padding: 16px 0;
}
.nav-btn {
  display: inline-flex; align-items: center; gap: 6px;
  background: var(--reader-nav-bg); border: 1px solid var(--reader-nav-border);
  border-radius: 999px;
  color: var(--reader-nav-text); font-size: 13px; font-weight: 700;
  font-family: var(--font-family);
  text-transform: uppercase; letter-spacing: 1.2px;
  padding: 10px 24px; cursor: pointer;
  transition: all .15s, background-color 0.4s ease, border-color 0.4s ease, color 0.4s ease;
}
.nav-btn:hover:not(:disabled) { background: var(--reader-nav-hover-bg); border-color: var(--reader-text-secondary); }
.nav-btn:disabled { opacity: .35; cursor: default; }

/* Bottom Toolbar */
.reader-toolbar {
  position: fixed;
  bottom: 24px;
  right: 32px;
  z-index: 100;
  animation: toolbarFadeIn 0.3s ease;
}
@keyframes toolbarFadeIn {
  from { opacity: 0; transform: translateY(8px); }
  to   { opacity: 1; transform: translateY(0); }
}
.toolbar-inner {
  display: flex; align-items: center; gap: 8px;
}
.toolbar-btn {
  display: inline-flex; align-items: center; gap: 6px;
  background: var(--reader-surface);
  border: 1px solid var(--reader-border);
  border-radius: 999px;
  color: var(--reader-text);
  font-size: 13px; font-weight: 600;
  font-family: var(--font-family);
  padding: 10px 18px; cursor: pointer;
  box-shadow: 0 2px 12px rgba(0,0,0,0.15);
  transition: background-color 0.4s ease, border-color 0.4s ease, color 0.4s ease, box-shadow 0.2s;
  white-space: nowrap;
}
.toolbar-btn:hover {
  background: var(--reader-nav-hover-bg);
  box-shadow: 0 4px 16px rgba(0,0,0,0.25);
}
.toolbar-btn:active {
  transform: scale(0.97);
}

@media (max-width: 768px) {
  .reader { margin: -16px; padding: 16px 12px 100px; }
  .reader-topbar { padding: 8px 4px; margin-bottom: 16px; }
  .reader-body { padding: 20px 16px; }
  .para { font-size: 15px; line-height: 2; }
  .nav-btn { padding: 8px 14px; font-size: 12px; letter-spacing: 1px; }
  .lock-card { padding: 32px 24px; }
  .reader-toolbar { right: 16px; bottom: 16px; }
  .toolbar-btn { padding: 8px 14px; font-size: 12px; }
}
</style>
