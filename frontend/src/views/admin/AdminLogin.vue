<template>
  <div class="admin-login-wrapper">
    <div class="admin-login-card">
      <div class="login-header">
        <div class="admin-icon">
          <el-icon :size="32"><Lock /></el-icon>
        </div>
        <h1>管理后台</h1>
        <p>请使用管理员账号登录</p>
      </div>
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        @submit.prevent
      >
        <el-form-item prop="username">
          <label class="field-label">用户名</label>
          <el-input
            v-model="form.username"
            placeholder="输入管理员账号"
            size="large"
            :prefix-icon="User"
            @keyup.enter="focusPassword"
          />
        </el-form-item>
        <el-form-item prop="password">
          <label class="field-label">密码</label>
          <el-input
            ref="passwordRef"
            v-model="form.password"
            type="password"
            placeholder="输入密码"
            size="large"
            show-password
            :prefix-icon="Lock"
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <button
          class="login-btn"
          :disabled="loading"
          @click="handleLogin"
        >
          <el-icon v-if="loading" class="is-loading"><Loading /></el-icon>
          {{ loading ? '登录中…' : '登 录' }}
        </button>
      </el-form>
      <p class="login-hint">
        固定管理员账号：admin / admin
      </p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAdminStore } from '../../stores/admin'
import { adminLogin } from '../../api/admin'
import { ElMessage } from 'element-plus'
import { Lock, User, Loading } from '@element-plus/icons-vue'

const router = useRouter()
const adminStore = useAdminStore()
const loading = ref(false)
const formRef = ref(null)
const passwordRef = ref(null)
const form = reactive({ username: '', password: '' })

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

function focusPassword() {
  passwordRef.value?.focus()
}

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const res = await adminLogin(form.username, form.password)
    if (res.code === 200) {
      adminStore.setAdmin(res.data, res.data.token)
      ElMessage.success('登录成功')
      router.push('/admin/dashboard')
    } else {
      ElMessage.error(res.message || '登录失败')
    }
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '用户名或密码错误')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.admin-login-wrapper {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  padding: 20px;
}
.admin-login-card {
  width: 100%;
  max-width: 420px;
  background: #fff;
  border-radius: 16px;
  padding: 48px 40px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}
.login-header {
  text-align: center;
  margin-bottom: 36px;
}
.admin-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  margin-bottom: 16px;
}
.login-header h1 {
  font-size: 26px;
  font-weight: 700;
  color: #1a1a2e;
  margin: 0 0 8px;
}
.login-header p {
  color: #666;
  font-size: 14px;
  margin: 0;
}
.field-label {
  display: block;
  margin-bottom: 8px;
  font-size: 13px;
  font-weight: 600;
  color: #333;
  letter-spacing: 0.5px;
}
.login-btn {
  width: 100%;
  height: 46px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 8px;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  margin-top: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}
.login-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
}
.login-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}
.login-hint {
  text-align: center;
  margin-top: 24px;
  font-size: 12px;
  color: #999;
}
</style>
