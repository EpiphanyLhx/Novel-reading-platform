<template>
  <div class="rich-editor">
    <!-- Toolbar -->
    <div class="editor-toolbar">
      <div class="tb-group">
        <button class="tb-btn" @mousedown.prevent="exec('undo')" title="撤销 (Ctrl+Z)">
          <el-icon :size="16"><RefreshLeft /></el-icon>
        </button>
        <button class="tb-btn" @mousedown.prevent="exec('redo')" title="重做 (Ctrl+Y)">
          <el-icon :size="16"><RefreshRight /></el-icon>
        </button>
      </div>

      <span class="tb-divider" />

      <select class="tb-select" v-model="headingSize" @mousedown.stop @change="setHeading">
        <option value="">正文</option>
        <option value="h1">标题 1</option>
        <option value="h2">标题 2</option>
        <option value="h3">标题 3</option>
      </select>

      <select class="tb-select font-size" v-model="fontSize" @mousedown.stop @change="setFontSize">
        <option value="1">10px</option>
        <option value="2">13px</option>
        <option value="3">16px</option>
        <option value="4">20px</option>
        <option value="5">24px</option>
        <option value="6">30px</option>
        <option value="7">36px</option>
      </select>

      <span class="tb-divider" />

      <div class="tb-group">
        <button class="tb-btn" @mousedown.prevent="exec('bold')" title="加粗 (Ctrl+B)"><b>B</b></button>
        <button class="tb-btn" @mousedown.prevent="exec('italic')" title="斜体 (Ctrl+I)"><i>I</i></button>
        <button class="tb-btn" @mousedown.prevent="exec('underline')" title="下划线 (Ctrl+U)"><u>U</u></button>
        <button class="tb-btn" @mousedown.prevent="exec('strikeThrough')" title="删除线"><s>S</s></button>
      </div>

      <span class="tb-divider" />

      <div class="tb-group">
        <button class="tb-btn" @mousedown.prevent="exec('justifyLeft')" title="左对齐">
          <svg width="14" height="14" viewBox="0 0 24 24" fill="currentColor"><path d="M3 3h18v2H3V3zm0 8h12v2H3v-2zm0 8h18v2H3v-2zm0-4h16v2H3v-2z"/></svg>
        </button>
        <button class="tb-btn" @mousedown.prevent="exec('justifyCenter')" title="居中">
          <svg width="14" height="14" viewBox="0 0 24 24" fill="currentColor"><path d="M3 3h18v2H3V3zm2 8h14v2H5v-2zm-2 8h18v2H3v-2zm2-4h14v2H5v-2z"/></svg>
        </button>
        <button class="tb-btn" @mousedown.prevent="exec('justifyRight')" title="右对齐">
          <svg width="14" height="14" viewBox="0 0 24 24" fill="currentColor"><path d="M3 3h18v2H3V3zm6 8h12v2H9v-2zm-6 8h18v2H3v-2zm6-4h12v2H9v-2z"/></svg>
        </button>
      </div>

      <span class="tb-divider" />

      <div class="tb-group">
        <button class="tb-btn" @mousedown.prevent="exec('insertOrderedList')" title="有序列表">
          <svg width="14" height="14" viewBox="0 0 24 24" fill="currentColor"><path d="M8 4h13v2H8V4zM5 3v3h1v1H3V6h1V4H3V3h2zM3 14v-2.5h2V11H3v-1h3v2.5H4v.5h2v1H3zm2 5.5H3v-1h2V18H3v-1h3v4H3v-1h2v-.5zM8 11h13v2H8v-2zm0 8h13v2H8v-2z"/></svg>
        </button>
        <button class="tb-btn" @mousedown.prevent="exec('insertUnorderedList')" title="无序列表">
          <svg width="14" height="14" viewBox="0 0 24 24" fill="currentColor"><path d="M4 10.5c-.83 0-1.5.67-1.5 1.5s.67 1.5 1.5 1.5 1.5-.67 1.5-1.5-.67-1.5-1.5-1.5zm0-6c-.83 0-1.5.67-1.5 1.5S3.17 7.5 4 7.5 5.5 6.83 5.5 6 4.83 4.5 4 4.5zm0 12c-.83 0-1.5.68-1.5 1.5s.68 1.5 1.5 1.5 1.5-.68 1.5-1.5-.67-1.5-1.5-1.5zM7 19h14v-2H7v2zm0-6h14v-2H7v2zm0-8v2h14V5H7z"/></svg>
        </button>
        <button class="tb-btn" @mousedown.prevent="exec('formatBlock', '<blockquote>')" title="引用">
          <svg width="14" height="14" viewBox="0 0 24 24" fill="currentColor"><path d="M6 17h3l2-4V7H5v6h3l-2 4zm8 0h3l2-4V7h-6v6h3l-2 4z"/></svg>
        </button>
      </div>

      <span class="tb-divider" />

      <label class="tb-color-label" title="字体颜色">
        <input type="color" class="tb-color-input" v-model="textColor" @change="setColor('foreColor')" />
        <span class="color-swatch" :style="{ color: textColor }">A</span>
      </label>
      <label class="tb-color-label" title="背景色">
        <input type="color" class="tb-color-input" v-model="bgColor" @change="setColor('hiliteColor')" />
        <span class="color-swatch bg" :style="{ color: bgColor === '#000000' ? '#888' : bgColor }">█</span>
      </label>

      <span class="tb-divider" />

      <button class="tb-btn" @mousedown.prevent="insertLink" title="插入链接">
        <svg width="14" height="14" viewBox="0 0 24 24" fill="currentColor"><path d="M3.9 12c0-1.71 1.39-3.1 3.1-3.1h4V7H7c-2.76 0-5 2.24-5 5s2.24 5 5 5h4v-1.9H7c-1.71 0-3.1-1.39-3.1-3.1zM8 13h8v-2H8v2zm9-6h-4v1.9h4c1.71 0 3.1 1.39 3.1 3.1s-1.39 3.1-3.1 3.1h-4V17h4c2.76 0 5-2.24 5-5s-2.24-5-5-5z"/></svg>
      </button>
      <button class="tb-btn" @mousedown.prevent="exec('removeFormat')" title="清除格式">
        <svg width="14" height="14" viewBox="0 0 24 24" fill="currentColor"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm5 11H7v-2h10v2z"/></svg>
      </button>
    </div>

    <!-- Editor Area -->
    <div
      ref="editorEl"
      class="editor-body"
      contenteditable="true"
      @input="onInput"
      @paste="onPaste"
      @keydown="onKeydown"
    />
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { ElMessageBox } from 'element-plus'

