<template>
  <div class="app">
    <header class="header">
      <button class="btn-hamburger" @click="sidebarOpen = !sidebarOpen" title="侧边栏">☰</button>
      <h1>📚 Enterprise Agentic RAG</h1>
      <span class="subtitle">智能学习助手</span>
      <button class="btn-new-chat" @click="chatStore.newSession()" title="新对话">+</button>
      <button class="btn-theme" @click="toggleTheme" title="切换主题">{{ isDark ? '☀' : '🌙' }}</button>
      <button class="btn-theme" @click="showSettings = true" title="设置">⚙</button>
    </header>
    <main class="main">
      <aside :class="['sidebar', { open: sidebarOpen }]">
        <DocumentUpload />
        <!-- 文档列表 -->
        <div v-if="docStore.documents.length" class="doc-list">
          <h3>已上传文档</h3>
          <div v-for="doc in docStore.documents" :key="doc.id" class="doc-item" @click="previewDoc = doc">
            <span>📄 {{ doc.fileName }}</span>
            <span class="doc-meta">{{ doc.segmentCount }} 片段</span>
            <button class="btn-del-doc" @click.stop="docStore.remove(doc.id)" title="删除">×</button>
          </div>
        </div>
        <!-- 会话列表 -->
        <div v-if="chatStore.sessions.length" class="session-list">
          <h3>对话历史</h3>
          <input v-model="sessionSearch" class="session-search" placeholder="搜索会话..." />
          <div v-for="s in filteredSessions" :key="s.id"
               :class="['session-item', { active: s.id === chatStore.activeId }]"
               @click="chatStore.activeId = s.id">
            <span class="session-title">{{ s.title }}</span>
            <button class="btn-export" @click.stop="exportSession(s)" title="导出">⬇</button>
            <button class="btn-del" @click.stop="chatStore.deleteSession(s.id)">×</button>
          </div>
        </div>
      </aside>
      <section class="chat-area">
        <ChatPanel />
      </section>
    </main>
    <ToastContainer />
    <DocumentPreview :visible="!!previewDoc" :doc="previewDoc" @close="previewDoc = null" />
    <SettingsModal :visible="showSettings" @close="showSettings = false" />
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import DocumentUpload from './components/DocumentUpload.vue'
import ChatPanel from './components/ChatPanel.vue'
import ToastContainer from './components/ToastContainer.vue'
import DocumentPreview from './components/DocumentPreview.vue'
import SettingsModal from './components/SettingsModal.vue'
import { useChatStore } from './stores/chat.js'
import { useDocumentStore } from './stores/documents.js'

const chatStore = useChatStore()
const docStore = useDocumentStore()
const sidebarOpen = ref(window.innerWidth > 768)
const isDark = ref(document.documentElement.getAttribute('data-theme') === 'dark')
const sessionSearch = ref('')
const previewDoc = ref(null)
const showSettings = ref(false)

const filteredSessions = computed(() => {
  if (!sessionSearch.value) return chatStore.sessions
  const q = sessionSearch.value.toLowerCase()
  return chatStore.sessions.filter(s => s.title.toLowerCase().includes(q))
})

function exportSession(s) {
  let md = `# ${s.title}\n\n`
  for (const m of s.messages) {
    const role = m.role === 'user' ? '你' : m.role === 'assistant' ? '助手' : '错误'
    md += `**${role}** (${m.timestamp || ''})\n\n${m.content}\n\n---\n\n`
  }
  const blob = new Blob([md], { type: 'text/markdown' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url; a.download = `${s.title}.md`; a.click()
  URL.revokeObjectURL(url)
}

function toggleTheme() {
  isDark.value = !isDark.value
  const theme = isDark.value ? 'dark' : 'light'
  document.documentElement.setAttribute('data-theme', theme)
  localStorage.setItem('theme', theme)
}
</script>

<style>
.app { height: 100vh; display: flex; flex-direction: column; }
.header {
  background: var(--bg-header); color: var(--text-header);
  padding: var(--space-md) var(--space-2xl);
  display: flex; align-items: baseline; gap: var(--space-md);
}
.header h1 { font-size: var(--font-size-xl); }
.subtitle { color: var(--text-header-sub); font-size: var(--font-size-sm); }
.main { flex: 1; display: flex; overflow: hidden; }
.sidebar {
  width: var(--sidebar-width);
  background: var(--bg-sidebar);
  border-right: 1px solid var(--border-color);
  padding: var(--space-lg);
  overflow-y: auto;
  transition: width 0.3s;
}
.chat-area { flex: 1; display: flex; flex-direction: column; }
.doc-list { margin-top: var(--space-lg); }
.doc-list h3 { font-size: var(--font-size-sm); color: var(--text-secondary); margin-bottom: var(--space-sm); }
.doc-item {
  padding: var(--space-sm); margin-bottom: var(--space-xs);
  background: var(--bg-hover); border-radius: var(--radius-sm);
  font-size: var(--font-size-sm); display: flex; justify-content: space-between;
}
.doc-meta { color: var(--text-muted); font-size: 11px; }

.btn-hamburger { background: none; border: none; color: var(--text-header); font-size: 18px; cursor: pointer; padding: 0 4px; }
.btn-new-chat { background: var(--primary); color: white; border: none; border-radius: 50%; width: 28px; height: 28px; font-size: 18px; line-height: 1; cursor: pointer; }
.btn-theme { background: none; border: none; color: var(--text-header); font-size: 16px; cursor: pointer; margin-left: auto; }
.session-search {
  width: 100%; padding: 6px 10px; border: 1px solid var(--border-color);
  border-radius: var(--radius-sm); font-size: 12px; margin-bottom: var(--space-sm);
  background: var(--bg-white); color: var(--text-primary); outline: none;
}
.session-list { margin-top: var(--space-xl); border-top: 1px solid var(--border-color); padding-top: var(--space-md); }
.session-list h3 { font-size: var(--font-size-sm); color: var(--text-secondary); margin-bottom: var(--space-sm); }
.session-item {
  padding: var(--space-sm); margin-bottom: var(--space-xs);
  background: var(--bg-hover); border-radius: var(--radius-sm);
  font-size: var(--font-size-sm); cursor: pointer; display: flex; justify-content: space-between;
}
.session-item.active { border-left: 3px solid var(--primary); }
.session-title { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.btn-del { background: none; border: none; color: var(--text-muted); cursor: pointer; font-size: 14px; }
.btn-export { background: none; border: none; color: var(--text-muted); cursor: pointer; font-size: 12px; padding: 0 2px; }
.btn-export:hover { color: var(--primary); }
.btn-del:hover { color: var(--text-error); }
.btn-del-doc {
  background: none; border: none; color: var(--text-muted);
  cursor: pointer; font-size: 14px; line-height: 1; padding: 0 4px;
}
.btn-del-doc:hover { color: var(--text-error); }

@media (max-width: 768px) {
  .sidebar { position: fixed; left: -300px; top: 48px; bottom: 0; z-index: 10;
    width: 280px; box-shadow: var(--shadow-sm); }
  .sidebar.open { left: 0; }
  .header { padding: var(--space-sm) var(--space-md); }
  .header h1 { font-size: var(--font-size-lg); }
}
</style>
