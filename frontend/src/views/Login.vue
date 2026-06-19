<template>
  <div class="auth-wrapper">
    <div class="auth-card">
      <div class="auth-brand">
        <span class="brand-icon">起</span>
        <h1>欢迎回来</h1>
        <p>登录你的起点账户</p>
      </div>
      <el-form :model="form" :rules="rules" ref="formRef" label-position="top" @submit.prevent>
        <el-form-item prop="username">
          <label class="field-label">用户名</label>
          <el-input v-model="form.username" placeholder="输入用户名" size="large" />
        </el-form-item>
        <el-form-item prop="password">
          <label class="field-label">密码</label>
          <el-input v-model="form.password" type="password"
            placeholder="输入密码" size="large" show-password
            @keyup.enter="handleLogin" />
        </el-form-item>
        <button class="submit-btn" :disabled="loading" @click="handleLogin">
          {{ loading ? '登录中…' : '登录' }}
        </button>
      </el-form>
      <p class="switch-link">
        还没有账号？<router-link to="/register">立即注册</router-link>
      </p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import { useAdminStore } from '../stores/admin'
import { login } from '../api/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const adminStore = useAdminStore()
const loading = ref(false)
const formRef = ref(null)
const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const res = await login(form)
    const data = res.data
    // 管理员登录 -> 跳转管理后台
    if (data.username === 'admin') {
      adminStore.setAdmin(data, data.token)
      ElMessage.success('管理员登录成功')
      router.push('/admin/dashboard')
    } else {
      userStore.setUser(data, data.token)
      ElMessage.success('登录成功')
      router.push('/')
    }
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '登录失败')
  } finally { loading.value = false }
}
</script>

<style scoped>
.auth-wrapper {
  display: flex; justify-content: center; align-items: center;
  min-height: calc(100vh - 220px);
}
.auth-card {
  width: 100%; max-width: 400px;
  background: var(--bg-surface);
  border-radius: var(--radius-medium);
  padding: 40px 36px;
  border: 1px solid var(--border-subtle);
}
.auth-brand { text-align: center; margin-bottom: 32px; }
.brand-icon {
  display: inline-flex; align-items: center; justify-content: center;
  width: 48px; height: 48px; border-radius: var(--radius-circle);
  background: var(--spotify-green); color: #000;
  font-size: 22px; font-weight: 800; margin-bottom: 16px;
}
.auth-brand h1 {
  font-size: 24px; font-weight: 700; color: var(--text-primary);
  margin-bottom: 4px;
}
.auth-brand p { color: var(--text-secondary); font-size: 14px; }
.field-label {
  display: block; margin-bottom: 8px;
  font-size: 12px; font-weight: 700; color: var(--text-secondary);
  text-transform: uppercase; letter-spacing: 1px;
}
.submit-btn {
  width: 100%; height: 44px;
  background: var(--spotify-green); border: none;
  border-radius: var(--radius-pill);
  color: #000; font-size: 15px; font-weight: 700;
  font-family: var(--font-family);
  text-transform: uppercase; letter-spacing: var(--letter-spacing-btn);
  cursor: pointer; transition: transform .2s, background .2s;
  margin-top: 8px;
}
.submit-btn:hover { transform: scale(1.02); background: var(--spotify-green-alt); }
.submit-btn:disabled { opacity: .6; cursor: default; transform: none; }
.switch-link {
  text-align: center; margin-top: 24px;
  font-size: 14px; color: var(--text-secondary);
}
.switch-link a {
  color: var(--spotify-green); text-decoration: none; font-weight: 600;
}
.switch-link a:hover { text-decoration: underline; }
</style>
