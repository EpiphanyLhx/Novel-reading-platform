<template>
  <section class="bookshelf" v-loading="loading">
    <div class="section-head"><h2>我的书架</h2></div>
    <div class="grid" v-if="items.length">
      <article class="card" v-for="item in items" :key="item.novelId"
               @click="$router.push(`/novel/${item.novelId}`)">
        <div class="card-cover">
          <img :src="item.novelCover || 'https://via.placeholder.com/160x200/282828/7c7c7c?text=' + (item.novelTitle || '书').charAt(0)"
               :alt="item.novelTitle" loading="lazy" />
        </div>
        <div class="card-body">
          <h3>{{ item.novelTitle }}</h3>
          <p v-if="item.readTime">上次阅读 · {{ item.readTime?.substring(0, 10) }}</p>
        </div>
      </article>
    </div>
    <div class="empty-state" v-if="!loading && items.length === 0">
      <el-icon :size="48" color="#333"><Collection /></el-icon>
      <p>书架空空如也</p>
      <router-link to="/" class="browse-link">去发现好书</router-link>
    </div>
  </section>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getBookshelf } from '../api/reading'

const items = ref([])
const loading = ref(false)

onMounted(async () => {
  loading.value = true
  try { const res = await getBookshelf(); items.value = res.data.records || [] }
  finally { loading.value = false }
})
</script>

<style scoped>
.bookshelf { padding: 8px 0; }
.section-head { margin-bottom: 24px; }
.section-head h2 { font-size: 24px; font-weight: 700; color: var(--text-primary); }
.grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(160px, 1fr)); gap: 20px; }
.card {
  background: var(--bg-surface); border-radius: var(--radius-card);
  overflow: hidden; cursor: pointer;
  transition: background .25s, transform .2s;
}
.card:hover { background: var(--bg-hover); transform: translateY(-2px); }
.card-cover { aspect-ratio: 3/4; overflow: hidden; }
.card-cover img { width: 100%; height: 100%; object-fit: cover; }
.card-body { padding: 12px 14px 16px; }
.card-body h3 {
  font-size: 14px; font-weight: 700; color: var(--text-primary);
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
  margin-bottom: 4px;
}
.card-body p { font-size: 12px; color: var(--text-muted); }
.empty-state {
  display: flex; flex-direction: column; align-items: center;
  padding: 80px 0; color: var(--text-muted);
}
.empty-state p { margin: 12px 0 16px; font-size: 14px; }
.browse-link {
  color: var(--spotify-green); text-decoration: none;
  font-size: 13px; font-weight: 700; text-transform: uppercase;
  letter-spacing: var(--letter-spacing-btn);
}
</style>
