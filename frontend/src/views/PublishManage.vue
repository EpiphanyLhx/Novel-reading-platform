<template>
  <section class="manage">
    <div class="manage-head" v-if="novel">
      <div>
        <h2>{{ novel.title }}</h2>
        <p class="novel-meta">
          <span class="status-tag" :class="novel.status === 2 ? 'done' : 'live'">
            {{ novel.status === 2 ? '已完结' : '连载中' }}
          </span>
          {{ novel.chapterCount || chapters.length }}章 · {{ fmtWords(novel.wordCount) }}
        </p>
      </div>
      <button class="add-btn" @click="openAdd">
        <el-icon :size="16"><Plus /></el-icon> 新增章节
      </button>
    </div>

    <div class="chapter-list" v-loading="loading">
      <div class="chapter-row" v-for="ch in chapters" :key="ch.id">
        <span class="ch-no">第{{ ch.chapterNo }}章</span>
        <span class="ch-title">{{ ch.title }}</span>
        <span class="ch-meta">{{ ch.wordCount }}字 · {{ ch.createTime?.substring(0, 10) }}</span>
        <div class="ch-actions">
          <button class="action-btn" @click="editChapter(ch)">编辑</button>
          <button class="action-btn danger" @click="handleDelete(ch.id)">删除</button>
        </div>
      </div>

      <div class="empty-block" v-if="!loading && chapters.length === 0">
        <el-icon :size="48" color="#333"><Document /></el-icon>
        <p>还没有章节，点击上方按钮新增第一章</p>
      </div>
    </div>

    <el-dialog v-model="dialogVisible"
      :title="editing ? '编辑章节' : '新增章节'"
      width="760px" destroy-on-close :close-on-click-modal="false">
      <el-form label-position="top">
        <el-form-item>
          <label class="field-label">章节标题</label>
          <el-input v-model="chapterForm.title" placeholder="给这章起个名字" size="large" />
        </el-form-item>
        <el-form-item>
          <label class="field-label">
            章节内容
            <span class="upload-hint">— 可手写或导入文件</span>
            <button type="button" class="ai-settings-trigger" @click="showAISettings = true" title="AI大模型配置">
              <el-icon :size="15"><Setting /></el-icon>
              AI设置
            </button>
          </label>
          <RichEditor v-model="editorHtml" />
          <AIContinuePanel :content="chapterForm.content" @adopt="onAIAdopt" />
        </el-form-item>
      </el-form>

      <!-- 文件导入区域 -->
      <div class="import-section">
        <div class="import-header">
          <span class="import-label">
            <el-icon :size="14"><UploadFilled /></el-icon>
            从文件导入内容
          </span>
          <span class="import-desc">支持 .txt / .docx 文件，自动提取文字到章节内容</span>
        </div>

        <!-- 拖拽上传区 -->
        <div
          class="drop-zone"
          :class="{ 'dragover': isDragover, 'has-file': uploadedFileName }"
          @dragover.prevent="isDragover = true"
          @dragleave.prevent="isDragover = false"
          @drop.prevent="handleDrop"
          @click="$refs.fileInputRef.click()"
        >
          <input
            ref="fileInputRef"
            type="file"
            accept=".txt,.docx"
            style="display:none"
            @change="handleFileSelect"
          />

          <template v-if="uploading">
            <div class="upload-progress">
              <el-icon :size="28" class="spin-icon"><Loading /></el-icon>
              <p class="progress-text">{{ uploadStatusText }}</p>
              <div class="progress-bar-track">
                <div class="progress-bar-fill" :style="{ width: uploadProgress + '%' }"></div>
              </div>
            </div>
          </template>

          <template v-else-if="uploadedFileName">
            <div class="file-info">
              <div class="file-icon-row">
                <el-icon :size="32" color="var(--spotify-green)"><Document /></el-icon>
              </div>
              <p class="file-name">{{ uploadedFileName }}</p>
              <p class="file-size">{{ uploadedFileSize }}</p>

              <div class="import-actions">
                <label class="import-mode-label">
                  <input type="radio" v-model="importMode" value="append" />
                  <span>追加到现有内容末尾</span>
                </label>
                <label class="import-mode-label">
                  <input type="radio" v-model="importMode" value="replace" />
                  <span>替换现有内容</span>
                </label>
              </div>

              <div class="file-actions">
                <button class="action-btn-sm primary" @click.stop="applyImport" :disabled="extractedText === ''">
                  <el-icon :size="13"><Check /></el-icon> 导入内容
                </button>
                <button class="action-btn-sm" @click.stop="clearUpload">
                  <el-icon :size="13"><Close /></el-icon> 移除
                </button>
              </div>
            </div>
          </template>

          <template v-else>
            <div class="drop-placeholder">
              <el-icon :size="36" color="var(--text-muted)"><FolderAdd /></el-icon>
              <p>拖拽 .txt / .docx 文件到此处</p>
              <span class="drop-hint">或点击选择文件</span>
            </div>
          </template>
        </div>

        <!-- 提取内容预览 -->
        <div class="extract-preview" v-if="extractedText && !uploading">
          <div class="preview-head">
            <span class="preview-title">
              <el-icon :size="14"><View /></el-icon> 提取的文字预览（前500字）
            </span>
            <span class="preview-count">{{ extractedText.length }} 个字符</span>
          </div>
          <div class="preview-body">{{ extractedText.substring(0, 500) }}{{ extractedText.length > 500 ? '…' : '' }}</div>
        </div>
      </div>

      <template #footer>
        <button class="dialog-cancel" @click="dialogVisible = false">取消</button>
        <button class="dialog-ok" :disabled="saving" @click="handleSave">
          {{ saving ? '保存中…' : editing ? '更新章节' : '发布章节' }}
        </button>
      </template>
    </el-dialog>

    <!-- AI设置面板 -->
    <AISettingsPanel v-model="showAISettings" @saved="onAISaved" />
  </section>
