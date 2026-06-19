<template>
  <section class="detail" v-loading="loading">
    <!-- Hero Banner -->
    <div class="hero" v-if="novel">
      <div class="hero-bg" :style="heroStyle"></div>
      <div class="hero-content">
        <div class="hero-cover">
          <img :src="coverUrl" :alt="novel.title" />
          <span class="status-badge" :class="novel.status === 2 ? 'done' : 'live'">
            {{ novel.status === 2 ? '已完结' : '连载中' }}
          </span>
          <span class="vip-badge" v-if="novel.isVip">VIP 付费</span>
        </div>
        <div class="hero-info">
          <h1 class="hero-title">{{ novel.title }}</h1>
          <div class="hero-meta">
            <span class="meta-author">
              <el-icon :size="14"><User /></el-icon>
              {{ novel.authorName || '佚名' }}
            </span>
            <span class="meta-dot">·</span>
            <router-link :to="`/category/${novel.categoryId}`" class="meta-cat">
              {{ novel.categoryName }}
            </router-link>
            <span class="meta-dot">·</span>
            <span>{{ fmtWords(novel.wordCount) }}</span>
            <span class="meta-dot">·</span>
            <span>{{ novel.chapterCount || 0 }}章</span>
          </div>
          <!-- Rating -->
          <div class="hero-rating">
            <div class="rating-score">{{ formatRating(novel.rating) }}</div>
            <div class="rating-stars">
              <el-rate v-model="starValue" disabled show-score :texts="[]" />
            </div>
            <span class="rating-count">{{ fmtNum(novel.ratingCount) }} 人评价</span>
          </div>
          <!-- Stats -->
          <div class="hero-stats">
            <div class="stat">
              <span class="stat-num">{{ fmtNum(novel.clickCount) }}</span>
              <span class="stat-label">点击</span>
            </div>
            <div class="stat">
              <span class="stat-num">{{ fmtNum(novel.collectCount) }}</span>
              <span class="stat-label">收藏</span>
            </div>
            <div class="stat">
              <span class="stat-num">{{ novel.chapterCount || 0 }}</span>
              <span class="stat-label">章节</span>
            </div>
            <div class="stat">
              <span class="stat-num">{{ fmtWords(novel.wordCount) }}</span>
              <span class="stat-label">字数</span>
            </div>
          </div>
          <!-- Latest chapter -->
          <div class="hero-latest" v-if="novel.latestChapterTitle">
            <el-icon :size="14"><Document /></el-icon>
            最新: {{ novel.latestChapterTitle }}
            <span class="latest-time">{{ fmtTime(novel.updateTime) }}</span>
          </div>
          <!-- Actions -->
          <div class="hero-actions">
            <button class="btn-read" @click="startRead">
              <el-icon :size="18"><CaretRight /></el-icon>
              {{ hasHistory ? '继续阅读' : '开始阅读' }}
            </button>
            <button class="btn-shelf" :class="{ active: inShelf }" @click="toggleBookshelf">
              <el-icon :size="16"><Plus v-if="!inShelf" /><Checked v-else /></el-icon>
              {{ inShelf ? '已在书架' : '加入书架' }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Body: Description + Chapters -->
    <div class="detail-body" v-if="novel">
      <!-- Description -->
      <div class="desc-card">
        <h3 class="card-title">作品简介</h3>
        <p class="desc-text">{{ novel.description }}</p>
      </div>

      <!-- Chapter List -->
      <div class="chapter-card">
        <div class="chapter-header">
          <h3 class="card-title">章节目录</h3>
          <span class="ch-count">共 {{ chapters.length }} 章</span>
        </div>
        <div class="chapter-list" v-if="chapters.length">
          <div class="chapter-item" v-for="ch in chapters" :key="ch.id"
               @click="$router.push(`/novel/${novelId}/chapter/${ch.id}`)">
            <span class="ch-index">第{{ ch.chapterNo }}章</span>
            <span class="ch-title">{{ ch.title }}</span>
            <span class="ch-price" v-if="ch.price > 0">
              <el-icon :size="12"><Lock /></el-icon> {{ ch.price }}币
            </span>
            <span class="ch-free" v-else>免费</span>
            <span class="ch-words">{{ ch.wordCount }}字</span>
          </div>
        </div>
        <div class="chapter-empty" v-else>
          <p>暂无章节</p>
        </div>
      </div>
    </div>

    <!-- Empty -->
    <div class="empty-block" v-if="!loading && !novel">
      <el-empty description="小说不存在" />
    </div>
  </section>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getNovelDetail, getChapters } from '../api/novel'
