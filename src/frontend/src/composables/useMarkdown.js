import { marked } from 'marked'

/** 将 Markdown 文本渲染为安全的 HTML */
export function renderMarkdown(text) {
  if (!text) return ''
  return marked.parse(text, { breaks: true, gfm: true })
}
