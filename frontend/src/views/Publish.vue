<template>
  <section class="publish">
    <div class="page-head">
      <h2>创作中心</h2>
      <button class="create-btn" @click="showCreate = true">
        <el-icon :size="16"><Plus /></el-icon> 创建新作品
      </button>
    </div>

    <!-- Create Dialog -->
    <el-dialog v-model="showCreate" title="创建新作品" width="560px" destroy-on-close>
      <el-form :model="form" label-position="top">
        <el-form-item>
          <label class="field-label">作品名称</label>
          <el-input v-model="form.title" placeholder="给你的作品起个响亮的名字" size="large" />
        </el-form-item>
        <el-form-item>
          <label class="field-label">分类</label>
          <el-select v-model="form.categoryId" placeholder="选择分类" size="large" style="width:100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <label class="field-label">封面 <span class="opt">(URL 选填)</span></label>
          <el-input v-model="form.cover" placeholder="https://..." size="large" />
        </el-form-item>
        <el-form-item>
          <label class="field-label">简介</label>
          <el-input v-model="form.description" type="textarea" :rows="4"
            placeholder="简单介绍一下你的作品…" />
        </el-form-item>
      </el-form>
      <template #footer>
        <button class="dialog-cancel" @click="showCreate = false">取消</button>
        <button class="dialog-ok" :disabled="creating" @click="handleCreate">
          {{ creating ? '创建中…' : '创建' }}
        </button>
      </template>
    </el-dialog>

    <!-- Novel List -->
    <div class="novel-list" v-loading="loading">
      <div class="novel-card" v-for="item in novels" :key="item.id">
        <div class="nc-cover">
          <img :src="item.cover || 'https://placehold.co/100x134/282828/7c7c7c?text=' + item.title?.charAt(0)" />
        </div>
        <div class="nc-body">
          <div class="nc-header">
            <h3>{{ item.title }}</h3>
            <span class="nc-status" :class="item.status === 2 ? 'done' : 'live'">
              {{ item.status === 2 ? '已完结' : '连载中' }}
            </span>
          </div>
          <div class="nc-stats">
            <div class="nc-stat">
              <span class="ns-num">{{ item.chapterCount || 0 }}</span>
              <span class="ns-label">章节</span>
            </div>
            <div class="nc-stat">
              <span class="ns-num">{{ fmtWords(item.wordCount) }}</span>
              <span class="ns-label">字数</span>
            </div>
            <div class="nc-stat">
              <span class="ns-num">{{ fmtNum(item.clickCount) }}</span>
              <span class="ns-label">点击</span>
            </div>
            <div class="nc-stat">
              <span class="ns-num">{{ fmtNum(item.collectCount) }}</span>
              <span class="ns-label">收藏</span>
            </div>
          </div>
          <p class="nc-desc" v-if="item.description">
            {{ item.description?.substring(0, 80) }}{{ item.description?.length > 80 ? '…' : '' }}
          </p>
        </div>
        <div class="nc-actions">
          <button class="action-btn primary" @click="$router.push(`/publish/${item.id}`)">
            <el-icon :size="14"><Edit /></el-icon> 章节
          </button>
          <button class="action-btn" @click="$router.push(`/novel/${item.id}`)">
            <el-icon :size="14"><View /></el-icon> 预览
          </button>
        </div>
      </div>

      <div class="empty-block" v-if="!loading && novels.length === 0">
        <el-icon :size="56" color="#333"><Edit /></el-icon>
        <h3>还没有作品</h3>
        <p>创建你的第一部小说吧</p>
        <button class="empty-btn" @click="showCreate = true">创建作品</button>
      </div>
    </div>
  </section>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getMyNovels, getCategories, createNovel } from '../api/novel'
import { ElMessage } from 'element-plus'

const novels = ref([])
const categories = ref([])
const loading = ref(false)
const creating = ref(false)
const showCreate = ref(false)
const form = reactive({ title: '', categoryId: null, cover: '', description: '' })

onMounted(async () => {
  loading.value = true
  try {
    const [nr, cr] = await Promise.all([getMyNovels(), getCategories()])
    novels.value = nr.data || []
    categories.value = cr.data || []
  } finally { loading.value = false }
})

async function handleCreate() {
  if (!form.title || !form.categoryId) { ElMessage.warning('请填写作品名称和分类'); return }
  creating.value = true
  try {
    await createNovel(form)
    ElMessage.success('创建成功')
    showCreate.value = false
    form.title = ''; form.categoryId = null; form.cover = ''; form.description = ''
    const res = await getMyNovels()
    novels.value = res.data || []
  } catch (e) { ElMessage.error(e.response?.data?.message || '创建失败') }
  finally { creating.value = false }
}

function fmtWords(w) { return w > 10000 ? (w/10000).toFixed(1)+'万字' : (w||0)+'字' }
function fmtNum(n) { return n > 10000 ? (n/10000).toFixed(1)+'万' : String(n||0) }
</script>

