<template>
  <section class="history">
    <div class="section-head"><h2>阅读历史</h2></div>

    <div class="history-list" v-if="records.length" v-loading="loading">
      <div class="history-item" v-for="item in records" :key="item.id"
           @click="$router.push(`/novel/${item.novelId}`)">
        <div class="item-cover">
          <img :src="item.novelCover || 'https://placehold.co/72x96/282828/7c7c7c?text=书'"
               :alt="item.novelTitle" />
        </div>
        <div class="item-body">
          <h3>{{ item.novelTitle || '未知小说' }}</h3>
          <p class="item-time">{{ fmtTime(item.readTime) }}</p>
        </div>
        <el-icon :size="14" class="arrow"><ArrowRight /></el-icon>
      </div>
    </div>

    <div class="empty-state" v-if="!loading && records.length === 0">
      <el-icon :size="56" color="#333"><Clock /></el-icon>
      <h3>暂无阅读记录</h3>
      <p>去首页看看有什么好书吧</p>
      <router-link to="/" class="browse-link">发现好书</router-link>
    </div>

    <div class="pagination-row" v-if="total > size">
      <el-pagination background layout="prev, pager, next"
        :total="total" :page-size="size"
        v-model:current-page="page" @current-change="load" />
    </div>
  </section>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getReadingHistory } from '../api/reading'

const records = ref([])
const loading = ref(false)
const page = ref(1)
const size = 20
const total = ref(0)

onMounted(load)

async function load() {
  loading.value = true
  try {
    const res = await getReadingHistory(page.value, size)
    records.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally { loading.value = false }
}

function fmtTime(t) {
  if (!t) return ''
  const d = new Date(t)
  const now = new Date()
  const diff = now - d
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return Math.floor(diff / 60000) + ' 分钟前'
  if (diff < 86400000) return Math.floor(diff / 3600000) + ' 小时前'
  if (diff < 604800000) return Math.floor(diff / 86400000) + ' 天前'
  return t.substring(0, 10)
}
</script>

<style scoped>
.history { padding: 8px 0; max-width: 720px; }
.section-head { margin-bottom: 24px; }
.section-head h2 { font-size: 24px; font-weight: 700; color: var(--text-primary); }

.history-list { display: flex; flex-direction: column; gap: 6px; }
.history-item {
  display: flex; align-items: center; gap: 16px;
  background: var(--bg-surface); border-radius: 10px;
  padding: 14px 20px; border: 1px solid var(--border-subtle);
  cursor: pointer; transition: background .2s;
}
.history-item:hover { background: var(--bg-hover); }

.item-cover img {
  width: 56px; height: 74px; border-radius: 4px; object-fit: cover;
}
.item-body { flex: 1; min-width: 0; }
.item-body h3 {
  font-size: 15px; font-weight: 700; color: var(--text-primary);
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
  margin-bottom: 4px;
}
.item-time { font-size: 12px; color: var(--text-muted); }
.arrow { color: var(--text-muted); flex-shrink: 0; }

.empty-state {
  display: flex; flex-direction: column; align-items: center;
  padding: 80px 0; color: var(--text-muted); text-align: center;
}
.empty-state h3 { font-size: 18px; margin: 16px 0 8px; color: var(--text-primary); }
.empty-state p { font-size: 14px; margin-bottom: 20px; }
.browse-link {
  color: var(--spotify-green); text-decoration: none;
  font-size: 13px; font-weight: 700; text-transform: uppercase;
  letter-spacing: 1.4px;
}

.pagination-row { margin-top: 32px; display: flex; justify-content: center; }
</style>
