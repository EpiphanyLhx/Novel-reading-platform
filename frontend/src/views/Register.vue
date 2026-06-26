<template>
  <div class="auth-page">
    <!-- Spline 3D background -->
    <div class="auth-spline-bg">
      <spline-viewer
        url="https://prod.spline.design/n5u6rMXxqABGczdZ/scene.splinecode"
        loading="lazy"
        events-target="global"
        class="auth-spline-viewer"
      ></spline-viewer>
    </div>

    <!-- Register card -->
    <div class="auth-wrapper">
      <div class="auth-card" :class="{ 'auth-card-visible': cardVisible }">
        <div class="auth-brand">
          <span class="brand-icon">起</span>
          <h1>创建账户</h1>
          <p>免费注册，开始阅读之旅</p>
        </div>
        <el-form :model="form" :rules="rules" ref="formRef" label-position="top" @submit.prevent>
          <el-form-item prop="username">
            <label class="field-label">用户名</label>
            <el-input v-model="form.username" placeholder="3-20位字符" size="large" />
          </el-form-item>
          <el-form-item prop="password">
            <label class="field-label">密码</label>
            <el-input v-model="form.password" type="password"
              placeholder="6-20位字符" size="large" show-password />
          </el-form-item>
          <el-form-item>
            <label class="field-label">昵称 <span class="optional">(选填)</span></label>
            <el-input v-model="form.nickname" placeholder="给自己起个好听的名字" size="large" />
          </el-form-item>
          <el-form-item>
            <label class="field-label">邮箱 <span class="optional">(选填)</span></label>
            <el-input v-model="form.email" placeholder="your@email.com" size="large" />
          </el-form-item>
          <button class="submit-btn" :disabled="loading" @click="handleRegister">
            {{ loading ? '注册中…' : '注册' }}
          </button>
        </el-form>
        <p class="switch-link">
          已有账号？<router-link to="/login">立即登录</router-link>
        </p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import { register } from '../api/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const formRef = ref(null)
const cardVisible = ref(false)
const isMobile = ref(false)
const form = reactive({ username: '', password: '', nickname: '', email: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度3-20位', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20位', trigger: 'blur' }]
}

onMounted(() => {
  isMobile.value = window.innerWidth <= 768
  setTimeout(() => { cardVisible.value = true }, 300)
})

async function handleRegister() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const res = await register(form)
    userStore.setUser(res.data, res.data.token)
    ElMessage.success('注册成功')
    router.push('/')
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '注册失败')
  } finally { loading.value = false }
}
</script>

<style scoped>
.auth-page {
  position: relative;
  margin: -24px -24px 0;
  min-height: calc(100vh - 112px);
  overflow: hidden;
}

.auth-spline-bg {
  position: absolute;
  inset: 0;
  z-index: 0;
}

.auth-spline-viewer {
  display: block;
  width: 100%;
  height: 100%;
  border: none;
  outline: none;
}

.auth-wrapper {
  position: relative;
  z-index: 2;
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100vh - 112px);
  padding: 24px;
}

.auth-card {
  width: 100%;
  max-width: 400px;
  background: rgba(24, 24, 24, 0.72);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: var(--radius-medium);
  padding: 40px 36px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  box-shadow:
    0 8px 32px rgba(0, 0, 0, 0.4),
    inset 0 1px 0 rgba(255, 255, 255, 0.04);
  opacity: 0;
  transform: translateY(12px);
  transition: opacity 0.6s ease, transform 0.6s ease;
}
.auth-card-visible {
  opacity: 1;
  transform: translateY(0);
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
.optional { font-weight: 400; text-transform: none; letter-spacing: normal; color: var(--text-muted); }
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

@media (max-width: 768px) {
  .auth-page {
    margin: -16px -16px 0;
    min-height: calc(100vh - 88px);
  }
  .auth-wrapper {
    min-height: calc(100vh - 88px);
    padding: 20px;
  }
  .auth-card {
    padding: 32px 24px;
    background: rgba(24, 24, 24, 0.82);
    backdrop-filter: blur(16px);
    -webkit-backdrop-filter: blur(16px);
  }
  .auth-brand h1 { font-size: 20px; }
}
</style>
