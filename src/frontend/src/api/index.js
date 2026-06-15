const BASE = '/api'

/** 检查 HTTP 响应状态，非 ok 时提取错误信息并抛出 */
async function checkResponse(res) {
  if (!res.ok) {
    let errorMsg = `HTTP ${res.status}`
    try {
      const body = await res.json()
      if (body.message) errorMsg = body.message
      else if (body.error) errorMsg = body.error
    } catch (_) {
      // 若响应体不是 JSON，使用默认错误信息
    }
    throw new Error(errorMsg)
  }
  return res
}

export async function uploadDocument(file, signal) {
  const form = new FormData()
  form.append('file', file)
  const res = await fetch(`${BASE}/documents/upload`, {
    method: 'POST',
    body: form,
    signal
  })
  await checkResponse(res)
  return res.json()
}

/** 带进度回调的上传（使用 XMLHttpRequest） */
export function uploadDocumentWithProgress(file, onProgress, signal) {
  return new Promise((resolve, reject) => {
    const xhr = new XMLHttpRequest()
    xhr.open('POST', `${BASE}/documents/upload`)
    xhr.upload.onprogress = (e) => {
      if (e.lengthComputable && onProgress) {
        onProgress(Math.round((e.loaded / e.total) * 100))
      }
    }
    xhr.onload = () => {
      if (xhr.status >= 200 && xhr.status < 300) {
        resolve(JSON.parse(xhr.responseText))
      } else {
        let msg = `HTTP ${xhr.status}`
        try { const b = JSON.parse(xhr.responseText); if (b.message) msg = b.message } catch (_) {}
        reject(new Error(msg))
      }
    }
    xhr.onerror = () => reject(new Error('网络错误'))
    if (signal) signal.addEventListener('abort', () => xhr.abort())
    const form = new FormData()
    form.append('file', file)
    xhr.send(form)
  })
}

export async function queryRag(question, signal) {
  const res = await fetch(`${BASE}/query`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ question }),
    signal
  })
  await checkResponse(res)
  return res.json()
}

export async function agentChat(message, signal) {
  const res = await fetch(`${BASE}/agent/chat`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ message }),
    signal
  })
  await checkResponse(res)
  return res.json()
}

export function agentChatStream(message, onChunk, onDone, onError, onToolStart, onToolEnd, signal) {
  fetch(`${BASE}/agent/chat/stream`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ message }),
    signal
  }).then(async (res) => {
    if (!res.ok) {
      let errorMsg = `服务器错误 (${res.status})`
      try {
        const body = await res.json()
        if (body.message) errorMsg = body.message
      } catch (_) {}
      throw new Error(errorMsg)
    }
    const reader = res.body.getReader()
    const decoder = new TextDecoder()
    let buffer = ''
    while (true) {
      const { done, value } = await reader.read()
      if (done) { onDone(); break }
      buffer += decoder.decode(value, { stream: true })
      const lines = buffer.split(/\r?\n/)
      buffer = lines.pop() || ''
      for (const line of lines) {
        if (!line.startsWith('data:')) continue
        const text = line.slice(5).trim()
        if (text === '[ERROR]') { onError(new Error('服务器处理出错')); return }
        if (text === '[DONE]') { /* skip, handled by onDone */ }
        else if (text.startsWith('[TOOL_START]')) {
          // Format: [TOOL_START] tool_name | null
          const parts = text.slice(13).split('|').map(s => s.trim())
          if (onToolStart) onToolStart({ toolName: parts[0], input: parts[1] || '' })
        } else if (text.startsWith('[TOOL_END]')) {
          // Format: [TOOL_END] tool_name | output
          const parts = text.slice(11).split('|').map(s => s.trim())
          if (onToolEnd) onToolEnd({ toolName: parts[0], output: parts[1] || '' })
        } else {
          onChunk(text)
        }
      }
    }
  }).catch((err) => {
    if (err.name !== 'AbortError') onError(err)
  })
}
