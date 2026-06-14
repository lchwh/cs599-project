<template>
  <div class="upload">
    <h3>上传文档</h3>
    <div
      class="drop-zone"
      @dragover.prevent
      @drop.prevent="onDrop"
      @click="$refs.input.click()"
    >
      <p v-if="!uploading">拖拽文件到此处，或点击选择</p>
      <p v-else>处理中...</p>
      <input ref="input" type="file" accept=".txt,.pdf,.doc,.docx,.md" hidden @change="onFileChange" />
    </div>
    <div v-if="error" class="error">{{ error }}</div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { uploadDocument } from '../api/index.js'

const emit = defineEmits(['uploaded'])
const uploading = ref(false)
const error = ref('')

async function processFile(file) {
  uploading.value = true
  error.value = ''
  try {
    const result = await uploadDocument(file)
    emit('uploaded', result)
  } catch (e) {
    error.value = '上传失败: ' + e.message
  } finally {
    uploading.value = false
  }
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
.upload h3 { font-size: 14px; margin-bottom: 10px; }
.drop-zone { border: 2px dashed #ccc; border-radius: 8px; padding: 20px; text-align: center; cursor: pointer; color: #888; font-size: 13px; transition: border-color 0.2s; }
.drop-zone:hover { border-color: #7c5cfc; color: #7c5cfc; }
.error { color: #e74c3c; font-size: 12px; margin-top: 8px; }
</style>