<style scoped>
.publish { padding: 8px 0; }
.page-head {
  display: flex; justify-content: space-between; align-items: center;
  margin-bottom: 28px;
}
.page-head h2 { font-size: 24px; font-weight: 700; color: var(--text-primary); }
.create-btn {
  display: inline-flex; align-items: center; gap: 8px;
  background: var(--spotify-green); border: none;
  border-radius: 999px; color: #000;
  font-size: 13px; font-weight: 700; font-family: var(--font-family);
  text-transform: uppercase; letter-spacing: 1.2px;
  padding: 10px 24px; cursor: pointer;
  transition: transform .2s;
}
.create-btn:hover { transform: scale(1.04); }

/* List */
.novel-list { display: flex; flex-direction: column; gap: 10px; }
.novel-card {
  display: flex; gap: 20px; align-items: flex-start;
  background: var(--bg-surface); border-radius: 10px;
  padding: 20px 24px; border: 1px solid var(--border-subtle);
  transition: background .2s;
}
.novel-card:hover { background: var(--bg-hover); }
.nc-cover img {
  width: 80px; height: 107px; border-radius: 6px; object-fit: cover;
}
.nc-body { flex: 1; min-width: 0; }
.nc-header { display: flex; align-items: center; gap: 10px; margin-bottom: 10px; }
.nc-header h3 { font-size: 17px; font-weight: 700; color: var(--text-primary); }
.nc-status {
  padding: 2px 8px; border-radius: 999px;
  font-size: 10px; font-weight: 700; text-transform: uppercase; letter-spacing: 0.5px;
}
.nc-status.live { background: rgba(30,215,96,.12); color: var(--spotify-green); }
.nc-status.done { background: rgba(255,164,43,.12); color: var(--text-warning); }
.nc-stats { display: flex; gap: 24px; margin-bottom: 8px; }
.nc-stat { text-align: center; }
.ns-num { display: block; font-size: 16px; font-weight: 700; color: var(--text-primary); }
.ns-label { font-size: 10px; color: var(--text-muted); text-transform: uppercase; letter-spacing: 0.5px; }
.nc-desc { font-size: 13px; color: var(--text-secondary); line-height: 1.6; }
.nc-actions {
  display: flex; flex-direction: column; gap: 8px; flex-shrink: 0;
}
.action-btn {
  display: inline-flex; align-items: center; gap: 6px;
  background: transparent; border: 1px solid var(--border-strong);
  border-radius: 999px; color: var(--text-secondary);
  font-size: 11px; font-weight: 700; font-family: var(--font-family);
  text-transform: uppercase; letter-spacing: 1px;
  padding: 7px 16px; cursor: pointer; text-align: center;
  transition: all .15s;
}
.action-btn:hover { border-color: var(--text-primary); color: var(--text-primary); }
.action-btn.primary { border-color: var(--spotify-green); color: var(--spotify-green); }
.action-btn.primary:hover { background: rgba(30,215,96,.1); }

/* Dialog */
.field-label {
  display: block; margin-bottom: 6px;
  font-size: 12px; font-weight: 700; color: var(--text-secondary);
  text-transform: uppercase; letter-spacing: 1px;
}
.opt { font-weight: 400; text-transform: none; letter-spacing: normal; color: var(--text-muted); }
.dialog-cancel {
  background: transparent; border: 1px solid var(--border-strong);
  border-radius: 999px; color: var(--text-primary);
  font-size: 13px; font-weight: 700; font-family: var(--font-family);
  text-transform: uppercase; letter-spacing: 1.4px;
  padding: 8px 24px; cursor: pointer; margin-right: 12px;
}
.dialog-ok {
  background: var(--spotify-green); border: none;
  border-radius: 999px; color: #000;
  font-size: 13px; font-weight: 700; font-family: var(--font-family);
  text-transform: uppercase; letter-spacing: 1.4px;
  padding: 8px 24px; cursor: pointer;
  transition: transform .2s;
}
.dialog-ok:hover { transform: scale(1.04); }
.dialog-ok:disabled { opacity: .6; cursor: default; transform: none; }

/* Empty */
.empty-block {
  display: flex; flex-direction: column; align-items: center;
  padding: 80px 0; color: var(--text-muted); text-align: center;
}
.empty-block h3 { font-size: 18px; margin: 16px 0 8px; color: var(--text-primary); }
.empty-block p { font-size: 14px; margin-bottom: 20px; }
.empty-btn {
  background: var(--spotify-green); border: none;
  border-radius: 999px; color: #000;
  font-size: 14px; font-weight: 700; font-family: var(--font-family);
  text-transform: uppercase; letter-spacing: 1.4px;
  padding: 10px 28px; cursor: pointer;
}

@media (max-width: 768px) {
  .novel-card { flex-wrap: wrap; }
  .nc-actions { flex-direction: row; width: 100%; justify-content: flex-end; }
}
</style>
