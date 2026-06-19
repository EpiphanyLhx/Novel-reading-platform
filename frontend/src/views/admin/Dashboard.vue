<template>
  <div class="dashboard">
    <h2 class="page-title">数据概览</h2>

    <!-- Stats Cards -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon novels">
          <el-icon :size="28"><Document /></el-icon>
        </div>
        <div class="stat-body">
          <div class="stat-value">{{ stats.novelCount ?? '-' }}</div>
          <div class="stat-label">小说总数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon chapters">
          <el-icon :size="28"><Memo /></el-icon>
        </div>
        <div class="stat-body">
          <div class="stat-value">{{ stats.chapterCount ?? '-' }}</div>
          <div class="stat-label">章节总数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon users">
          <el-icon :size="28"><UserFilled /></el-icon>
        </div>
        <div class="stat-body">
          <div class="stat-value">{{ stats.userCount ?? '-' }}</div>
          <div class="stat-label">用户总数</div>
        </div>
      </div>
    </div>

    <!-- Recent Novels -->
    <div class="section">
      <div class="section-header">
        <h3>最近小说</h3>
        <el-button text type="primary" @click="$router.push('/admin/novels')">
          查看全部 <el-icon><ArrowRight /></el-icon>
        </el-button>
      </div>
      <el-table :data="recentNovels" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="title" label="小说标题" min-width="200">
          <template #default="{ row }">
            <span class="novel-title-link">{{ row.title }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="authorName" label="作者" width="120" />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column prop="wordCount" label="字数" width="100">
          <template #default="{ row }">
            {{ formatWordCount(row.wordCount) }}
          </template>
        </el-table-column>
        <el-table-column prop="clickCount" label="点击" width="90" />
        <el-table-column prop="updateTime" label="更新时间" width="170">
          <template #default="{ row }">
            {{ formatDate(row.updateTime) }}
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getStats, getAdminNovels, getUsers } from '../../api/admin'
import { Document, Memo, UserFilled, ArrowRight } from '@element-plus/icons-vue'

const loading = ref(false)
const stats = ref({ novelCount: 0, chapterCount: 0, userCount: 0 })
const recentNovels = ref([])

function formatDate(dateStr) {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
}

function formatWordCount(count) {
  if (!count) return '0'
  if (count >= 10000) return (count / 10000).toFixed(1) + '万'
  return count.toLocaleString()
}

onMounted(async () => {
  loading.value = true
  try {
    const [statsRes, novelsRes, usersRes] = await Promise.all([
      getStats(),
      getAdminNovels(1, 10),
      getUsers(1, 1)
    ])
    if (statsRes.code === 200) {
      stats.value.novelCount = statsRes.data.novelCount
      stats.value.chapterCount = statsRes.data.chapterCount
    }
    if (usersRes.code === 200 && usersRes.data) {
      stats.value.userCount = usersRes.data.total
    }
    if (novelsRes.code === 200 && novelsRes.data) {
      recentNovels.value = novelsRes.data.records || []
    }
  } catch (e) {
    console.error('Failed to load dashboard data:', e)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.dashboard {
  max-width: 1200px;
}
.page-title {
  font-size: 22px;
  font-weight: 700;
  color: #1a1a2e;
  margin: 0 0 24px;
}
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 20px;
  margin-bottom: 32px;
}
.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  transition: transform 0.2s;
}
.stat-card:hover {
  transform: translateY(-2px);
}
.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.stat-icon.novels {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
}
.stat-icon.chapters {
  background: linear-gradient(135deg, #f093fb, #f5576c);
  color: #fff;
}
.stat-icon.users {
  background: linear-gradient(135deg, #4facfe, #00f2fe);
  color: #fff;
}
.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a2e;
  line-height: 1.2;
}
.stat-label {
  font-size: 13px;
  color: #999;
  margin-top: 4px;
}
.section {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.section-header h3 {
  font-size: 17px;
  font-weight: 600;
  color: #1a1a2e;
  margin: 0;
}
.novel-title-link {
  color: #667eea;
  cursor: pointer;
}
.novel-title-link:hover {
  text-decoration: underline;
}
</style>