const props = defineProps({
  modelValue: { type: String, default: '' }
})
const emit = defineEmits(['update:modelValue'])

const editorEl = ref(null)
const fontSize = ref('3')
const headingSize = ref('')
const textColor = ref('#e0e0e0')
const bgColor = ref('#000000')
let syncing = false
let lastEmitted = ''

function focusEditor() {
  editorEl.value?.focus()
}

function exec(cmd, val) {
  focusEditor()
  const sel = window.getSelection()
  if (!sel || !sel.rangeCount || !editorEl.value?.contains(sel.anchorNode)) {
    const range = document.createRange()
    range.selectNodeContents(editorEl.value)
    range.collapse(false)
    sel?.removeAllRanges()
    sel?.addRange(range)
  }
  document.execCommand(cmd, false, val || null)
  emitUpdate()
}

function emitUpdate() {
  if (!editorEl.value || syncing) return
  const html = editorEl.value.innerHTML
  if (html === lastEmitted) return
  lastEmitted = html
  emit('update:modelValue', html)
}

function onInput() { emitUpdate() }

function onPaste(e) {
  e.preventDefault()
  const text = e.clipboardData.getData('text/plain')
  document.execCommand('insertText', false, text)
  emitUpdate()
}

function onKeydown(e) {
  if (e.key === 'Tab') {
    e.preventDefault()
    document.execCommand('insertHTML', false, '&emsp;&emsp;')
    emitUpdate()
  }
}

