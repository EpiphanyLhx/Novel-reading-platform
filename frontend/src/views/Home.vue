<template>
  <section class="home">
    <!-- Continue Reading / Recommendations -->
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
  </section>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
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

// 有历史就显示历史，没有就取首页前6本作为推荐
const displayContinue = computed(() => {
  if (continueBooks.value.length) return continueBooks.value.slice(0, 6)
  return novels.value.slice(0, 6)
})

onMounted(async () => {
  load()
  if (hasToken.value) {
    try {
      const res = await getReadingHistory(1, 6)
      continueBooks.value = res.data?.records || []
    } catch (e) {}
  }
})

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
.home { padding: 8px 0; }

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

@media (max-width: 768px) {
  .continue-card { width: 260px; }
  .novel-card { width: 150px; }
}
</style>
