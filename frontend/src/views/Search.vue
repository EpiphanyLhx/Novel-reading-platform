<template>
  <section class="search-page" v-loading="loading">
    <div class="section-head">
      <h2>搜索结果 · "{{ keyword }}"</h2>
    </div>
    <div class="novel-grid" v-if="results.length">
      <article class="novel-card" v-for="item in results" :key="item.id"
               @click="$router.push(`/novel/${item.id}`)">
        <div class="card-cover">
          <img :src="item.cover || 'https://via.placeholder.com/160x200/282828/7c7c7c?text=' + item.title?.charAt(0)"
               :alt="item.title" loading="lazy" />
        </div>
        <div class="card-body">
          <h3>{{ item.title }}</h3>
          <p>{{ item.authorName || '佚名' }}</p>
          <p class="desc">{{ item.description?.substring(0, 40) }}{{ item.description?.length > 40 ? '…' : '' }}</p>
        </div>
      </article>
    </div>
    <div class="empty-state" v-if="!loading && results.length === 0">
      <el-icon :size="48" color="#333"><Search /></el-icon>
      <p>未找到相关小说</p>
    </div>
  </section>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { searchNovels } from '../api/novel'

const route = useRoute()
const keyword = ref('')
const results = ref([])
const loading = ref(false)

onMounted(() => { keyword.value = route.query.q || ''; doSearch() })
watch(() => route.query.q, (v) => { keyword.value = v || ''; doSearch() })

async function doSearch() {
  if (!keyword.value) return
  loading.value = true
  try { const res = await searchNovels(keyword.value); results.value = res.data || [] }
  finally { loading.value = false }
}
</script>

<style scoped>
.search-page { padding: 8px 0; }
.section-head { margin-bottom: 24px; }
.section-head h2 { font-size: 18px; font-weight: 600; color: var(--text-secondary); }
.novel-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, 180px);
  gap: 20px;
}
.novel-card {
  background: var(--bg-surface); border-radius: var(--radius-card);
  overflow: hidden; cursor: pointer;
  transition: background .25s, transform .2s;
}
.novel-card:hover { background: var(--bg-hover); transform: translateY(-2px); }
.card-cover { aspect-ratio: 3/4; overflow: hidden; }
.card-cover img { width: 100%; height: 100%; object-fit: cover; }
.card-body { padding: 12px 14px 16px; }
.card-body h3 {
  font-size: 15px; font-weight: 700; color: var(--text-primary);
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
  margin-bottom: 4px;
}
.card-body p { font-size: 12px; color: var(--text-muted); margin-bottom: 4px; }
.desc { color: var(--text-secondary) !important; }
.empty-state {
  display: flex; flex-direction: column; align-items: center;
  padding: 80px 0; color: var(--text-muted);
}
.empty-state p { margin-top: 12px; font-size: 14px; }
</style>
