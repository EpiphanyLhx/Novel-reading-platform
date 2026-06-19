<template>
  <section class="profile-page">
    <div class="profile-layout">
      <!-- Left: Avatar + Stats + Links -->
      <aside class="profile-sidebar">
        <div class="avatar-card">
          <div class="avatar-circle">
            {{ (form.nickname || form.username || '?').charAt(0).toUpperCase() }}
          </div>
          <h2>{{ form.nickname || form.username }}</h2>
          <p class="handle">@{{ form.username }}</p>
          <p class="joined" v-if="form.createTime">
            <el-icon :size="12"><Calendar /></el-icon>
            加入于 {{ form.createTime?.substring(0, 10) }}
          </p>
        </div>

        <div class="stats-card">
          <div class="stat-row">
            <div class="stat">
              <span class="stat-num">{{ bookshelfCount }}</span>
              <span class="stat-text">书架</span>
            </div>
            <div class="stat">
              <span class="stat-num">{{ historyCount }}</span>
              <span class="stat-text">读过</span>
            </div>
          </div>
        </div>

        <nav class="quick-links">
          <router-link to="/bookshelf" class="quick-link">
            <el-icon :size="16"><Collection /></el-icon> 我的书架
          </router-link>
          <router-link to="/history" class="quick-link">
            <el-icon :size="16"><Clock /></el-icon> 阅读历史
          </router-link>
          <router-link to="/publish" class="quick-link">
            <el-icon :size="16"><Edit /></el-icon> 创作中心
          </router-link>
        </nav>
      </aside>

      <!-- Right: Edit Form -->
      <main class="profile-main">
        <div class="form-card">
          <h3 class="form-title">编辑资料</h3>
          <el-form :model="form" label-position="top">
            <div class="form-row">
              <el-form-item>
                <label class="field-label">用户名</label>
                <el-input :model-value="form.username" disabled size="large" />
              </el-form-item>
              <el-form-item>
                <label class="field-label">昵称</label>
                <el-input v-model="form.nickname" placeholder="设置昵称" size="large" />
              </el-form-item>
            </div>
            <el-form-item>
              <label class="field-label">邮箱</label>
              <el-input v-model="form.email" placeholder="your@email.com" size="large" />
            </el-form-item>
            <el-form-item>
              <label class="field-label">
                新密码 <span class="opt">(留空不修改)</span>
              </label>
              <el-input v-model="form.password" type="password"
                placeholder="输入新密码" size="large" show-password />
            </el-form-item>
            <button class="save-btn" :disabled="saving" @click="handleSave">
              {{ saving ? '保存中…' : '保存修改' }}
            </button>
          </el-form>
        </div>
      </main>
    </div>
  </section>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getProfile, updateProfile } from '../api/user'
import { getBookshelf, getReadingHistory } from '../api/reading'
import { ElMessage } from 'element-plus'

const form = reactive({ username: '', nickname: '', email: '', password: '', createTime: '' })
const loading = ref(false)
const saving = ref(false)
const bookshelfCount = ref(0)
const historyCount = ref(0)

onMounted(async () => {
  loading.value = true
  try {
    const res = await getProfile()
    Object.assign(form, {
      username: res.data.username,
      nickname: res.data.nickname || '',
      email: res.data.email || '',
      createTime: res.data.createTime || '',
      password: ''
    })
  } finally { loading.value = false }

  try {
    const [shelf, history] = await Promise.all([
      getBookshelf(1, 1),
      getReadingHistory(1, 1)
    ])
    bookshelfCount.value = shelf.data?.total || 0
    historyCount.value = history.data?.total || 0
  } catch (e) {}
})

async function handleSave() {
  saving.value = true
  try {
    await updateProfile({
      nickname: form.nickname,
      email: form.email,
      password: form.password || undefined
    })
    ElMessage.success('修改成功')
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '保存失败')
  } finally { saving.value = false }
}
</script>

<style scoped>
.profile-page { padding: 8px 0; }
.profile-layout {
  display: grid; grid-template-columns: 280px 1fr; gap: 24px;
  align-items: start;
}

/* ---- Sidebar ---- */
.profile-sidebar { display: flex; flex-direction: column; gap: 16px; }
.avatar-card {
  background: var(--bg-surface); border-radius: 12px;
  padding: 32px 24px; text-align: center;
  border: 1px solid var(--border-subtle);
}
.avatar-circle {
  width: 80px; height: 80px; border-radius: 50%;
  background: linear-gradient(135deg, var(--spotify-green), #0f8);
  color: #000; font-size: 34px; font-weight: 800;
  display: flex; align-items: center; justify-content: center;
  margin: 0 auto 16px;
}
.avatar-card h2 {
  font-size: 20px; font-weight: 700; color: var(--text-primary);
  margin-bottom: 4px;
}
.handle { font-size: 13px; color: var(--text-muted); margin-bottom: 8px; }
.joined {
  font-size: 12px; color: var(--text-muted);
  display: flex; align-items: center; justify-content: center; gap: 4px;
}

.stats-card {
  background: var(--bg-surface); border-radius: 12px;
  padding: 20px 24px; border: 1px solid var(--border-subtle);
}
.stat-row { display: flex; justify-content: space-around; }
.stat { text-align: center; }
.stat-num { display: block; font-size: 28px; font-weight: 800; color: var(--spotify-green); }
.stat-text { font-size: 12px; color: var(--text-muted); text-transform: uppercase; letter-spacing: 0.5px; }

.quick-links {
  background: var(--bg-surface); border-radius: 12px;
  padding: 8px; border: 1px solid var(--border-subtle);
  display: flex; flex-direction: column; gap: 2px;
}
.quick-link {
  display: flex; align-items: center; gap: 10px;
  padding: 12px 16px; border-radius: 6px;
  color: var(--text-secondary); text-decoration: none;
  font-size: 14px; font-weight: 600;
  transition: all .15s;
}
.quick-link:hover { background: var(--bg-hover); color: var(--text-primary); }

/* ---- Main Form ---- */
.profile-main { min-width: 0; }
.form-card {
  background: var(--bg-surface); border-radius: 12px;
  padding: 32px; border: 1px solid var(--border-subtle);
}
.form-title {
  font-size: 20px; font-weight: 700; color: var(--text-primary);
  margin-bottom: 24px;
}
.form-row {
  display: grid; grid-template-columns: 1fr 1fr; gap: 16px;
}
.field-label {
  display: block; margin-bottom: 8px;
  font-size: 12px; font-weight: 700; color: var(--text-secondary);
  text-transform: uppercase; letter-spacing: 1px;
}
.opt { font-weight: 400; text-transform: none; letter-spacing: normal; color: var(--text-muted); }
.save-btn {
  width: 100%; height: 44px; margin-top: 8px;
  background: var(--spotify-green); border: none;
  border-radius: 999px; color: #000;
  font-size: 15px; font-weight: 700; font-family: var(--font-family);
  text-transform: uppercase; letter-spacing: 1.6px;
  cursor: pointer; transition: transform .2s;
}
.save-btn:hover { transform: scale(1.02); }
.save-btn:disabled { opacity: .6; cursor: default; transform: none; }

@media (max-width: 768px) {
  .profile-layout { grid-template-columns: 1fr; }
  .form-row { grid-template-columns: 1fr; }
  .profile-sidebar { order: 1; }
  .profile-main { order: 2; }
}
</style>
