<template>
  <el-dialog
    v-model="visible"
    title="AI 大模型配置"
    width="520px"
    :close-on-click-modal="false"
    destroy-on-close
  >
    <div class="ai-settings">
      <div class="settings-desc">
        <el-icon :size="16" color="var(--spotify-green)"><InfoFilled /></el-icon>
        <span>配置您的第三方大模型API，密钥将在本地加密存储，不会上传至服务器。</span>
      </div>

      <el-form label-position="top" class="settings-form">
        <el-form-item>
          <label class="field-label">
            API 密钥
            <span class="label-hint">— 支持 OpenAI / DeepSeek / 通义千问 等兼容接口</span>
          </label>
          <el-input
            v-model="form.apiKey"
            :type="showKey ? 'text' : 'password'"
            placeholder="sk-xxxxxxxxxxxxxxxx"
            size="large"
          >
            <template #suffix>
              <button class="toggle-btn" @click="showKey = !showKey" type="button">
                <el-icon :size="16"><View v-if="!showKey" /><Hide v-else /></el-icon>
              </button>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item>
          <label class="field-label">API 端点</label>
          <el-input
            v-model="form.endpoint"
            placeholder="https://api.openai.com/v1/chat/completions"
            size="large"
          />
          <p class="endpoint-hint">
            常见端点：OpenAI <code>api.openai.com</code> |
            DeepSeek <code>api.deepseek.com</code> |
            通义千问 <code>dashscope.aliyuncs.com</code>
          </p>
        </el-form-item>

        <el-form-item>
          <label class="field-label">模型名称</label>
          <el-input
            v-model="form.model"
            placeholder="gpt-4o / deepseek-chat / qwen-turbo"
            size="large"
          />
        </el-form-item>
      </el-form>

      <!-- 连通性验证 -->
      <div class="test-section">
        <button
          type="button"
          class="test-btn"
          :disabled="testing || !form.apiKey || !form.endpoint"
          @click="handleTest"
        >
          <el-icon :size="16" :class="{ 'spin-icon': testing }">
            <Loading v-if="testing" /><Connection v-else />
          </el-icon>
          {{ testing ? '验证中…' : '连通性验证' }}
        </button>
        <span v-if="testResult" class="test-result" :class="testResult.success ? 'success' : 'fail'">
          <el-icon :size="14">
            <CircleCheck v-if="testResult.success" /><CircleClose v-else />
          </el-icon>
          {{ testResult.message }}
        </span>
      </div>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <button type="button" class="footer-btn secondary" @click="handleClear" v-if="hasSaved">
          <el-icon :size="14"><Delete /></el-icon> 清除配置
        </button>
        <div class="footer-right">
          <button type="button" class="footer-btn cancel" @click="visible = false">取消</button>
          <button
            type="button"
            class="footer-btn save"
            :disabled="saving || !form.apiKey || !form.endpoint || !form.model"
            @click="handleSave"
          >
            {{ saving ? '保存中…' : '保存配置' }}
          </button>
        </div>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { saveAIConfig, loadAIConfig, removeAIConfig, hasAIConfig } from '../utils/crypto'
import { aiTestConnection } from '../api/ai'

const props = defineProps({
  modelValue: { type: Boolean, default: false }
})
const emit = defineEmits(['update:modelValue', 'saved'])

const visible = ref(false)
const showKey = ref(false)
const saving = ref(false)
const testing = ref(false)
const hasSaved = ref(false)
const testResult = ref(null)

const form = reactive({
  apiKey: '',
  endpoint: 'https://api.openai.com/v1/chat/completions',
  model: 'gpt-4o'
})

watch(() => props.modelValue, async (val) => {
  visible.value = val
  if (val) {
    testResult.value = null
    hasSaved.value = hasAIConfig()
    const saved = await loadAIConfig()
    if (saved) {
      form.apiKey = saved.apiKey || ''
      form.endpoint = saved.endpoint || 'https://api.openai.com/v1/chat/completions'
      form.model = saved.model || 'gpt-4o'
    }
  }
})

watch(visible, (val) => {
  emit('update:modelValue', val)
})

async function handleTest() {
  testing.value = true
  testResult.value = null
  try {
    const res = await aiTestConnection({
      apiKey: form.apiKey,
      endpoint: form.endpoint,
      model: form.model
    })
    testResult.value = {
      success: res.data.success,
      message: res.data.message
    }
  } catch (e) {
    testResult.value = {
      success: false,
      message: e.response?.data?.message || '连接失败，请检查配置'
    }
  } finally {
    testing.value = false
  }
}

