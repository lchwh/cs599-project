<template>
  <div v-if="visible" class="modal-overlay" @click.self="close">
    <div class="modal">
      <div class="modal-header">
        <h3>⚙ 设置</h3>
        <button class="modal-close" @click="close">×</button>
      </div>
      <div class="modal-body">
        <label class="field">
          <span>System Prompt</span>
          <textarea v-model="localPrompt" rows="4" placeholder="自定义系统提示词..." />
        </label>
        <label class="field">
          <span>Temperature: {{ localTemp }}</span>
          <input type="range" v-model.number="localTemp" min="0" max="2" step="0.1" />
        </label>
        <div class="actions">
          <button class="btn-save" @click="save">保存</button>
          <button class="btn-reset" @click="reset">重置默认</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({ visible: Boolean })
const emit = defineEmits(['close'])

const localPrompt = ref(localStorage.getItem('systemPrompt') || '你是一个智能学习助手，请根据文档内容回答问题。')
const localTemp = ref(parseFloat(localStorage.getItem('temperature')) || 0.3)

watch(() => props.visible, (v) => {
  if (v) {
    localPrompt.value = localStorage.getItem('systemPrompt') || localPrompt.value
    localTemp.value = parseFloat(localStorage.getItem('temperature')) || 0.3
  }
})

function save() {
  localStorage.setItem('systemPrompt', localPrompt.value)
  localStorage.setItem('temperature', String(localTemp.value))
  emit('close')
}

function reset() {
  localPrompt.value = '你是一个智能学习助手，请根据文档内容回答问题。'
  localTemp.value = 0.3
  save()
}

function close() { emit('close') }
</script>

<style scoped>
.modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.5); display: flex; align-items: center; justify-content: center; z-index: 100; }
.modal { background: var(--bg-white); border-radius: var(--radius-lg); max-width: 480px; width: 90%; }
.modal-header { display: flex; justify-content: space-between; align-items: center; padding: var(--space-lg); border-bottom: 1px solid var(--border-color); }
.modal-header h3 { font-size: var(--font-size-lg); }
.modal-close { background: none; border: none; font-size: 20px; cursor: pointer; color: var(--text-muted); }
.modal-body { padding: var(--space-lg); }
.field { display: flex; flex-direction: column; gap: var(--space-xs); margin-bottom: var(--space-lg); font-size: var(--font-size-sm); }
.field textarea, .field input { padding: 8px 12px; border: 1px solid var(--border-input); border-radius: var(--radius-sm); font-size: var(--font-size-sm); background: var(--bg-white); color: var(--text-primary); outline: none; resize: vertical; }
.actions { display: flex; gap: var(--space-sm); }
.btn-save { padding: 8px 20px; background: var(--primary); color: white; border: none; border-radius: var(--radius-sm); cursor: pointer; }
.btn-reset { padding: 8px 16px; background: none; border: 1px solid var(--border-color); border-radius: var(--radius-sm); cursor: pointer; color: var(--text-secondary); }
</style>
