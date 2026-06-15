<template>
  <div class="chat-panel">
    <div class="messages" ref="msgContainer">
      <!-- 欢迎页 -->
      <div v-if="messages.length === 0 && !streaming" class="welcome">
        <div class="welcome-icon">📚</div>
        <h2>今天想了解什么？</h2>
        <p class="welcome-sub">向智能学习助手提问，或上传文档后开始</p>
        <div class="suggested-questions">
          <button v-for="(q, i) in suggestedQuestions" :key="i"
                  class="suggested-btn" @click="useQuestion(q)">{{ q }}</button>
        </div>
      </div>

      <!-- 消息列表 -->
      <div v-for="msg in messages" :key="msg.id" :class="['msg', msg.role]"
           @mouseenter="msg.showActions = true" @mouseleave="msg.showActions = false">
        <!-- 工具调用卡片 -->
        <div v-if="msg.role === 'tool'" class="tool-card" @click="msg.expanded = !msg.expanded">
          <span class="tool-icon">🔧</span>
          <span class="tool-name">{{ msg.toolName }}</span>
          <span class="tool-status">{{ msg.toolStatus }}</span>
          <span class="tool-expand">{{ msg.expanded ? '▾' : '▸' }}</span>
          <div v-if="msg.expanded && msg.toolOutput" class="tool-output">{{ msg.toolOutput }}</div>
        </div>
        <!-- 普通消息 -->
        <template v-else>
          <div class="msg-header" v-if="msg.timestamp">
            <span class="msg-role">{{ msg.role === 'user' ? '你' : '助手' }}</span>
            <span class="msg-time">{{ msg.timestamp }}</span>
          </div>
          <div class="msg-content" v-if="msg.role === 'assistant'" v-html="renderMarkdown(msg.content)"></div>
          <div class="msg-content" v-else>{{ msg.content }}</div>
          <!-- 来源标签 -->
          <div v-if="msg.role === 'assistant' && extractSources(msg.content).length" class="sources">
            📎 参考:
            <span v-for="(src, i) in extractSources(msg.content)" :key="i" class="source-chip">{{ src }}</span>
          </div>
          <!-- 操作栏 -->
          <div v-if="msg.showActions && msg.role === 'assistant'" class="msg-actions">
            <button @click="quickFeedback('赞', msg)" title="赞">👍</button>
            <button @click="quickFeedback('踩', msg)" title="踩">👎</button>
            <button @click="copyText(msg.content)" title="复制">📋</button>
            <button @click="retry(msg)" title="重试">🔄</button>
          </div>
        </template>
      </div>

      <!-- 流式中的工具卡片（实时出现） -->
      <div v-for="tt in activeTools" :key="'tool-' + tt.id" class="tool-card active">
        <span class="tool-icon">🔧</span>
        <span class="tool-name">{{ tt.toolName }}</span>
        <span class="tool-status">{{ tt.done ? '✓ 完成' : '执行中...' }}</span>
        <div v-if="tt.done && tt.output" class="tool-output-mini">{{ tt.output }}</div>
      </div>

      <!-- 思考动画 -->
      <div v-if="streaming && streamText" class="msg assistant">
        <div class="msg-content" v-html="renderMarkdown(streamText)"></div>
      </div>
      <div v-if="streaming && !streamText" class="thinking">
        <span>思考中</span><span class="dots"><span>.</span><span>.</span><span>.</span></span>
      </div>
    </div>

    <form class="input-area" @submit.prevent="send">
      <input ref="inputRef" v-model="input" placeholder="输入问题..." :disabled="streaming" />
      <button type="submit" :disabled="!input.trim() || streaming">发送</button>
    </form>
  </div>
</template>

<script setup>
import { ref, nextTick, onBeforeUnmount, computed } from 'vue'
import { useChatStore } from '../stores/chat.js'
import { useToast } from '../composables/useToast.js'
import { agentChatStream } from '../api/index.js'
import { renderMarkdown } from '../composables/useMarkdown.js'
import { onKeyStroke } from '@vueuse/core'

const chatStore = useChatStore()
const { success } = useToast()

const messages = computed(() => chatStore.activeSession?.messages || [])
const input = ref('')
const streaming = ref(false)
const streamText = ref('')
const msgContainer = ref(null)
const inputRef = ref(null)
const activeTools = ref([])
let msgId = 0
let abortController = null

