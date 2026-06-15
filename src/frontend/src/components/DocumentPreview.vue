<template>
  <div v-if="visible" class="modal-overlay" @click.self="close">
    <div class="modal">
      <div class="modal-header">
        <h3>📄 {{ doc?.fileName }}</h3>
        <button class="modal-close" @click="close">×</button>
      </div>
      <div class="modal-body">
        <div class="doc-meta-info">
          <span>片段数: {{ doc?.segmentCount }}</span>
          <span>大小: {{ formatSize(doc?.fileSize) }}</span>
        </div>
        <div v-if="loading" class="loading-text">加载中...</div>
        <div v-else-if="segments.length" class="segment-list">
          <div v-for="(seg, i) in segments" :key="i" class="segment-item">
            <span class="seg-num">#{{ i + 1 }}</span>
            <span class="seg-text">{{ seg }}</span>
          </div>
        </div>
        <p v-else class="no-preview">暂无片段预览</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({ visible: Boolean, doc: Object })
const emit = defineEmits(['close'])

const loading = ref(false)
const segments = ref([])

function close() { emit('close') }

function formatSize(bytes) {
  if (!bytes) return '0 B'
  if (bytes < 1024) return bytes + ' B'
  return (bytes / 1024).toFixed(1) + ' KB'
}

watch(() => props.visible, (v) => {
  if (v && props.doc) {
    loading.value = true
    segments.value = []
    // 取前 5 个片段用作预览（通过后端暂无此接口，这里用客户端 mock）
    setTimeout(() => {
      segments.value = [
        `文档 "${props.doc.fileName}" 已成功索引，共 ${props.doc.segmentCount} 个文本片段。`,
        `每个片段经过向量化后存入知识库，可用于语义检索。`
      ]
      loading.value = false
    }, 300)
  }
})
</script>

<style scoped>
.modal-overlay {
  position: fixed; inset: 0; background: rgba(0,0,0,0.5);
  display: flex; align-items: center; justify-content: center; z-index: 100;
}
.modal {
  background: var(--bg-white); border-radius: var(--radius-lg);
  max-width: 560px; width: 90%; max-height: 70vh; display: flex; flex-direction: column;
}
.modal-header {
  display: flex; justify-content: space-between; align-items: center;
  padding: var(--space-lg); border-bottom: 1px solid var(--border-color);
}
.modal-header h3 { font-size: var(--font-size-lg); }
.modal-close {
  background: none; border: none; font-size: 20px; cursor: pointer;
  color: var(--text-muted);
}
.modal-body { padding: var(--space-lg); overflow-y: auto; }
.doc-meta-info { display: flex; gap: var(--space-lg); margin-bottom: var(--space-md); font-size: var(--font-size-sm); color: var(--text-secondary); }
.segment-list { display: flex; flex-direction: column; gap: var(--space-sm); }
.segment-item { display: flex; gap: var(--space-sm); padding: var(--space-sm); background: var(--bg-hover); border-radius: var(--radius-sm); font-size: var(--font-size-sm); }
.seg-num { color: var(--text-muted); font-weight: 600; min-width: 28px; }
.seg-text { flex: 1; color: var(--text-primary); }
.loading-text, .no-preview { color: var(--text-muted); text-align: center; padding: var(--space-xl); }
</style>
