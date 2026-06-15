import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import DocumentUpload from './DocumentUpload.vue'

vi.mock('../api/index.js', () => ({
  uploadDocumentWithProgress: vi.fn()
}))
vi.mock('../composables/useToast.js', () => ({
  useToast: () => ({ success: vi.fn() })
}))

import { uploadDocumentWithProgress } from '../api/index.js'
import { useDocumentStore } from '../stores/documents.js'

describe('DocumentUpload', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    setActivePinia(createPinia())
  })

  function createWrapper() {
    return mount(DocumentUpload, {
      global: { plugins: [createPinia()] }
    })
  }

  it('should render upload zone with prompt text', () => {
    const wrapper = createWrapper()
    expect(wrapper.find('.drop-zone').exists()).toBe(true)
    expect(wrapper.find('.drop-zone p').text()).toContain('拖拽')
  })

  it('should show uploading state', async () => {
    uploadDocumentWithProgress.mockReturnValue(new Promise(() => {}))

    const wrapper = createWrapper()
    const input = wrapper.find('input[type="file"]')
    const testFile = new File(['content'], 'test.txt', { type: 'text/plain' })
    Object.defineProperty(input.element, 'files', { value: [testFile] })
    await input.trigger('change')
    await wrapper.vm.$nextTick()

    expect(wrapper.find('.drop-zone p').text()).toContain('处理中')
  })

  it('should add document to store on success', async () => {
    uploadDocumentWithProgress.mockResolvedValue({ fileName: 'test.txt', segmentCount: 3, id: 'abc' })

    const wrapper = createWrapper()
    const input = wrapper.find('input[type="file"]')
    const testFile = new File(['hello'], 'test.txt', { type: 'text/plain' })
    Object.defineProperty(input.element, 'files', { value: [testFile] })
    await input.trigger('change')

    await new Promise(r => setTimeout(r, 50))
    await wrapper.vm.$nextTick()

    const docStore = useDocumentStore()
    expect(docStore.documents.length).toBe(1)
    expect(docStore.documents[0].fileName).toBe('test.txt')
  })

  it('should reject invalid file type on drag', async () => {
    const wrapper = createWrapper()
    const dropEvent = new Event('drop')
    Object.defineProperty(dropEvent, 'dataTransfer', {
      value: { files: [new File([''], 'bad.exe', { type: 'application/x-msdownload' })] }
    })
    await wrapper.find('.drop-zone').element.dispatchEvent(dropEvent)
    await wrapper.vm.$nextTick()

    expect(wrapper.find('.error').text()).toContain('不支持的文件类型')
  })

  it('should show error on upload failure', async () => {
    uploadDocumentWithProgress.mockRejectedValue(new Error('网络错误'))

    const wrapper = createWrapper()
    const input = wrapper.find('input[type="file"]')
    const testFile = new File(['content'], 'test.txt', { type: 'text/plain' })
    Object.defineProperty(input.element, 'files', { value: [testFile] })
    await input.trigger('change')

    await new Promise(r => setTimeout(r, 50))
    await wrapper.vm.$nextTick()

    expect(wrapper.find('.error').text()).toContain('上传失败')
  })

  it('should accept valid file types', () => {
    const wrapper = createWrapper()
    const input = wrapper.find('input[type="file"]')
    const accept = input.attributes('accept')
    expect(accept).toContain('.txt')
    expect(accept).toContain('.pdf')
    expect(accept).toContain('.md')
  })
})