const suggestedQuestions = [
  '知识库里有哪些文档？',
  '帮我总结一下已上传的文档内容',
  '文档中提到了哪些关键技术？',
  '请整理一份学习笔记'
]

function now() {
  return new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

function copyText(text) {
  navigator.clipboard.writeText(text).then(() => success('已复制'))
}

function extractSources(text) {
  const re = /\[来源:\s*([^\]]+)\]/g
  const sources = new Set()
  let m
  while ((m = re.exec(text)) !== null) sources.add(m[1])
  return [...sources]
}

function useQuestion(q) {
  input.value = q
  inputRef.value?.focus()
}

function quickFeedback(type, msg) {
  const fbMsg = type === '赞' ? '这个回答很好，给个赞' : '这个回答不太准确'
  chatStore.addMessage({ id: ++msgId, role: 'user', content: fbMsg, timestamp: now() })
  // 异步发送反馈，不阻塞 UI
  agentChatStream(fbMsg,
    () => {},
    () => {},
    () => {},
    () => {}, () => {},
    undefined
  )
}

function retry(msg) {
  // 找到消息之前的最后一条用户消息并重新发送
  const allMsgs = messages.value
  for (let i = allMsgs.length - 1; i >= 0; i--) {
    if (allMsgs[i].role === 'user') {
      input.value = allMsgs[i].content
      send()
      return
    }
  }
}

onBeforeUnmount(() => {
  if (abortController) abortController.abort()
})

onKeyStroke('Enter', (e) => {
  if (e.ctrlKey || e.metaKey) send()
})

async function send() {
  const text = input.value.trim()
  if (!text || streaming.value) return

  chatStore.getOrCreateSession()
  chatStore.addMessage({ id: ++msgId, role: 'user', content: text, timestamp: now() })
  input.value = ''
  streaming.value = true
  streamText.value = ''
  activeTools.value = []

  abortController = new AbortController()

  agentChatStream(text,
    (chunk) => {
      streamText.value += chunk
      nextTick(() => scrollBottom())
    },
    () => {
      if (streamText.value) {
        chatStore.addMessage({ id: ++msgId, role: 'assistant', content: streamText.value, timestamp: now() })
        success('回复完成')
      }
      streamText.value = ''
      streaming.value = false
      abortController = null
      // 保留 activeTools 显示一会儿
      setTimeout(() => { activeTools.value = [] }, 2000)
    },
    (err) => {
      chatStore.addMessage({ id: ++msgId, role: 'error', content: '请求失败: ' + err.message, timestamp: now() })
      streamText.value = ''
      streaming.value = false
      activeTools.value = []
      abortController = null
    },
    // onToolStart
    (evt) => {
      activeTools.value = [
        ...activeTools.value,
        { id: Date.now(), toolName: evt.toolName, input: evt.input, done: false, output: '' }
      ]
      scrollBottom()
    },
    // onToolEnd
    (evt) => {
      const match = activeTools.value.filter(t => t.toolName === evt.toolName && !t.done)
      if (match.length) {
        match[match.length - 1].done = true
        match[match.length - 1].output = evt.output
      }
      scrollBottom()
    },
    abortController.signal
  )
}

function scrollBottom() {
  nextTick(() => {
    if (msgContainer.value) {
      msgContainer.value.scrollTop = msgContainer.value.scrollHeight
    }
  })
}
</script>

<style scoped>
.chat-panel { display: flex; flex-direction: column; height: 100%; }
.messages { flex: 1; overflow-y: auto; padding: var(--space-lg); }

/* 欢迎页 */
.welcome { text-align: center; padding-top: 80px; }
.welcome-icon { font-size: 48px; margin-bottom: 16px; }
.welcome h2 { font-size: 22px; color: var(--text-primary); margin-bottom: 8px; }
.welcome-sub { color: var(--text-secondary); margin-bottom: 32px; }
.suggested-questions { display: flex; flex-wrap: wrap; gap: 8px; justify-content: center; }
.suggested-btn {
  padding: 8px 16px; border: 1px solid var(--border-color);
  border-radius: 20px; background: var(--bg-white); color: var(--text-primary);
  font-size: var(--font-size-sm); cursor: pointer; transition: all 0.2s;
}
.suggested-btn:hover { border-color: var(--primary); color: var(--primary); }

