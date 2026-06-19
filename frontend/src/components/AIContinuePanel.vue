<template>
  <div class="ai-continue-panel" :class="{ expanded }">
    <!-- 触发器 -->
    <button type="button" class="ai-trigger" @click="toggle" v-if="!expanded">
      <el-icon :size="18"><MagicStick /></el-icon>
      AI 续写
      <span class="trigger-hint" v-if="!hasConfig">（请先配置API）</span>
    </button>

    <!-- 展开面板 -->
    <div class="ai-panel-body" v-if="expanded">
      <div class="panel-header">
        <span class="panel-title">
          <el-icon :size="16" color="var(--spotify-green)"><MagicStick /></el-icon>
          AI 智能续写
        </span>
        <button type="button" class="close-btn" @click="expanded = false">
          <el-icon :size="16"><Close /></el-icon>
        </button>
      </div>

      <!-- 参数设置区域 -->
      <div class="params-row">
        <div class="param-item">
          <label class="param-label">
            创意度
            <span class="param-val">{{ temperature.toFixed(1) }}</span>
          </label>
          <input
            type="range"
            class="param-slider"
            min="0.1" max="2.0" step="0.1"
            v-model.number="temperature"
          />
          <div class="param-range-labels">
            <span>严谨</span><span>平衡</span><span>创意</span>
          </div>
        </div>
        <div class="param-divider" />
        <div class="param-item">
          <label class="param-label">
            续写字数
            <span class="param-val">{{ wordCount }}字</span>
          </label>
          <div class="word-presets">
            <button
              v-for="wc in wordPresets"
              :key="wc.value"
              class="preset-btn"
              :class="{ active: wordCount === wc.value }"
              @click="wordCount = wc.value"
              type="button"
            >{{ wc.label }}</button>
          </div>
        </div>
      </div>

      <!-- 上下文预览 -->
      <div class="context-section">
        <div class="context-label">
          续写上下文 <span class="context-hint">— AI将基于以下内容的最后部分进行续写</span>
        </div>
        <div class="context-preview">
          {{ contextPreview }}
        </div>
      </div>

      <!-- 生成按钮 -->
      <button
        type="button"
        class="generate-btn"
        :disabled="generating || !contextPreview"
        @click="handleGenerate"
      >
        <el-icon :size="18" :class="{ 'spin-icon': generating }">
          <Loading v-if="generating" /><MagicStick v-else />
        </el-icon>
        {{ generating ? generatingText : '开始生成续写' }}
      </button>

      <!-- 生成结果预览 -->
      <div class="result-section" v-if="generatedText">
        <div class="result-header">
          <span class="result-title">
            <el-icon :size="14" color="var(--spotify-green)"><Document /></el-icon>
            生成结果
          </span>
          <span class="result-meta">约 {{ generatedWordCount }} 字</span>
        </div>
        <div class="result-body">
          {{ generatedText }}
        </div>
        <div class="result-actions">
          <button type="button" class="result-btn retry" @click="handleGenerate" :disabled="generating">
            <el-icon :size="14"><RefreshRight /></el-icon>
            重新生成
          </button>
          <button type="button" class="result-btn adopt" @click="handleAdopt">
            <el-icon :size="14"><Check /></el-icon>
            一键采纳插入
          </button>
        </div>
      </div>

      <!-- 错误提示 -->
      <div class="error-section" v-if="errorMsg">
        <el-icon :size="16" color="var(--text-negative)"><CircleClose /></el-icon>
        <span>{{ errorMsg }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { loadAIConfig, hasAIConfig } from '../utils/crypto'
import { aiContinue } from '../api/ai'

const props = defineProps({
  content: { type: String, default: '' }
})
const emit = defineEmits(['adopt'])

const expanded = ref(false)
const hasConfig = ref(hasAIConfig())
const temperature = ref(0.8)
const wordCount = ref(500)
const generating = ref(false)
const generatedText = ref('')
const errorMsg = ref('')
const generatingText = ref('')

const wordPresets = [
  { label: '200字', value: 200 },
  { label: '500字', value: 500 },
  { label: '1000字', value: 1000 },
  { label: '2000字', value: 2000 }
]

const generatingPhrases = [
  'AI正在构思剧情…',
  '正在生成续写内容…',
  '打磨文字中…',
  '即将完成…'
]

// 截取上下文最后部分发送给AI（避免token超限）
const contextPreview = computed(() => {
  const text = props.content || ''
  // 取最后1500个字符作为上下文
  if (text.length > 1500) {
    return '…' + text.slice(-1500)
  }
  return text || '（暂无内容，AI将从头开始创作）'
})

const contextLength = computed(() => {
  return (props.content || '').length
})

const generatedWordCount = computed(() => {
  return (generatedText.value || '').length
})

async function toggle() {
  hasConfig.value = hasAIConfig()
  if (!hasConfig.value) {
    ElMessage.warning('请先配置AI大模型API密钥')
    return
  }
  expanded.value = true
  generatedText.value = ''
  errorMsg.value = ''
}

watch(() => props.content, () => {
  generatedText.value = ''
  errorMsg.value = ''
})

async function handleGenerate() {
  const config = await loadAIConfig()
  if (!config || !config.apiKey) {
    errorMsg.value = '未配置API密钥，请先在设置中配置'
    ElMessage.warning('请先配置AI大模型API密钥')
    return
  }

  generating.value = true
  errorMsg.value = ''
  generatedText.value = ''
  generatingText.value = generatingPhrases[0]

  // 轮换提示文字
  let phraseIdx = 0
  const phraseTimer = setInterval(() => {
    phraseIdx = (phraseIdx + 1) % generatingPhrases.length
    generatingText.value = generatingPhrases[phraseIdx]
  }, 2000)

  try {
    const res = await aiContinue({
      context: props.content || '',
      temperature: temperature.value,
      maxTokens: Math.ceil(wordCount.value * 2.5), // 中文约1字=2-3token
      apiKey: config.apiKey,
      endpoint: config.endpoint,
      model: config.model
    })
    generatedText.value = res.data?.generatedText || ''
    if (!generatedText.value) {
      errorMsg.value = 'AI未返回有效内容，请重试'
    }
  } catch (e) {
    errorMsg.value = e.response?.data?.message || '生成失败，请检查网络和API配置'
  } finally {
    clearInterval(phraseTimer)
    generating.value = false
    generatingText.value = ''
  }
}

function handleAdopt() {
  if (!generatedText.value) return
  emit('adopt', generatedText.value)
  ElMessage.success('AI续写内容已插入编辑器')
  expanded.value = false
  generatedText.value = ''
  errorMsg.value = ''
}
</script>

<style scoped>
.ai-continue-panel {
  margin-top: 12px;
}

.ai-trigger {
  display: inline-flex; align-items: center; gap: 8px;
  background: linear-gradient(135deg, rgba(30,215,96,.12), rgba(100,108,255,.12));
  border: 1px solid rgba(30,215,96,.25);
  border-radius: 999px; color: var(--spotify-green);
  font-size: 13px; font-weight: 700; font-family: var(--font-family);
  text-transform: uppercase; letter-spacing: 1.2px;
  padding: 10px 22px; cursor: pointer;
  transition: all .2s;
}
.ai-trigger:hover {
  border-color: var(--spotify-green);
  background: linear-gradient(135deg, rgba(30,215,96,.18), rgba(100,108,255,.18));
  transform: translateY(-1px);
  box-shadow: 0 4px 20px rgba(30,215,96,.15);
}
.trigger-hint {
  font-size: 11px; font-weight: 400; text-transform: none;
  color: var(--text-muted);
}

.ai-panel-body {
  background: var(--bg-surface);
  border: 1px solid var(--border-strong);
  border-radius: 12px;
  padding: 20px;
  display: flex; flex-direction: column; gap: 18px;
}

.panel-header {
  display: flex; justify-content: space-between; align-items: center;
}
.panel-title {
  display: inline-flex; align-items: center; gap: 8px;
  font-size: 14px; font-weight: 700; color: var(--text-primary);
  text-transform: uppercase; letter-spacing: 1px;
}
.close-btn {
  background: transparent; border: none;
  color: var(--text-muted); cursor: pointer;
  padding: 4px; border-radius: 50%;
  display: flex; align-items: center;
  transition: all .15s;
}
.close-btn:hover { color: var(--text-primary); background: var(--bg-hover); }

/* 参数行 */
.params-row {
  display: flex; gap: 0;
  background: var(--bg-elevated);
  border: 1px solid var(--border-subtle);
  border-radius: 10px;
  padding: 16px 20px;
}
.param-item {
  flex: 1;
}
.param-divider {
  width: 1px;
  background: var(--border-strong);
  margin: 0 20px;
  align-self: stretch;
}
.param-label {
  display: flex; justify-content: space-between; align-items: center;
  font-size: 11px; font-weight: 700; color: var(--text-muted);
  text-transform: uppercase; letter-spacing: 0.8px;
  margin-bottom: 8px;
}
.param-val {
  color: var(--spotify-green);
  font-size: 13px;
}

.param-slider {
  width: 100%;
  height: 4px;
  -webkit-appearance: none; appearance: none;
  background: var(--border-strong);
  border-radius: 2px;
  outline: none;
  cursor: pointer;
}
.param-slider::-webkit-slider-thumb {
  -webkit-appearance: none; appearance: none;
  width: 16px; height: 16px;
  border-radius: 50%;
  background: var(--spotify-green);
  cursor: pointer;
  box-shadow: 0 2px 6px rgba(0,0,0,.3);
}
.param-range-labels {
  display: flex; justify-content: space-between;
  font-size: 9px; color: var(--text-muted);
  margin-top: 4px;
}

.word-presets {
  display: flex; gap: 6px; flex-wrap: wrap;
}
.preset-btn {
  background: transparent; border: 1px solid var(--border-strong);
  border-radius: 999px; color: var(--text-secondary);
  font-size: 11px; font-weight: 600; font-family: var(--font-family);
  padding: 5px 12px; cursor: pointer;
  transition: all .15s;
}
.preset-btn:hover { border-color: var(--spotify-green); color: var(--spotify-green); }
.preset-btn.active {
  background: rgba(30,215,96,.15);
  border-color: var(--spotify-green);
  color: var(--spotify-green);
}

/* 上下文 */
.context-section {
  border: 1px solid var(--border-subtle);
  border-radius: 8px; overflow: hidden;
}
.context-label {
  padding: 8px 14px;
  font-size: 11px; font-weight: 700; color: var(--text-muted);
  text-transform: uppercase; letter-spacing: 0.8px;
  border-bottom: 1px solid var(--border-subtle);
  background: var(--bg-elevated);
}
.context-hint {
  font-weight: 400; text-transform: none;
}
.context-preview {
  padding: 10px 14px;
  font-size: 12px; color: var(--text-secondary);
  line-height: 1.8;
  max-height: 100px; overflow-y: auto;
  white-space: pre-wrap; word-break: break-word;
}

/* 生成按钮 */
.generate-btn {
  display: inline-flex; align-items: center; justify-content: center; gap: 8px;
  width: 100%;
  background: linear-gradient(135deg, var(--spotify-green), #1db954);
  border: none; border-radius: 999px;
  color: #000; font-size: 14px; font-weight: 700;
  font-family: var(--font-family);
  text-transform: uppercase; letter-spacing: 1.4px;
  padding: 12px 28px; cursor: pointer;
  transition: all .25s;
}
.generate-btn:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 6px 28px rgba(30,215,96,.3);
}
.generate-btn:disabled {
  opacity: .6; cursor: default; transform: none;
}
.spin-icon { animation: spin 1s linear infinite; }
@keyframes spin { to { transform: rotate(360deg); } }

/* 生成结果 */
.result-section {
  background: var(--bg-elevated);
  border: 1px solid var(--border-subtle);
  border-radius: 10px; overflow: hidden;
}
.result-header {
  display: flex; justify-content: space-between; align-items: center;
  padding: 10px 16px;
  border-bottom: 1px solid var(--border-subtle);
}
.result-title {
  display: inline-flex; align-items: center; gap: 6px;
  font-size: 12px; font-weight: 700; color: var(--text-primary);
}
.result-meta {
  font-size: 11px; color: var(--spotify-green);
}
.result-body {
  padding: 16px;
  font-size: 14px; color: var(--text-primary);
  line-height: 2;
  max-height: 300px; overflow-y: auto;
  white-space: pre-wrap; word-break: break-word;
}
.result-actions {
  display: flex; gap: 10px;
  padding: 12px 16px;
  border-top: 1px solid var(--border-subtle);
}
.result-btn {
  display: inline-flex; align-items: center; gap: 6px;
  border-radius: 999px;
  font-size: 12px; font-weight: 700; font-family: var(--font-family);
  text-transform: uppercase; letter-spacing: 0.8px;
  padding: 8px 18px; cursor: pointer;
  transition: all .15s;
  border: none;
}
.result-btn.retry {
  background: transparent; border: 1px solid var(--border-strong);
  color: var(--text-secondary);
}
.result-btn.retry:hover { border-color: var(--text-primary); color: var(--text-primary); }
.result-btn.retry:disabled { opacity: .5; cursor: default; }
.result-btn.adopt {
  background: var(--spotify-green); color: #000;
  transition: transform .2s;
}
.result-btn.adopt:hover { transform: scale(1.04); }

/* 错误 */
.error-section {
  display: flex; align-items: center; gap: 8px;
  padding: 12px 16px;
  background: rgba(243,114,127,.08);
  border: 1px solid rgba(243,114,127,.2);
  border-radius: 8px;
  font-size: 13px; color: var(--text-negative);
}
</style>
