<template>
  <div class="novel-manage">
    <div class="page-header">
      <h2 class="page-title">小说管理</h2>
      <div class="header-actions">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索小说标题…"
          clearable
          :prefix-icon="Search"
          style="width: 240px"
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        />
      </div>
    </div>

    <div class="table-card">
      <el-table
        :data="novels"
        stripe
        v-loading="loading"
        style="width: 100%"
        @sort-change="handleSortChange"
      >
        <el-table-column prop="id" label="ID" width="70" sortable="custom" />
        <el-table-column prop="title" label="小说标题" min-width="200">
          <template #default="{ row }">
            <router-link :to="`/novel/${row.id}`" target="_blank" class="novel-link">
              {{ row.title }}
            </router-link>
          </template>
        </el-table-column>
        <el-table-column prop="authorName" label="作者" width="120" />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column prop="wordCount" label="字数" width="100" sortable="custom">
          <template #default="{ row }">
            {{ formatWordCount(row.wordCount) }}
          </template>
        </el-table-column>
        <el-table-column prop="clickCount" label="点击" width="90" sortable="custom" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : row.status === 2 ? 'info' : 'warning'" size="small">
              {{ statusMap[row.status] || '未知' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="更新时间" width="170" sortable="custom">
          <template #default="{ row }">
            {{ formatDate(row.updateTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-popconfirm
              title="确定要永久删除该小说吗？此操作不可恢复，所有章节将被一并删除。"
              confirm-button-text="确认删除"
              cancel-button-text="取消"
              @confirm="handleDelete(row)"
            >
              <template #reference>
                <el-button type="danger" size="small" :icon="Delete" text>
                  删除
                </el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper" v-if="total > 0">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next"
          background
          @size-change="loadNovels"
          @current-change="loadNovels"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAdminNovels, deleteNovel } from '../../api/admin'
import { ElMessage } from 'element-plus'
import { Search, Delete } from '@element-plus/icons-vue'

const loading = ref(false)
const novels = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(20)
const searchKeyword = ref('')

const statusMap = { 1: '连载', 2: '完结', 3: '停更' }

function formatDate(dateStr) {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
}

function formatWordCount(count) {
  if (!count) return '0'
  if (count >= 10000) return (count / 10000).toFixed(1) + '万'
  return count.toLocaleString()
}

async function loadNovels() {
  loading.value = true
  try {
    const res = await getAdminNovels(currentPage.value, pageSize.value)
    if (res.code === 200 && res.data) {
      novels.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (e) {
    ElMessage.error('加载小说列表失败')
  } finally {
    loading.value = false
  }
}

async function handleDelete(row) {
  try {
    const res = await deleteNovel(row.id)
    if (res.code === 200) {
      ElMessage.success(`小说「${row.title}」已删除`)
      loadNovels()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '删除失败')
  }
}

function handleSearch() {
  // Simple client-side filter - or could call a search API
  currentPage.value = 1
  loadNovels()
}

function handleSortChange() {
  // For now, reload
}

onMounted(() => {
  loadNovels()
})
</script>

<style scoped>
.novel-manage { max-width: 1200px; }
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
  margin-bottom: 24px;
}
.page-title {
  font-size: 22px;
  font-weight: 700;
  color: #1a1a2e;
  margin: 0;
}
.table-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}
.novel-link {
  color: #667eea;
  text-decoration: none;
  font-weight: 500;
}
.novel-link:hover {
  text-decoration: underline;
}
.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: stretch;
  }
  .table-card {
    padding: 16px;
    overflow-x: auto;
  }
}
</style>
