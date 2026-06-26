<template>
  <section class="home">
    <!-- ===== Hero Section with Spline 3D Background ===== -->
    <div class="hero-section">
      <spline-viewer
        url="https://prod.spline.design/n5u6rMXxqABGczdZ/scene.splinecode"
        loading="lazy"
        events-target="global"
        class="hero-spline"
      ></spline-viewer>
      <div class="hero-spline-bottom"></div>
      <div class="hero-content" :class="{ 'hero-content-visible': heroVisible }">
        <div class="hero-text">
          <span class="hero-badge">NEW · 沉浸体验</span>
          <h1 class="hero-title">在字里行间<br /><span class="hero-highlight">发现无限世界</span></h1>
          <p class="hero-desc">
            海量精品小说 · AI智能推荐 · 沉浸式阅读体验<br />
            你的下一本好书，从这里开始
          </p>
          <div class="hero-actions">
            <button class="hero-cta" @click="scrollToContent">开始探索</button>
            <button class="hero-secondary" @click="$router.push('/bookshelf')">我的书架</button>
          </div>
        </div>
        <!-- Decorative floating elements that blend with 3D scene -->
        <div class="hero-floating">
          <span class="float-item f1">阅</span>
          <span class="float-item f2">读</span>
          <span class="float-item f3">创</span>
          <span class="float-item f4">想</span>
        </div>
      </div>
    </div>

    <!-- Continue Reading / Recommendations -->
    <div class="content-section" ref="contentRef">
      <div class="continue-section" v-if="hasToken">
        <div class="section-head">
          <h2>{{ continueBooks.length ? '继续阅读' : '推荐阅读' }}</h2>
          <router-link to="/history" class="see-all" v-if="continueBooks.length">查看全部</router-link>
        </div>
        <div class="continue-scroll">
          <div class="continue-card" v-for="item in displayContinue" :key="item.novelId || item.id"
              @click="goRead(item)">
            <div class="cc-cover">
              <img :src="item.novelCover || item.cover || 'https://placehold.co/120x160/282828/7c7c7c?text=书'" />
            </div>
            <div class="cc-info">
              <h4>{{ item.novelTitle || item.title }}</h4>
              <p v-if="item.chapterTitle">读到 {{ item.chapterTitle }}</p>
              <p v-else>{{ item.authorName || '佚名' }} · {{ item.categoryName }}</p>
              <span class="cc-time" v-if="item.readTime">{{ fmtRelative(item.readTime) }}</span>
              <span class="cc-tag" v-else>{{ item.status === 2 ? '已完结' : '连载中' }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- Latest Updates -->
      <div class="section-head">
        <h2>最近更新</h2>
      </div>
      <div class="novel-grid" v-loading="loading">
        <article class="novel-card" v-for="item in novels" :key="item.id"
                @click="$router.push(`/novel/${item.id}`)">
          <div class="card-cover">
            <img :src="item.cover || 'https://placehold.co/160x214/282828/7c7c7c?text=' + item.title?.charAt(0)"
                :alt="item.title" loading="lazy" />
            <span class="status-tag" :class="item.status === 2 ? 'done' : 'live'">
              {{ item.status === 2 ? '完结' : '连载' }}
            </span>
            <span class="vip-tag" v-if="item.isVip">VIP</span>
            <button class="play-btn" @click.stop="$router.push(`/novel/${item.id}`)">
              <el-icon :size="18"><CaretRight /></el-icon>
            </button>
          </div>
          <div class="card-body">
            <h3 class="card-title">{{ item.title }}</h3>
            <p class="card-meta">{{ item.authorName || '佚名' }} · {{ item.categoryName }}</p>
            <p class="card-desc">{{ brief(item.description, 36) }}</p>
            <div class="card-stats">
              <span class="rating"><el-icon :size="13"><StarFilled /></el-icon> {{ item.rating }}</span>
              <span>{{ fmtWords(item.wordCount) }}</span>
            </div>
          </div>
        </article>
      </div>
      <div class="pagination-row" v-if="total > size">
        <el-pagination background layout="prev, pager, next"
          :total="total" :page-size="size"
          v-model:current-page="page" @current-change="load" />
      </div>
    </div>
  </section>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { getHomeNovels } from '../api/novel'
import { getReadingHistory } from '../api/reading'

const router = useRouter()
const hasToken = ref(!!localStorage.getItem('token'))
const novels = ref([])
const continueBooks = ref([])
const loading = ref(false)
const page = ref(1)
const size = 20
const total = ref(0)

// Hero animation state
const heroVisible = ref(false)
const contentRef = ref(null)

// Responsive check
const isMobile = ref(false)
let resizeTimer = null

function checkMobile() {
  isMobile.value = window.innerWidth <= 768
}

// 有历史就显示历史，没有就取首页前6本作为推荐
const displayContinue = computed(() => {
  if (continueBooks.value.length) return continueBooks.value.slice(0, 6)
  return novels.value.slice(0, 6)
})

onMounted(async () => {
  checkMobile()
  window.addEventListener('resize', () => {
    clearTimeout(resizeTimer)
    resizeTimer = setTimeout(checkMobile, 150)
  })

  load()
  if (hasToken.value) {
    try {
      const res = await getReadingHistory(1, 6)
      continueBooks.value = res.data?.records || []
    } catch (e) {}
  }
  // Trigger hero content animation with a small delay
  setTimeout(() => { heroVisible.value = true }, 200)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', checkMobile)
  clearTimeout(resizeTimer)
})

function scrollToContent() {
  contentRef.value?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

async function load() {
  loading.value = true
  try {
    const res = await getHomeNovels(page.value, size)
    novels.value = res.data.records || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}

function goRead(item) {
  if (item.novelId) {
    router.push(`/novel/${item.novelId}/chapter/${item.chapterId}`)
  } else {
    router.push(`/novel/${item.id}`)
  }
}

function brief(text, max) {
  if (!text) return ''
  return text.length > max ? text.substring(0, max) + '…' : text
}
function fmtWords(w) {
  return w > 10000 ? (w / 10000).toFixed(1) + '万字' : (w || 0) + '字'
}
function fmtRelative(t) {
  if (!t) return ''
  const diff = Date.now() - new Date(t).getTime()
  const mins = Math.floor(diff / 60000)
  if (mins < 60) return mins + '分钟前'
  if (mins < 1440) return Math.floor(mins / 60) + '小时前'
  return Math.floor(mins / 1440) + '天前'
}
</script>

<style scoped>
.home { padding: 0; }

/* ===== Hero Section ===== */
.hero-section {
  position: relative;
  margin: 0 -24px;
  overflow: hidden;
  border-radius: 12px;
}

.hero-spline {
  display: block;
  width: 100%;
  height: 100%;
  min-height: 520px;
  border: none;
  outline: none;
}

/* Cover Spline branding + dark platform for buttons */
.hero-spline-bottom {
  position: absolute;
  inset: auto 0 0 0;
  height: 42%;
  background: linear-gradient(
    to top,
    var(--bg-deep, #121212) 0%,
    var(--bg-deep, #121212) 13%,
    rgba(18, 18, 18, 0.7) 45%,
    transparent 100%
  );
  z-index: 1;
  pointer-events: none;
}

.hero-content {
  position: absolute;
  inset: 0;
  z-index: 3;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px 24px;
  opacity: 0;
  transform: translateY(16px);
  transition: opacity 0.8s ease, transform 0.8s ease;
  pointer-events: none;
}
.hero-content-visible {
  opacity: 1;
  transform: translateY(0);
}
.hero-content-visible .hero-text {
  pointer-events: auto;
}

.hero-text {
  text-align: center;
  max-width: 680px;
  pointer-events: none;
}

.hero-badge {
  display: inline-block;
  padding: 6px 16px;
  border-radius: var(--radius-pill);
  background: rgba(var(--spotify-green-rgb), 0.15);
  border: 1px solid rgba(var(--spotify-green-rgb), 0.3);
  color: var(--spotify-green);
  font-size: 11px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 2px;
  margin-bottom: 24px;
}

.hero-title {
  font-size: 48px;
  font-weight: 800;
  color: var(--text-primary);
  line-height: 1.2;
  margin: 0 0 16px;
  letter-spacing: -0.5px;
  text-shadow: 0 2px 20px rgba(0, 0, 0, 0.7), 0 1px 4px rgba(0, 0, 0, 0.5);
}
.hero-highlight {
  color: #000;
}

.hero-desc {
  font-size: 16px;
  color: var(--spotify-green);
  line-height: 1.7;
  margin-bottom: 32px;
  text-shadow: 0 1px 8px rgba(0, 0, 0, 0.6);
}

.hero-actions {
  display: flex;
  gap: 14px;
  justify-content: center;
  flex-wrap: wrap;
}

.hero-cta {
  padding: 14px 36px;
  border: none;
  border-radius: var(--radius-pill);
  background: var(--spotify-green);
  color: #000;
  font-size: 15px;
  font-weight: 700;
  font-family: var(--font-family);
  text-transform: uppercase;
  letter-spacing: var(--letter-spacing-btn);
  cursor: pointer;
  transition: transform .2s, background .2s, box-shadow .2s;
  box-shadow: 0 4px 20px rgba(var(--spotify-green-rgb), 0.3);
}
.hero-cta:hover {
  transform: scale(1.05);
  background: var(--spotify-green-alt);
  box-shadow: 0 6px 28px rgba(var(--spotify-green-rgb), 0.45);
}

.hero-secondary {
  padding: 14px 36px;
  border: 1px solid var(--border-strong);
  border-radius: var(--radius-pill);
  background: rgba(255, 255, 255, 0.06);
  color: var(--text-primary);
  font-size: 15px;
  font-weight: 700;
  font-family: var(--font-family);
  text-transform: uppercase;
  letter-spacing: var(--letter-spacing-btn);
  cursor: pointer;
  transition: background .2s, border-color .2s;
  backdrop-filter: blur(6px);
}
.hero-secondary:hover {
  background: rgba(255, 255, 255, 0.12);
  border-color: var(--text-secondary);
}

/* Floating decorative characters */
.hero-floating {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}
.float-item {
  position: absolute;
  font-size: clamp(32px, 5vw, 64px);
  font-weight: 900;
  color: rgba(255, 255, 255, 0.04);
  animation: floatDrift 8s ease-in-out infinite;
  user-select: none;
}
.float-item.f1 {
  top: 15%;
  left: 10%;
  animation-delay: 0s;
  animation-duration: 9s;
}
.float-item.f2 {
  top: 60%;
  left: 80%;
  animation-delay: -2s;
  animation-duration: 10s;
}
.float-item.f3 {
  top: 25%;
  left: 75%;
  animation-delay: -4s;
  animation-duration: 8.5s;
}
.float-item.f4 {
  top: 70%;
  left: 15%;
  animation-delay: -6s;
  animation-duration: 9.5s;
}

@keyframes floatDrift {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  25% {
    transform: translateY(-12px) rotate(2deg);
  }
  50% {
    transform: translateY(4px) rotate(-1deg);
  }
  75% {
    transform: translateY(-8px) rotate(1deg);
  }
}

/* ===== Content Section ===== */
.content-section {
  padding-top: 32px;
}

/* ---- Continue Section ---- */
.continue-section { margin-bottom: 32px; }
.section-head {
  display: flex; align-items: baseline; justify-content: space-between;
  margin-bottom: 16px;
}
.section-head h2 { font-size: 22px; font-weight: 700; color: var(--text-primary); }
.see-all { font-size: 13px; font-weight: 700; color: var(--text-secondary); text-decoration: none; text-transform: uppercase; letter-spacing: 1px; }
.see-all:hover { color: var(--spotify-green); }
.continue-scroll {
  display: flex; gap: 14px; overflow-x: auto; padding-bottom: 4px;
}
.continue-card {
  flex-shrink: 0; width: 300px;
  display: flex; gap: 14px; align-items: center;
  background: var(--bg-surface); border-radius: 10px;
  padding: 14px; cursor: pointer; border: 1px solid var(--border-subtle);
  transition: background .2s;
}
.continue-card:hover { background: var(--bg-hover); }
.cc-cover img { width: 64px; height: 85px; border-radius: 4px; object-fit: cover; }
.cc-info { flex: 1; min-width: 0; }
.cc-info h4 { font-size: 14px; font-weight: 700; color: var(--text-primary); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; margin-bottom: 4px; }
.cc-info p { font-size: 12px; color: var(--text-secondary); margin-bottom: 4px; }
.cc-time { font-size: 11px; color: var(--text-muted); }
.cc-tag { font-size: 11px; color: var(--spotify-green); font-weight: 600; }

/* ---- Grid ---- */
.novel-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  justify-content: center;
}
.novel-card {
  width: 180px;
  background: var(--bg-surface); border-radius: 8px; overflow: hidden;
  cursor: pointer; transition: background .25s, transform .2s; position: relative;
}
.novel-card:hover { background: var(--bg-hover); transform: translateY(-2px); }
.novel-card:hover .play-btn { opacity: 1; transform: translate(-50%, -50%) translateY(0); }
.card-cover { position: relative; aspect-ratio: 3 / 4; overflow: hidden; }
.card-cover img { width: 100%; height: 100%; object-fit: cover; transition: transform .25s; }
.novel-card:hover .card-cover img { transform: scale(1.04); }
.status-tag { position: absolute; top: 8px; left: 8px; padding: 2px 8px; border-radius: 999px; font-size: 10px; font-weight: 700; text-transform: uppercase; letter-spacing: 0.8px; }
.status-tag.live { background: var(--spotify-green); color: #000; }
.status-tag.done { background: rgba(255,164,43,.15); color: var(--text-warning); }
.vip-tag {
  position: absolute; top: 8px; right: 8px;
  padding: 2px 8px; border-radius: 999px;
  font-size: 10px; font-weight: 800; text-transform: uppercase; letter-spacing: 0.8px;
  background: linear-gradient(135deg, #f5af19, #f12711);
  color: #fff;
}
.play-btn {
  position: absolute; bottom: 10px; right: 10px;
  width: 40px; height: 40px; border-radius: 50%; background: var(--spotify-green);
  border: none; color: #000; display: flex; align-items: center; justify-content: center;
  cursor: pointer; opacity: 0; transform: translate(-50%, -50%) translateY(8px);
  transition: all .25s; box-shadow: 0 8px 24px rgba(0,0,0,0.5);
}
.card-body { padding: 12px 14px 16px; }
.card-title { font-size: 15px; font-weight: 700; color: var(--text-primary); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; margin-bottom: 4px; }
.card-meta { font-size: 12px; color: var(--text-muted); margin-bottom: 6px; }
.card-desc { font-size: 12px; color: var(--text-secondary); line-height: 1.5; margin-bottom: 10px; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.card-stats { display: flex; justify-content: space-between; font-size: 12px; color: var(--text-secondary); }
.rating { display: flex; align-items: center; gap: 4px; color: var(--spotify-green); }
.pagination-row { margin-top: 40px; display: flex; justify-content: center; }

/* ---- Responsive ---- */
@media (max-width: 768px) {
  .hero-section {
    margin: 0 -16px;
    border-radius: 8px;
  }
  .hero-spline {
    min-height: 340px;
  }
  .hero-spline-bottom { height: 38%; }
  .hero-content {
    padding: 32px 20px;
  }
  .hero-title {
    font-size: 28px;
  }
  .hero-desc {
    font-size: 14px;
  }
  .hero-badge {
    font-size: 10px;
    padding: 4px 12px;
    margin-bottom: 16px;
  }
  .hero-cta,
  .hero-secondary {
    padding: 12px 24px;
    font-size: 13px;
  }
  .continue-card { width: 260px; }
  .novel-card { width: 150px; }
  .content-section { padding-top: 20px; }
  .float-item { font-size: 28px; }
}
</style>