async function handleSave() {
  saving.value = true
  try {
    await saveAIConfig({
      apiKey: form.apiKey,
      endpoint: form.endpoint,
      model: form.model
    })
    hasSaved.value = true
    ElMessage.success('AI配置已加密保存')
    emit('saved')
    visible.value = false
  } catch (e) {
    ElMessage.error('保存失败: ' + (e.message || '未知错误'))
  } finally {
    saving.value = false
  }
}

async function handleClear() {
  removeAIConfig()
  form.apiKey = ''
  form.endpoint = 'https://api.openai.com/v1/chat/completions'
  form.model = 'gpt-4o'
  hasSaved.value = false
  testResult.value = null
  ElMessage.success('配置已清除')
}
</script>

<style scoped>
.ai-settings {
  display: flex; flex-direction: column; gap: 16px;
}
.settings-desc {
  display: flex; align-items: flex-start; gap: 8px;
  padding: 12px 16px;
  background: rgba(30, 215, 96, .06);
  border: 1px solid rgba(30, 215, 96, .15);
  border-radius: 8px;
  font-size: 13px; color: var(--text-secondary); line-height: 1.5;
}
.settings-form {
  margin-top: 4px;
}
.field-label {
  display: block; margin-bottom: 6px;
  font-size: 12px; font-weight: 700; color: var(--text-secondary);
  text-transform: uppercase; letter-spacing: 1px;
}
.label-hint {
  font-weight: 400; text-transform: none;
  color: var(--text-muted); font-size: 11px;
}
.toggle-btn {
  background: none; border: none; color: var(--text-muted);
  cursor: pointer; padding: 4px;
  display: flex; align-items: center;
}
.toggle-btn:hover { color: var(--text-primary); }
.endpoint-hint {
  margin: 4px 0 0;
  font-size: 11px; color: var(--text-muted); line-height: 1.6;
}
.endpoint-hint code {
  background: rgba(255,255,255,.08);
  padding: 1px 6px; border-radius: 3px;
  font-size: 11px; color: var(--spotify-green);
}

.test-section {
  display: flex; align-items: center; gap: 14px;
  padding-top: 4px;
}
.test-btn {
  display: inline-flex; align-items: center; gap: 6px;
  background: transparent; border: 1px solid var(--border-strong);
  border-radius: 999px; color: var(--text-secondary);
  font-size: 12px; font-weight: 700; font-family: var(--font-family);
  text-transform: uppercase; letter-spacing: 0.8px;
  padding: 8px 18px; cursor: pointer;
  transition: all .15s; white-space: nowrap;
}
.test-btn:hover:not(:disabled) {
  border-color: var(--spotify-green);
  color: var(--spotify-green);
}
.test-btn:disabled { opacity: .5; cursor: default; }
.test-result {
  display: inline-flex; align-items: center; gap: 5px;
  font-size: 12px; font-weight: 600;
}
.test-result.success { color: var(--spotify-green); }
.test-result.fail { color: var(--text-negative); }

.spin-icon { animation: spin 1s linear infinite; }
@keyframes spin { to { transform: rotate(360deg); } }

.dialog-footer {
  display: flex; justify-content: space-between; align-items: center;
}
.footer-right {
  display: flex; gap: 10px; margin-left: auto;
}
.footer-btn {
  display: inline-flex; align-items: center; gap: 5px;
  border-radius: 999px;
  font-size: 13px; font-weight: 700; font-family: var(--font-family);
  text-transform: uppercase; letter-spacing: 1.2px;
  padding: 8px 22px; cursor: pointer; transition: all .15s;
  border: none;
}
.footer-btn.cancel {
  background: transparent; border: 1px solid var(--border-strong);
  color: var(--text-secondary);
}
.footer-btn.cancel:hover { border-color: var(--text-primary); color: var(--text-primary); }
.footer-btn.save {
  background: var(--spotify-green); color: #000;
  transition: transform .2s;
}
.footer-btn.save:hover { transform: scale(1.04); }
.footer-btn.save:disabled { opacity: .6; cursor: default; transform: none; }
.footer-btn.secondary {
  background: transparent; border: 1px solid var(--border-strong);
  color: var(--text-negative);
}
.footer-btn.secondary:hover {
  background: rgba(243,114,127,.08);
}
</style>