/* 消息 */
.msg { margin-bottom: var(--space-md); max-width: 80%; position: relative; }
.msg.user { margin-left: auto; }
.msg.user .msg-content { background: var(--bg-msg-user); color: var(--text-user-msg); }
.msg.assistant .msg-content { background: var(--bg-msg-assistant); border: 1px solid var(--border-color); }
.msg.error .msg-content { background: var(--bg-msg-error); color: var(--text-error); }
.msg-content {
  padding: 10px 14px; border-radius: var(--radius-lg);
  font-size: var(--font-size); line-height: 1.6; white-space: pre-wrap;
}
.msg-content :deep(h1), .msg-content :deep(h2), .msg-content :deep(h3) { margin: 8px 0 4px; }
.msg-content :deep(code) { background: var(--bg-hover); padding: 2px 6px; border-radius: 3px; font-size: 13px; }
.msg-content :deep(pre) {
  background: #1e1e2e; color: #e0e0e0; padding: var(--space-md);
  border-radius: var(--radius-sm); overflow-x: auto; position: relative;
}
.msg-content :deep(pre code) { background: none; padding: 0; }
.msg-header { display: flex; gap: var(--space-sm); margin-bottom: var(--space-xs); font-size: 11px; color: var(--text-muted); }
.msg-role { font-weight: 600; }

/* 操作栏 */
.msg-actions {
  display: flex; gap: 4px; margin-top: 4px; opacity: 0.7;
}
.msg-actions button {
  background: none; border: 1px solid var(--border-color);
  border-radius: 4px; padding: 2px 6px; cursor: pointer; font-size: 12px;
}
.msg-actions button:hover { background: var(--bg-hover); }

/* 来源标签 */
.sources { margin-top: 4px; font-size: 11px; color: var(--text-muted); display: flex; flex-wrap: wrap; align-items: center; gap: 4px; }
.source-chip { background: var(--bg-hover); padding: 1px 6px; border-radius: 3px; cursor: default; }

/* 工具卡片 */
.tool-card {
  display: flex; align-items: center; gap: 8px;
  padding: 8px 12px; margin-bottom: 8px;
  background: var(--primary-light); border-radius: var(--radius-sm);
  font-size: var(--font-size-sm); cursor: pointer; max-width: 320px;
}
.tool-card.active { border: 1px solid var(--primary); }
.tool-icon { font-size: 14px; }
.tool-name { font-weight: 600; color: var(--primary); }
.tool-status { color: var(--text-secondary); font-size: 11px; }
.tool-expand { margin-left: auto; color: var(--text-muted); }
.tool-output, .tool-output-mini {
  width: 100%; margin-top: 4px; padding: 6px; background: var(--bg-white);
  border-radius: 4px; font-size: 11px; color: var(--text-secondary); max-height: 80px; overflow-y: auto;
}

/* 思考动画 */
.thinking { display: flex; align-items: center; gap: 2px; color: var(--text-muted); padding: 10px 14px; }
.dots span { animation: dotBounce 1.4s infinite; opacity: 0; font-size: 20px; }
.dots span:nth-child(1) { animation-delay: 0s; }
.dots span:nth-child(2) { animation-delay: 0.2s; }
.dots span:nth-child(3) { animation-delay: 0.4s; }
@keyframes dotBounce { 0%, 80%, 100% { opacity: 0; } 40% { opacity: 1; } }

/* 输入区 */
.input-area { display: flex; padding: var(--space-md); border-top: 1px solid var(--border-color); background: var(--bg-white); }
.input-area input { flex: 1; padding: 10px 14px; border: 1px solid var(--border-input); border-radius: var(--radius-md); font-size: var(--font-size); outline: none; background: var(--bg-white); color: var(--text-primary); }
.input-area input:focus { border-color: var(--border-input-focus); }
.input-area button { margin-left: var(--space-sm); padding: 10px 20px; background: var(--primary); color: var(--text-white); border: none; border-radius: var(--radius-md); cursor: pointer; font-size: var(--font-size); }
.input-area button:disabled { opacity: 0.5; cursor: default; }
</style>
