import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useChatStore = defineStore('chat', () => {
  const sessions = ref([])       // [{ id, title, messages: [], createdAt }]
  const activeId = ref(null)

  const activeSession = computed(() =>
    sessions.value.find(s => s.id === activeId.value) || null
  )

  function newSession() {
    const session = {
      id: Date.now().toString(36),
      title: '新对话',
      messages: [],
      createdAt: new Date().toISOString()
    }
    sessions.value.unshift(session)
    activeId.value = session.id
    return session
  }

  function getOrCreateSession() {
    if (activeId.value && sessions.value.some(s => s.id === activeId.value)) {
      return activeSession.value
    }
    return newSession()
  }

  function deleteSession(id) {
    sessions.value = sessions.value.filter(s => s.id !== id)
    if (activeId.value === id) {
      activeId.value = sessions.value.length > 0 ? sessions.value[0].id : null
    }
  }

  function addMessage(msg) {
    const session = getOrCreateSession()
    session.messages.push(msg)
    // Auto-title from first user message
    if (session.title === '新对话' && msg.role === 'user') {
      session.title = msg.content.slice(0, 30) + (msg.content.length > 30 ? '...' : '')
    }
  }

  function clearCurrentSession() {
    const session = activeSession.value
    if (session) session.messages = []
  }

  return { sessions, activeId, activeSession, newSession, getOrCreateSession,
    deleteSession, addMessage, clearCurrentSession }
})
