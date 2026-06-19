<template>
  <section class="cat-page" v-loading="loading">
    <div class="section-head"><h2>分类浏览</h2></div>
    <div class="novel-grid" v-if="novels.length">
      <article class="novel-card" v-for="item in novels" :key="item.id"
               @click="$router.push(`/novel/${item.id}`)">
        <div class="card-cover">
          <img :src="item.cover || 'https://via.placeholder.com/160x200/282828/7c7c7c?text=' + item.title?.charAt(0)"
               :alt="item.title" loading="lazy" />
          <button class="play-btn" @click.stop="$router.push(`/novel/${item.id}`)">
            <el-icon :size="18"><CaretRight /></el-icon>
          </button>
        </div>
        <div class="card-body">
          <h3>{{ item.title }}</h3>
          <p>{{ item.authorName || '佚名' }} · {{ item.categoryName }}</p>
          <p class="desc">{{ item.description?.substring(0, 36) }}{{ item.description?.length > 36 ? '…' : '' }}</p>
        </div>
      </article>
    </div>
    <div class="empty-state" v-if="!loading && novels.length === 0">
      <el-icon :size="48" color="#333"><Document /></el-icon>
      <p>暂无小说</p>
    </div>
    <div class="pagination-row" v-if="total > size">
      <el-pagination background layout="prev, pager, next"
        :total="total" :page-size="size"
        v-model:current-page="page" @current-change="load" />
    </div>
  </section>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { getByCategory } from '../api/novel'

const route = useRoute()
const novels = ref([])
const loading = ref(false)
const page = ref(1)
const size = 20
const total = ref(0)

onMounted(load)
watch(() => route.params.id, () => { page.value = 1; load() })

async function load() {
  loading.value = true
  try {
    const res = await getByCategory(route.params.id, page.value, size)
    novels.value = res.data.records || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}
</script>

<style scoped>
.cat-page { padding: 8px 0; }
.section-head { margin-bottom: 24px; }
.section-head h2 { font-size: 24px; font-weight: 700; color: var(--text-primary); }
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
.novel-card:hover .play-btn { opacity: 1; transform: translate(-50%, -50%) translateY(0); }
.card-cover { position: relative; aspect-ratio: 3/4; overflow: hidden; }
.card-cover img {
  width: 100%; height: 100%; object-fit: cover;
  transition: transform .25s;
}
.novel-card:hover .card-cover img { transform: scale(1.04); }
.play-btn {
  position: absolute; bottom: 10px; right: 10px;
  width: 40px; height: 40px; border-radius: var(--radius-circle);
  background: var(--spotify-green); border: none; color: #000;
  display: flex; align-items: center; justify-content: center;
  cursor: pointer; opacity: 0;
  transform: translate(-50%, -50%) translateY(8px);
  transition: all .25s; box-shadow: var(--shadow-heavy);
}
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
.pagination-row { margin-top: 40px; display: flex; justify-content: center; }
</style>