</template>

<script setup>
import { ref, reactive, onMounted, watch, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import { getNovelDetail, getChapters, addChapter, updateChapter, deleteChapter, uploadChapterFile } from '../api/novel'
import { ElMessage, ElMessageBox } from 'element-plus'
import RichEditor from '../components/RichEditor.vue'
import AIContinuePanel from '../components/AIContinuePanel.vue'
import AISettingsPanel from '../components/AISettingsPanel.vue'

const route = useRoute()
const novelId = ref(Number(route.params.novelId))
const novel = ref(null)
const chapters = ref([])
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const editing = ref(false)
const editingId = ref(null)
const fileInputRef = ref(null)
const chapterForm = reactive({ title: '', content: '' })

// 富文本编辑器HTML内容（与chapterForm.content同步）
const editorHtml = ref('')
const showAISettings = ref(false)

// 富文本与纯文本互转
function plainTextToHtml(text) {
  if (!text) return ''
  return text
    .split('\n')
    .map(line => line.trim() ? `<p>${escapeHtml(line)}</p>` : '<p><br></p>')
    .join('')
}

function htmlToPlainText(html) {
  if (!html) return ''
  const div = document.createElement('div')
  div.innerHTML = html
  // 在块级元素后添加换行
  const blocks = div.querySelectorAll('p, div, h1, h2, h3, h4, h5, h6, li, blockquote, br')
  blocks.forEach(el => {
    el.insertAdjacentText('afterend', '\n')
  })
  return div.textContent
    .replace(/\n{3,}/g, '\n\n')
    .trim()
}

function escapeHtml(text) {
  const div = document.createElement('div')
  div.textContent = text
  return div.innerHTML
}

// 监听editorHtml变化，同步纯文本到chapterForm.content
watch(editorHtml, (html) => {
  const plain = htmlToPlainText(html)
  if (chapterForm.content !== plain) {
    chapterForm.content = plain
  }
})

// AI续写采纳
function onAIAdopt(text) {
  // 在当前编辑器内容末尾追加AI生成的内容
  const current = editorHtml.value || ''
  const plainText = text.trim()
  const htmlText = plainText.split('\n')
    .map(line => line.trim() ? `<p>${escapeHtml(line)}</p>` : '<p><br></p>')
    .join('')
  editorHtml.value = current + '\n' + htmlText
}

function onAISaved() {
  // AI配置已保存，可以提示
}

// 文件上传相关状态
const uploading = ref(false)
const uploadProgress = ref(0)
const uploadStatusText = ref('')
const isDragover = ref(false)
const importedFile = ref(null)
const uploadedFileName = ref('')
const uploadedFileSize = ref('')
const extractedText = ref('')
const importMode = ref('append') // 'append' | 'replace'

function formatFileSize(bytes) {
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
  return (bytes / (1024 * 1024)).toFixed(1) + ' MB'
}

function getTitleFromFilename(filename) {
  return filename.replace(/\.(txt|docx|doc)$/i, '').replace(/[_-]/g, ' ').trim()
}

onMounted(fetchAll)
async function fetchAll() {
  loading.value = true
  try {
    const [nr, cr] = await Promise.all([
      getNovelDetail(novelId.value), getChapters(novelId.value)
    ])
    novel.value = nr.data
    chapters.value = cr.data || []
  } finally { loading.value = false }
}

function openAdd() {
  editing.value = false; editingId.value = null
  chapterForm.title = ''; chapterForm.content = ''
  editorHtml.value = ''
  clearUpload()
  dialogVisible.value = true
}

function editChapter(ch) {
  editing.value = true; editingId.value = ch.id
  chapterForm.title = ch.title; chapterForm.content = ch.content
  editorHtml.value = plainTextToHtml(ch.content || '')
  clearUpload()
  dialogVisible.value = true
}

function handleDrop(e) {
  isDragover.value = false
  const files = e.dataTransfer.files
  if (files.length > 0) {
    processFile(files[0])
  }
}

function handleFileSelect(e) {
  const file = e.target.files[0]
  if (file) processFile(file)
}

async function processFile(file) {
  const lower = file.name.toLowerCase()
  if (!lower.endsWith('.txt') && !lower.endsWith('.docx')) {
    ElMessage.warning('仅支持 .txt 和 .docx 文件格式')
    return
  }
  // 限制文件大小 10MB
  if (file.size > 10 * 1024 * 1024) {
    ElMessage.warning('文件大小不能超过 10MB')
    return
  }

  importedFile.value = file
  uploadedFileName.value = file.name
  uploadedFileSize.value = formatFileSize(file.size)
  extractedText.value = ''
  importMode.value = 'append'

  // 如果章节标题为空，自动从文件名提取标题
  if (!chapterForm.title) {
    chapterForm.title = getTitleFromFilename(file.name)
  }

  uploading.value = true
  uploadProgress.value = 0
  uploadStatusText.value = '正在上传文件…'

  try {
    const res = await uploadChapterFile(file, (progressEvent) => {
      if (progressEvent.total) {
        uploadProgress.value = Math.round((progressEvent.loaded * 100) / progressEvent.total)
      }
      if (uploadProgress.value < 90) {
        uploadStatusText.value = `正在上传… ${uploadProgress.value}%`
      } else {
        uploadStatusText.value = '正在解析文件内容…'
      }
    })
    uploadProgress.value = 100
    uploadStatusText.value = '解析完成'

    if (res && res.data) {
      extractedText.value = res.data
      ElMessage.success(`成功提取 ${res.data.length} 个字符`)
    } else {
      extractedText.value = ''
      ElMessage.error('未提取到文字内容')
    }
  } catch (e) {
    uploadedFileName.value = ''
    uploadedFileSize.value = ''
    extractedText.value = ''
    const errMsg = e.response?.data?.message || e.message
    ElMessage.error('文件解析失败: ' + errMsg)
  } finally {
    uploading.value = false
    // 重置 file input 以便同一文件可重新选择
    if (fileInputRef.value) fileInputRef.value.value = ''
  }
}

function applyImport() {
  if (!extractedText.value) {
    ElMessage.warning('没有可导入的内容')
    return
  }
  if (importMode.value === 'replace') {
    chapterForm.content = extractedText.value
    editorHtml.value = plainTextToHtml(extractedText.value)
    ElMessage.success('已替换章节内容')
  } else {
    if (chapterForm.content) {
      chapterForm.content = chapterForm.content + '\n\n' + extractedText.value
    } else {
      chapterForm.content = extractedText.value
    }
    editorHtml.value = plainTextToHtml(chapterForm.content)
    ElMessage.success('已追加到章节内容末尾')
  }
  // 导入后不清除文件信息，允许再次导入
}

function clearUpload() {
  importedFile.value = null
  uploadedFileName.value = ''
  uploadedFileSize.value = ''
  extractedText.value = ''
  importMode.value = 'append'
  uploading.value = false
  uploadProgress.value = 0
  if (fileInputRef.value) fileInputRef.value.value = ''
}

async function handleSave() {
  if (!chapterForm.title || !chapterForm.content) { ElMessage.warning('请填写标题和内容'); return }
  saving.value = true
  try {
    const data = { novelId: novelId.value, title: chapterForm.title, content: chapterForm.content }
    if (editing.value) { await updateChapter(editingId.value, data); ElMessage.success('更新成功') }
    else { await addChapter(data); ElMessage.success('发布成功') }
    dialogVisible.value = false
    await fetchAll()
  } catch (e) { ElMessage.error(e.response?.data?.message || '操作失败') }
  finally { saving.value = false }
}

async function handleDelete(id) {
  try {
    await ElMessageBox.confirm('确认删除该章节？', '提示', { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' })
    await deleteChapter(id)
    ElMessage.success('已删除')
    await fetchAll()
  } catch (e) {}
}

function fmtWords(w) { return w > 10000 ? (w/10000).toFixed(1)+'万字' : (w||0)+'字' }
</script>

<style scoped>
.manage { padding: 8px 0; }

.manage-head {
  display: flex; justify-content: space-between; align-items: flex-start;
  margin-bottom: 24px;
}
.manage-head h2 { font-size: 24px; font-weight: 700; color: var(--text-primary); margin-bottom: 6px; }
.novel-meta { font-size: 13px; color: var(--text-secondary); display: flex; align-items: center; gap: 8px; }
.status-tag {
  padding: 2px 8px; border-radius: 999px;
  font-size: 10px; font-weight: 700; text-transform: uppercase; letter-spacing: 0.5px;
}
.status-tag.live { background: rgba(30,215,96,.12); color: var(--spotify-green); }
.status-tag.done { background: rgba(255,164,43,.12); color: var(--text-warning); }

.add-btn {
  display: inline-flex; align-items: center; gap: 6px;
  background: var(--spotify-green); border: none;
  border-radius: 999px; color: #000;
  font-size: 13px; font-weight: 700; font-family: var(--font-family);
  text-transform: uppercase; letter-spacing: 1.2px;
  padding: 10px 22px; cursor: pointer;
  transition: transform .2s;
}
.add-btn:hover { transform: scale(1.04); }

.chapter-list { display: flex; flex-direction: column; gap: 4px; }
.chapter-row {
  display: flex; align-items: center; gap: 14px;
  background: var(--bg-surface); border-radius: 8px;
  padding: 12px 18px; border: 1px solid var(--border-subtle);
  transition: background .15s;
}
.chapter-row:hover { background: var(--bg-hover); }
.ch-no { color: var(--spotify-green); font-size: 13px; font-weight: 700; white-space: nowrap; }
.ch-title { flex: 1; font-size: 14px; color: var(--text-primary); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.ch-meta { font-size: 12px; color: var(--text-muted); white-space: nowrap; }
.ch-actions { display: flex; gap: 6px; }
.action-btn {
  background: transparent; border: 1px solid var(--border-strong);
  border-radius: 999px; color: var(--text-secondary);
  font-size: 11px; font-weight: 700; font-family: var(--font-family);
  text-transform: uppercase; letter-spacing: 0.8px;
  padding: 4px 14px; cursor: pointer; transition: all .15s;
}
.action-btn:hover { border-color: var(--text-primary); color: var(--text-primary); }
.action-btn.danger { color: var(--text-negative); border-color: rgba(243,114,127,.3); }
.action-btn.danger:hover { border-color: var(--text-negative); background: rgba(243,114,127,.08); }

/* ====== Dialog Form ====== */
.field-label {
  display: block; margin-bottom: 6px;
  font-size: 12px; font-weight: 700; color: var(--text-secondary);
  text-transform: uppercase; letter-spacing: 1px;
}
.upload-hint {
  font-weight: 400; text-transform: none;
  color: var(--text-muted); font-size: 11px;
}

.ai-settings-trigger {
  display: inline-flex; align-items: center; gap: 4px;
  margin-left: auto;
  background: transparent; border: 1px solid var(--border-strong);
  border-radius: 999px; color: var(--text-muted);
  font-size: 10px; font-weight: 700; font-family: var(--font-family);
  text-transform: uppercase; letter-spacing: 0.6px;
  padding: 3px 12px; cursor: pointer;
  transition: all .15s;
}
.ai-settings-trigger:hover {
  border-color: var(--spotify-green);
  color: var(--spotify-green);
}

/* ====== 文件导入区域 ====== */
.import-section {
  background: var(--bg-surface);
  border: 1px solid var(--border-subtle);
  border-radius: 10px;
  padding: 20px;
  margin-top: 8px;
}
.import-header {
  display: flex; flex-direction: column; gap: 4px;
  margin-bottom: 14px;
}
.import-label {
  display: inline-flex; align-items: center; gap: 6px;
  font-size: 13px; font-weight: 700; color: var(--text-primary);
  text-transform: uppercase; letter-spacing: 0.8px;
}
.import-desc {
  font-size: 11px; color: var(--text-muted);
}

/* 拖拽上传区 */
.drop-zone {
  border: 2px dashed var(--border-strong);
  border-radius: 10px;
  padding: 28px 20px;
  text-align: center;
  cursor: pointer;
  transition: all .25s;
  background: transparent;
}
.drop-zone:hover {
  border-color: var(--spotify-green);
  background: rgba(30,215,96,.03);
}
.drop-zone.dragover {
  border-color: var(--spotify-green);
  background: rgba(30,215,96,.06);
  border-style: solid;
}
.drop-zone.has-file {
  border-color: var(--spotify-green);
  border-style: solid;
  background: rgba(30,215,96,.03);
}

.drop-placeholder p {
  font-size: 14px; color: var(--text-secondary);
  margin: 10px 0 4px;
}
.drop-hint {
  font-size: 11px; color: var(--text-muted);
}

/* 上传进度 */
.spin-icon { animation: spin 1s linear infinite; }
@keyframes spin { to { transform: rotate(360deg); } }

.upload-progress {
  display: flex; flex-direction: column; align-items: center; gap: 10px;
}
.progress-text {
  font-size: 13px; color: var(--text-secondary);
}
.progress-bar-track {
  width: 240px; height: 4px;
  background: var(--border-subtle); border-radius: 2px;
  overflow: hidden;
}
.progress-bar-fill {
  height: 100%; border-radius: 2px;
  background: var(--spotify-green);
  transition: width .3s ease;
  min-width: 0;
}

/* 文件信息 */
.file-info {
  display: flex; flex-direction: column; align-items: center; gap: 4px;
}
.file-icon-row { margin-bottom: 2px; }
.file-name {
  font-size: 14px; font-weight: 600; color: var(--text-primary);
  max-width: 320px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
}
.file-size {
  font-size: 12px; color: var(--text-muted); margin-bottom: 10px;
}

/* 导入模式选择 */
.import-actions {
  display: flex; gap: 20px; margin-bottom: 14px;
}
.import-mode-label {
  display: inline-flex; align-items: center; gap: 6px;
  font-size: 13px; color: var(--text-secondary);
  cursor: pointer;
}
.import-mode-label input[type="radio"] {
  accent-color: var(--spotify-green);
  width: 15px; height: 15px;
  cursor: pointer;
}

/* 文件操作按钮 */
.file-actions {
  display: flex; gap: 10px;
}
.action-btn-sm {
  display: inline-flex; align-items: center; gap: 5px;
  background: transparent; border: 1px solid var(--border-strong);
  border-radius: 999px; color: var(--text-secondary);
  font-size: 11px; font-weight: 700; font-family: var(--font-family);
  text-transform: uppercase; letter-spacing: 0.8px;
  padding: 6px 16px; cursor: pointer;
  transition: all .15s;
}
.action-btn-sm:hover { border-color: var(--text-primary); color: var(--text-primary); }
.action-btn-sm.primary {
  border-color: var(--spotify-green); color: var(--spotify-green);
}
.action-btn-sm.primary:hover { background: rgba(30,215,96,.1); }
.action-btn-sm:disabled { opacity: .5; cursor: default; }

/* 提取内容预览 */
.extract-preview {
  margin-top: 14px;
  background: rgba(0,0,0,.15);
  border: 1px solid var(--border-subtle);
  border-radius: 8px;
  overflow: hidden;
}
.preview-head {
  display: flex; justify-content: space-between; align-items: center;
  padding: 8px 14px;
  background: rgba(255,255,255,.03);
  border-bottom: 1px solid var(--border-subtle);
}
.preview-title {
  display: inline-flex; align-items: center; gap: 5px;
  font-size: 11px; font-weight: 700; color: var(--text-secondary);
  text-transform: uppercase; letter-spacing: 0.5px;
}
.preview-count {
  font-size: 11px; color: var(--spotify-green);
}
.preview-body {
  padding: 12px 14px;
  font-size: 13px; color: var(--text-secondary);
  line-height: 1.8;
  max-height: 160px; overflow-y: auto;
  white-space: pre-wrap; word-break: break-word;
}

/* ====== Dialog 按钮 ====== */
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

/* ====== Empty ====== */
.empty-block {
  display: flex; flex-direction: column; align-items: center;
  padding: 60px 0; color: var(--text-muted);
}
.empty-block p { margin-top: 12px; font-size: 14px; }
</style>
