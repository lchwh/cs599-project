import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import ChatPanel from './ChatPanel.vue'

vi.mock('../api/index.js', () => ({
  agentChatStream: vi.fn()
}))
vi.mock('../composables/useToast.js', () => ({
  useToast: () => ({ success: vi.fn(), error: vi.fn() })
}))

import { agentChatStream } from '../api/index.js'

describe('ChatPanel', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    setActivePinia(createPinia())
  })

  function createWrapper() {
    return mount(ChatPanel, {
      global: { plugins: [createPinia()] },
      attachTo: document.body
    })
  }

  it('should render welcome page when no messages', () => {
    const wrapper = createWrapper()
    expect(wrapper.find('.welcome').exists()).toBe(true)
    expect(wrapper.text()).toContain('今天想了解什么')
  })

  it('should disable send button for empty input', async () => {
    const wrapper = createWrapper()
    // Initially input is empty, button should be disabled
    const button = wrapper.find('button[type="submit"]')
    expect(button.element.disabled).toBe(true)
  })

  it('should enable send button with valid input', async () => {
    const wrapper = createWrapper()
    const input = wrapper.find('input[placeholder="输入问题..."]')
    await input.setValue('你好')
    const button = wrapper.find('button[type="submit"]')
    expect(button.element.disabled).toBe(false)
  })

  it('should display user message after send', async () => {
    agentChatStream.mockImplementation((msg, onChunk, onDone) => {
      onChunk('回复')
      onDone()
    })

    const wrapper = createWrapper()
    await wrapper.find('input[placeholder="输入问题..."]').setValue('你好')
    await wrapper.find('form').trigger('submit.prevent')
    await wrapper.vm.$nextTick()
    await wrapper.vm.$nextTick()

    const userMsgs = wrapper.findAll('.msg.user')
    expect(userMsgs.length).toBe(1)
    expect(userMsgs[0].text()).toContain('你好')
  })

  it('should display thinking animation during streaming', async () => {
    agentChatStream.mockImplementation((msg, onChunk) => {
      // No onChunk call — simulate waiting for first response
    })

    const wrapper = createWrapper()
    await wrapper.find('input[placeholder="输入问题..."]').setValue('测试')
    await wrapper.find('form').trigger('submit.prevent')
    await wrapper.vm.$nextTick()

    // Thinking animation should be visible before first chunk
    expect(wrapper.find('.thinking').exists()).toBe(true)
  })

  it('should block concurrent sends while streaming', async () => {
    // Make stream hang
    agentChatStream.mockImplementation(() => {})

    const wrapper = createWrapper()
    await wrapper.find('input[placeholder="输入问题..."]').setValue('测试')
    await wrapper.find('form').trigger('submit.prevent')
    await wrapper.vm.$nextTick()

    // Button and input should be disabled during streaming
    const button = wrapper.find('button[type="submit"]')
    const input = wrapper.find('input[placeholder="输入问题..."]')
    expect(button.element.disabled).toBe(true)
    expect(input.element.disabled).toBe(true)
  })

  it('should show error message on stream failure', async () => {
    agentChatStream.mockImplementation((msg, onChunk, onDone, onError) => {
      onError(new Error('Network Error'))
    })

    const wrapper = createWrapper()
    await wrapper.find('input[placeholder="输入问题..."]').setValue('错误测试')
    await wrapper.find('form').trigger('submit.prevent')
    await wrapper.vm.$nextTick()

    const errorMsgs = wrapper.findAll('.msg.error')
    expect(errorMsgs.length).toBeGreaterThanOrEqual(1)
    expect(errorMsgs[0].text()).toContain('请求失败')
  })

  it('should maintain multi-turn conversation', async () => {
    agentChatStream.mockImplementation((msg, onChunk, onDone) => {
      onChunk('回复: ' + msg)
      onDone()
    })

    const wrapper = createWrapper()
    // First message
    await wrapper.find('input[placeholder="输入问题..."]').setValue('问题1')
    await wrapper.find('form').trigger('submit.prevent')
    await wrapper.vm.$nextTick()
    await wrapper.vm.$nextTick()

    // Wait for streaming to complete
    await new Promise(r => setTimeout(r, 30))
    await wrapper.vm.$nextTick()

    // Second message
    await wrapper.find('input[placeholder="输入问题..."]').setValue('问题2')
    await wrapper.find('form').trigger('submit.prevent')
    await wrapper.vm.$nextTick()
    await wrapper.vm.$nextTick()

    const allMsgs = wrapper.findAll('.msg')
    expect(allMsgs.length).toBeGreaterThanOrEqual(3) // user1+assistant1+user2+assistant2
  })
})