function setFontSize() { exec('fontSize', fontSize.value) }
function setHeading() {
  if (headingSize.value) exec('formatBlock', `<${headingSize.value}>`)
  else exec('formatBlock', '<p>')
}
function setColor(type) {
  focusEditor()
  document.execCommand(type, false, type === 'foreColor' ? textColor.value : bgColor.value)
  emitUpdate()
}
async function insertLink() {
  focusEditor()
  try {
    const { value } = await ElMessageBox.prompt('请输入链接地址', '插入链接', {
      confirmButtonText: '确定', cancelButtonText: '取消', inputValue: 'https://'
    })
    if (value) exec('createLink', value)
  } catch (_) {}
}

// One-way sync: parent → editor, only when content truly differs
watch(() => props.modelValue, (val) => {
  if (!editorEl.value) return
  const cur = editorEl.value.innerHTML
  if (cur !== val) {
    syncing = true
    editorEl.value.innerHTML = val || ''
    lastEmitted = val || ''
    setTimeout(() => { syncing = false }, 0)
  }
})

onMounted(() => {
  if (props.modelValue) {
    editorEl.value.innerHTML = props.modelValue
    lastEmitted = props.modelValue
  }
})
</script>

<style scoped>
.rich-editor {
  border: 1px solid var(--border-strong);
  border-radius: 8px;
  overflow: hidden;
  background: var(--bg-surface);
}
.editor-toolbar {
  display: flex; align-items: center; gap: 2px;
  padding: 6px 8px;
  border-bottom: 1px solid var(--border-subtle);
  flex-wrap: wrap;
  background: var(--bg-elevated);
  user-select: none;
}
.tb-group { display: flex; align-items: center; }
.tb-btn {
  display: inline-flex; align-items: center; justify-content: center;
  width: 28px; height: 28px;
  background: transparent; border: none; border-radius: 4px;
  color: var(--text-secondary);
  font-size: 12px; font-family: var(--font-family);
  cursor: pointer; transition: all .12s;
}
.tb-btn:hover { background: var(--bg-hover); color: var(--text-primary); }
.tb-btn:active { background: rgba(255,255,255,.1); }
.tb-divider {
  width: 1px; height: 18px;
  background: var(--border-subtle);
  margin: 0 4px; flex-shrink: 0;
}
.tb-select {
  height: 28px;
  background: var(--bg-elevated);
  border: 1px solid var(--border-strong);
  border-radius: 4px;
  color: var(--text-primary);
  font-size: 12px; font-family: var(--font-family);
  padding: 0 4px; cursor: pointer; outline: none;
}
.tb-select:focus { border-color: var(--spotify-green); }
.font-size { width: 60px; }

.tb-color-label {
  position: relative;
  display: inline-flex; align-items: center; justify-content: center;
  width: 28px; height: 28px;
  cursor: pointer; border-radius: 4px; transition: all .12s;
}
.tb-color-label:hover { background: var(--bg-hover); }
.tb-color-input {
  position: absolute; width: 0; height: 0;
  opacity: 0; pointer-events: none;
}
.color-swatch { font-weight: 900; font-size: 14px; }
.color-swatch.bg { font-size: 12px; }

.editor-body {
  min-height: 360px; padding: 16px 18px;
  outline: none;
  color: var(--text-primary);
  font-size: 15px; line-height: 2;
  font-family: var(--font-family);
  word-break: break-word;
}
.editor-body:empty::before {
  content: '开始创作…';
  color: var(--text-muted); pointer-events: none;
}
.editor-body :deep(h1) { font-size: 28px; font-weight: 800; margin: 16px 0 8px; line-height: 1.3; }
.editor-body :deep(h2) { font-size: 22px; font-weight: 700; margin: 14px 0 6px; line-height: 1.4; }
.editor-body :deep(h3) { font-size: 18px; font-weight: 600; margin: 12px 0 4px; line-height: 1.5; }
.editor-body :deep(p) { margin: 8px 0; }
.editor-body :deep(blockquote) {
  border-left: 3px solid var(--spotify-green);
  padding: 8px 16px; margin: 12px 0;
  color: var(--text-secondary);
  background: rgba(30,215,96,.04);
  border-radius: 0 6px 6px 0;
}
.editor-body :deep(ul), .editor-body :deep(ol) { padding-left: 24px; margin: 8px 0; }
.editor-body :deep(li) { margin: 4px 0; }
.editor-body :deep(a) { color: var(--spotify-green); text-decoration: underline; }
.editor-body :deep(img) { max-width: 100%; }
</style>