import { addToBookshelf, removeFromBookshelf, checkBookshelf, getLatestRecord } from '../api/reading'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const novelId = ref(Number(route.params.id))
const novel = ref(null)
const chapters = ref([])
const loading = ref(false)
const inShelf = ref(false)
const hasHistory = ref(false)
const lastChapterId = ref(null)

onMounted(async () => {
  loading.value = true
  try {
    const [nr, cr] = await Promise.all([
      getNovelDetail(novelId.value),
      getChapters(novelId.value)
    ])
    novel.value = nr.data
    chapters.value = cr.data || []
  } finally { loading.value = false }

  if (localStorage.getItem('token')) {
    try {
      const [shelf, record] = await Promise.all([
        checkBookshelf(novelId.value),
        getLatestRecord(novelId.value)
      ])
      inShelf.value = shelf.data === true
      if (record.data?.chapterId) {
        hasHistory.value = true
        lastChapterId.value = record.data.chapterId
      }
    } catch (e) {}
  }
})

const coverUrl = computed(() => {
  return novel.value?.cover || `https://placehold.co/220x290/1a1a2e/1ed760?text=${encodeURIComponent(novel.value?.title?.charAt(0) || '书')}`
})

const starValue = computed(() => {
  if (!novel.value?.rating) return 0
  return Number(novel.value.rating) / 2
})

const heroStyle = computed(() => {
  if (novel.value?.cover) {
    return { backgroundImage: `url(${novel.value.cover})` }
  }
  return { background: 'linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%)' }
})

async function startRead() {
  const cid = lastChapterId.value || chapters.value[0]?.id
  if (cid) {
    router.push(`/novel/${novelId.value}/chapter/${cid}`)
    return
  }
  ElMessage.warning("暂无章节")
}

