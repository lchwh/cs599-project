<template>
  <div class="chat-panel">
    <div class="messages" ref="msgContainer">
      <div v-if="messages.length === 0" class="empty">
        <p>👋 上传文档后开始提问</p>
      </div>
      <div v-for="(msg, i) in messages" :key="i" :class="['msg', msg.role]">
        <div class="msg-content">{{ msg.content }}</div>
      </div>
      <div v-if="streaming" class="msg assistant">
        <div class="msg-content">{{ streamText }}<span class="cursor">|</span></div>
      </div>
    </div>
    <form class="input-area" @submit.prevent="send">
      <input v-model="input" placeholder="输入问题..." :disabled="streaming" />
      <button type="submit" :disabled="!input.trim() || streaming">发送</button>
    </form>
  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'
import { agentChatStream } from '../api/index.js'

const messages = ref([])
const input = ref('')
const streaming = ref(false)
const streamText = ref('')
const msgContainer = ref(null)

async function send() {
  const text = input.value.trim()
  if (!text || streaming.value) return

  messages.value.push({ role: 'user', content: text })
  input.value = ''
  streaming.value = true
  streamText.value = ''

  agentChatStream(text,
    (chunk) => {
      streamText.value += chunk
      nextTick(() => {
        if (msgContainer.value) {
          msgContainer.value.scrollTop = msgContainer.value.scrollHeight
        }
      })
    },
    () => {
      if (streamText.value) {
        messages.value.push({ role: 'assistant', content: streamText.value })
      }
      streamText.value = ''
      streaming.value = false
    },
    (err) => {
      messages.value.push({ role: 'error', content: '请求失败: ' + err.message })
      streamText.value = ''
      streaming.value = false
    }
  )
}
</script>

<style scoped>
.chat-panel { display: flex; flex-direction: column; height: 100%; }
.messages { flex: 1; overflow-y: auto; padding: 16px; }
.empty { display: flex; height: 100%; align-items: center; justify-content: center; color: #aaa; }
.msg { margin-bottom: 12px; max-width: 80%; }
.msg.user { margin-left: auto; }
.msg.user .msg-content { background: #7c5cfc; color: white; }
.msg.assistant .msg-content { background: white; border: 1px solid #e0e0e0; }
.msg.error .msg-content { background: #fff0f0; color: #e74c3c; }
.msg-content { padding: 10px 14px; border-radius: 10px; font-size: 14px; line-height: 1.6; white-space: pre-wrap; }
.cursor { animation: blink 1s infinite; }
@keyframes blink { 0%, 50% { opacity: 1; } 51%, 100% { opacity: 0; } }
.input-area { display: flex; padding: 12px; border-top: 1px solid #e0e0e0; background: white; }
.input-area input { flex: 1; padding: 10px 14px; border: 1px solid #ddd; border-radius: 8px; font-size: 14px; outline: none; }
.input-area input:focus { border-color: #7c5cfc; }
.input-area button { margin-left: 8px; padding: 10px 20px; background: #7c5cfc; color: white; border: none; border-radius: 8px; cursor: pointer; font-size: 14px; }
.input-area button:disabled { opacity: 0.5; cursor: default; }
</style>
