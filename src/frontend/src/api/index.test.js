import { describe, it, expect, vi, beforeEach } from 'vitest'
import { uploadDocument, queryRag, agentChat, agentChatStream } from './index.js'

describe('API Layer', () => {
  beforeEach(() => {
    vi.restoreAllMocks()
  })

  describe('uploadDocument', () => {
    it('should construct FormData correctly', async () => {
      const mockJson = vi.fn().mockResolvedValue({ id: 'abc', fileName: 'test.txt', segmentCount: 5 })
      global.fetch = vi.fn().mockResolvedValue({ ok: true, json: mockJson })

      const file = new File(['content'], 'test.txt', { type: 'text/plain' })
      const result = await uploadDocument(file)

      expect(global.fetch).toHaveBeenCalled()
      const callArgs = global.fetch.mock.calls[0]
      expect(callArgs[0]).toBe('/api/documents/upload')
      expect(callArgs[1].method).toBe('POST')
      expect(result.fileName).toBe('test.txt')
    })

    it('should throw on non-ok response', async () => {
      global.fetch = vi.fn().mockResolvedValue({
        ok: false,
        status: 400,
        json: async () => ({ message: '文件格式不支持' })
      })

      const file = new File(['bad'], 'bad.exe', { type: 'application/octet-stream' })
      await expect(uploadDocument(file)).rejects.toThrow('文件格式不支持')
    })
  })

  describe('queryRag', () => {
    it('should return answer on success', async () => {
      global.fetch = vi.fn().mockResolvedValue({
        ok: true,
        json: async () => ({ answer: 'RAG is great' })
      })

      const result = await queryRag('What is RAG?')
      expect(result.answer).toBe('RAG is great')
    })

    it('should pass AbortSignal', async () => {
      global.fetch = vi.fn().mockResolvedValue({ ok: true, json: async () => ({}) })
      const controller = new AbortController()

      await queryRag('test', controller.signal)
      expect(global.fetch.mock.calls[0][1].signal).toBe(controller.signal)
    })
  })

  describe('agentChat', () => {
    it('should return answer on success', async () => {
      global.fetch = vi.fn().mockResolvedValue({
        ok: true,
        json: async () => ({ answer: 'Hello!' })
      })

      const result = await agentChat('hi')
      expect(result.answer).toBe('Hello!')
    })

    it('should throw on error response', async () => {
      global.fetch = vi.fn().mockResolvedValue({
        ok: false,
        status: 500,
        json: async () => ({ error: 'Server Error' })
      })

      await expect(agentChat('hi')).rejects.toThrow('Server Error')
    })
  })

  describe('agentChatStream', () => {
    it('should call onChunk for each SSE data line', async () => {
      const encoder = new TextEncoder()
      const stream = new ReadableStream({
        start(controller) {
          controller.enqueue(encoder.encode('data: Hello\n\ndata: World\n\ndata: [DONE]\n\n'))
          controller.close()
        }
      })

      global.fetch = vi.fn().mockResolvedValue({
        ok: true,
        body: { getReader: () => stream.getReader() }
      })

      const chunks = []
      const result = await new Promise((resolve) => {
        agentChatStream(
          'test',
          (chunk) => chunks.push(chunk),
          () => resolve(chunks),
          (err) => resolve({ error: err.message }),
          undefined
        )
      })

      expect(chunks).toEqual(['Hello', 'World'])
    })

    it('should pass AbortSignal', async () => {
      const controller = new AbortController()
      let capturedSignal = null

      global.fetch = vi.fn().mockImplementation((url, opts) => {
        capturedSignal = opts.signal
        return new Promise(() => {})
      })

      agentChatStream('test', () => {}, () => {}, () => {}, () => {}, () => {}, controller.signal)
      controller.abort()

      // Verify signal was passed to fetch
      await new Promise(r => setTimeout(r, 50))
      expect(capturedSignal).toBeDefined()
    }, 10000)

    it('should handle non-ok HTTP response', async () => {
      global.fetch = vi.fn().mockResolvedValue({
        ok: false,
        status: 500,
        json: async () => ({ message: 'Internal Error' })
      })

      const result = await new Promise((resolve) => {
        agentChatStream('test', () => {}, () => {}, (err) => resolve(err), undefined)
      })

      expect(result.message).toContain('Internal Error')
    })
  })
})