async function toggleBookshelf() {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
  try {
    if (inShelf.value) {
      await removeFromBookshelf(novelId.value)
      inShelf.value = false
      ElMessage.success('已移出书架')
    } else {
      await addToBookshelf(novelId.value)
      inShelf.value = true
      ElMessage.success('已加入书架')
    }
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

function formatRating(r) {
  return r ? Number(r).toFixed(1) : '0.0'
}
function fmtWords(w) { return w > 10000 ? (w / 10000).toFixed(1) + '万字' : w + '字' }
function fmtNum(n) { return n > 10000 ? (n / 10000).toFixed(1) + '万' : String(n || 0) }
function fmtTime(t) { return t ? t.substring(0, 10) : '' }
function fmtDate(t) { return t ? t.substring(5, 10) : '' }
</script>

<style scoped>
.detail { max-width: 960px; margin: 0 auto; }

/* ---- Hero ---- */
.hero {
  position: relative; border-radius: 12px; overflow: hidden;
  margin-bottom: 28px; min-height: 340px;
}
.hero-bg {
  position: absolute; inset: 0;
  background-size: cover; background-position: center;
  filter: blur(40px) brightness(0.3);
  transform: scale(1.1);
}
.hero-content {
  position: relative; display: flex; gap: 32px; padding: 36px;
  backdrop-filter: blur(30px);
  background: rgba(18,18,18,0.65);
}
.hero-cover {
  flex-shrink: 0; position: relative;
}
.hero-cover img {
  width: 200px; height: 266px; border-radius: 8px; object-fit: cover;
  box-shadow: 0 12px 40px rgba(0,0,0,0.5);
}
.status-badge {
  position: absolute; top: 8px; left: 8px;
  padding: 3px 10px; border-radius: 999px;
  font-size: 11px; font-weight: 700; text-transform: uppercase;
  letter-spacing: 0.8px;
}
.status-badge.live { background: var(--spotify-green); color: #000; }
.status-badge.done { background: rgba(255,164,43,0.15); color: var(--text-warning); }
.vip-badge {
  display: inline-block; vertical-align: middle;
  margin-left: 8px;
  padding: 3px 10px; border-radius: 999px;
  font-size: 11px; font-weight: 800; text-transform: uppercase; letter-spacing: 0.8px;
  background: linear-gradient(135deg, #f5af19, #f12711);
  color: #fff;
}

.hero-info { flex: 1; display: flex; flex-direction: column; justify-content: center; }
.hero-title { font-size: 28px; font-weight: 800; color: #fff; margin-bottom: 10px; }
.hero-meta {
  display: flex; align-items: center; gap: 8px; flex-wrap: wrap;
  font-size: 14px; color: var(--text-secondary); margin-bottom: 16px;
}
.meta-author { display: flex; align-items: center; gap: 4px; }
.meta-dot { color: var(--text-muted); }
.meta-cat { color: var(--spotify-green); text-decoration: none; }
.meta-cat:hover { text-decoration: underline; }

.hero-rating {
  display: flex; align-items: center; gap: 12px; margin-bottom: 18px;
}
.rating-score { font-size: 36px; font-weight: 800; color: var(--spotify-green); line-height: 1; }
.rating-count { font-size: 13px; color: var(--text-muted); }

.hero-stats {
  display: flex; gap: 28px; margin-bottom: 16px;
}
.stat { text-align: center; }
.stat-num { display: block; font-size: 18px; font-weight: 700; color: #fff; }
.stat-label { font-size: 11px; color: var(--text-muted); text-transform: uppercase; letter-spacing: 0.5px; }

.hero-latest {
  font-size: 13px; color: var(--text-muted); margin-bottom: 20px;
  display: flex; align-items: center; gap: 6px;
}
.latest-time { margin-left: 8px; font-size: 12px; color: var(--text-muted); }

.hero-actions { display: flex; gap: 12px; }
.btn-read {
  display: flex; align-items: center; gap: 8px;
  background: var(--spotify-green); border: none;
  border-radius: 999px; color: #000;
  font-size: 15px; font-weight: 700; font-family: var(--font-family);
  text-transform: uppercase; letter-spacing: 1.4px;
  padding: 12px 32px; cursor: pointer;
  transition: transform .2s;
}
.btn-read:hover { transform: scale(1.04); }
.btn-shelf {
  display: flex; align-items: center; gap: 6px;
  background: transparent; border: 1px solid var(--text-secondary);
  border-radius: 999px; color: #fff;
  font-size: 14px; font-weight: 700; font-family: var(--font-family);
  text-transform: uppercase; letter-spacing: 1.2px;
  padding: 12px 24px; cursor: pointer;
  transition: all .2s;
}
.btn-shelf:hover, .btn-shelf.active { border-color: var(--spotify-green); color: var(--spotify-green); }

/* ---- Body ---- */
.detail-body { display: flex; flex-direction: column; gap: 20px; }
.desc-card, .chapter-card {
  background: var(--bg-surface); border-radius: 10px;
  padding: 24px 28px; border: 1px solid var(--border-subtle);
}
.card-title { font-size: 18px; font-weight: 700; color: #fff; margin-bottom: 14px; }
.desc-text { font-size: 15px; line-height: 1.9; color: var(--text-secondary); }

.chapter-header {
  display: flex; justify-content: space-between; align-items: baseline;
  margin-bottom: 14px;
}
.ch-count { font-size: 13px; color: var(--text-muted); }
.chapter-list { display: flex; flex-direction: column; max-height: 480px; overflow-y: auto; }
.chapter-item {
  display: flex; align-items: center; gap: 12px;
  padding: 10px 12px; border-radius: 6px; cursor: pointer;
  transition: background .15s; border-bottom: 1px solid var(--border-subtle);
}
.chapter-item:hover { background: var(--bg-hover); }
.ch-index { color: var(--spotify-green); font-size: 13px; font-weight: 700; white-space: nowrap; }
.ch-title { flex: 1; font-size: 14px; color: var(--text-primary); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.ch-date { font-size: 12px; color: var(--text-muted); white-space: nowrap; }
.ch-words { font-size: 12px; color: var(--text-muted); white-space: nowrap; }
.ch-price {
  display: inline-flex; align-items: center; gap: 3px;
  font-size: 12px; color: #f39c12; font-weight: 600;
  white-space: nowrap; margin-right: 8px;
}
.ch-free {
  font-size: 12px; color: var(--spotify-green); white-space: nowrap; margin-right: 8px;
}
.chapter-empty { text-align: center; padding: 40px; color: var(--text-muted); }
.empty-block { padding: 80px 0; }

@media (max-width: 768px) {
  .hero-content { flex-direction: column; align-items: center; padding: 24px; }
  .hero-cover img { width: 140px; height: 186px; }
  .hero-info { text-align: center; }
  .hero-meta, .hero-rating, .hero-stats, .hero-actions { justify-content: center; }
  .hero-title { font-size: 22px; }
  .chapter-item .ch-date, .chapter-item .ch-words { display: none; }
}
</style>
