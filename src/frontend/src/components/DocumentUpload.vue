<template>
  <div class="upload">
    <h3>上传文档</h3>
    <div
      class="drop-zone"
      :class="{ 'drag-over': dragOver, disabled: docStore.uploading }"
      @dragover.prevent="onDragOver"
      @dragleave="onDragLeave"
      @drop.prevent="onDrop"
      @click="$refs.input.click()"
    >
      <template v-if="!docStore.uploading">
        <p v-if="!dragOver">📁 拖拽文件到此处，或点击选择</p>
        <p v-else>📥 释放以上传</p>
      </template>
      <template v-else>
        <p>处理中... {{ docStore.uploadProgress }}%</p>
        <div class="progress-bar"><div class="progress-fill" :style="{ width: docStore.uploadProgress + '%' }"></div></div>
      </template>
      <input ref="input" type="file" accept=".txt,.pdf,.doc,.docx,.md" hidden @change="onFileChange" />
    </div>
    <div v-if="docStore.error" class="error">{{ docStore.error }}</div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useDocumentStore } from '../stores/documents.js'
import { useToast } from '../composables/useToast.js'

const ALLOWED_EXTENSIONS = ['.txt', '.pdf', '.doc', '.docx', '.md']
const docStore = useDocumentStore()
const { success } = useToast()
const dragOver = ref(false)

function isValidFile(file) {
  const name = file.name.toLowerCase()
  return ALLOWED_EXTENSIONS.some(ext => name.endsWith(ext))
}

function onDragOver(e) { dragOver.value = true }
function onDragLeave() { dragOver.value = false }

async function processFile(file) {
  dragOver.value = false
  if (docStore.uploading) return

  if (!isValidFile(file)) {
    docStore.error = `不支持的文件类型。仅支持: ${ALLOWED_EXTENSIONS.join(', ')}`
    return
  }
  try {
    const result = await docStore.upload(file)
    success(`文档 "${result.fileName}" 上传成功 (${result.segmentCount} 片段)`)
  } catch (_) {}
}

function onDrop(e) {
  const file = e.dataTransfer.files[0]
  if (file) processFile(file)
}

function onFileChange(e) {
  const file = e.target.files[0]
  if (file) processFile(file)
}
</script>

<style scoped>
.upload h3 { font-size: var(--font-size); margin-bottom: 10px; }
.drop-zone {
  border: 2px dashed var(--border-dashed); border-radius: var(--radius-md);
  padding: var(--space-xl); text-align: center; cursor: pointer;
  color: var(--text-muted); font-size: var(--font-size-sm);
  transition: all 0.2s;
}
.drop-zone:hover { border-color: var(--border-dashed-hover); color: var(--primary); }
.drop-zone.drag-over { border-color: var(--primary); background: var(--primary-light); color: var(--primary); }
.drop-zone.disabled { opacity: 0.7; cursor: default; }
.progress-bar { width: 100%; height: 6px; background: var(--border-color); border-radius: 3px; margin-top: var(--space-sm); overflow: hidden; }
.progress-fill { height: 100%; background: var(--primary); border-radius: 3px; transition: width 0.2s; }
.error { color: var(--text-error); font-size: var(--font-size-sm); margin-top: var(--space-sm); }
</style>
