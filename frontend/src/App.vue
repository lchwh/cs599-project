<template>
  <div class="app">
    <header class="header">
      <h1>📚 Enterprise Agentic RAG</h1>
      <span class="subtitle">智能学习助手</span>
    </header>
    <main class="main">
      <aside class="sidebar">
        <DocumentUpload @uploaded="onUploaded" />
        <div v-if="documents.length" class="doc-list">
          <h3>已上传文档</h3>
          <div v-for="doc in documents" :key="doc.id" class="doc-item">
            <span>📄 {{ doc.fileName }}</span>
            <span class="doc-meta">{{ doc.segmentCount }} 片段</span>
          </div>
        </div>
      </aside>
      <section class="chat-area">
        <ChatPanel />
      </section>
    </main>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import DocumentUpload from './components/DocumentUpload.vue'
import ChatPanel from './components/ChatPanel.vue'

const documents = ref([])

function onUploaded(doc) {
  documents.value.push(doc)
}
</script>

<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif; background: #f5f5f5; }
.app { height: 100vh; display: flex; flex-direction: column; }
.header { background: #1a1a2e; color: white; padding: 14px 24px; display: flex; align-items: baseline; gap: 12px; }
.header h1 { font-size: 20px; }
.subtitle { color: #a0a0c0; font-size: 13px; }
.main { flex: 1; display: flex; overflow: hidden; }
.sidebar { width: 300px; background: white; border-right: 1px solid #e0e0e0; padding: 16px; overflow-y: auto; }
.chat-area { flex: 1; display: flex; flex-direction: column; }
.doc-list { margin-top: 16px; }
.doc-list h3 { font-size: 13px; color: #666; margin-bottom: 8px; }
.doc-item { padding: 8px; margin-bottom: 4px; background: #f8f8fa; border-radius: 6px; font-size: 13px; display: flex; justify-content: space-between; }
.doc-meta { color: #999; font-size: 11px; }
</style>
