<script setup>
import { ref, watch, onBeforeUnmount, nextTick } from 'vue'
import MarkdownIt from 'markdown-it'
import markdownItKatex from '@traptitech/markdown-it-katex'
import hljs from 'highlight.js'
import 'highlight.js/styles/github.css'
import 'katex/dist/katex.min.css'
import mermaid from 'mermaid'

/**
 * MarkdownContent — 把一段文本渲染为 Markdown + 代码高亮 + LaTeX + Mermaid
 * - markdown: markdown-it（html:false 防 XSS）
 * - 代码高亮: highlight.js（```js 等语言标记自动高亮，hover 显示复制按钮）
 * - latex: @traptitech/markdown-it-katex（$..$ / $$..$$）
 * - mermaid: ```mermaid 代码块 → mermaid.run 渲染为图表
 * - streaming: 为 true 时在末尾显示闪烁光标（DeepSeek 式流式效果）
 * AI 消息用它；用户消息保持纯文本，不走此组件。
 */
const props = defineProps({
  content: { type: String, default: '' },
  streaming: { type: Boolean, default: false },
})

const containerRef = ref(null)
const renderedHtml = ref('')
let debounceTimer = null

// 模块级单例 markdown 实例
const md = new MarkdownIt({
  html: false,
  linkify: true,
  breaks: true,
  validateLink: (url) => /^(https?:|mailto:)/i.test(url),
})
md.use(markdownItKatex, { throwOnError: false })

// ```mermaid → <pre class="markdown-mermaid">；其余代码块 → highlight.js 高亮
const defaultFence = md.renderer.rules.fence
  || ((tokens, idx, options, env, self) => self.renderToken(tokens, idx, options))
md.renderer.rules.fence = (tokens, idx, options, env, self) => {
  const token = tokens[idx]
  const lang = token.info.trim()
  if (lang === 'mermaid') {
    return `<pre class="markdown-mermaid">\n${token.content}\n</pre>`
  }
  if (lang && hljs.getLanguage(lang)) {
    try {
      const highlighted = hljs.highlight(token.content, { language: lang, ignoreIllegals: true }).value
      return `<pre class="hljs"><code class="language-${md.utils.escapeHtml(lang)}">${highlighted}</code></pre>`
    } catch (e) { /* 高亮失败走默认转义输出 */ }
  }
  return defaultFence(tokens, idx, options, env, self)
}

function render() {
  renderedHtml.value = props.content ? md.render(props.content) : ''
  // 防抖：流式输出期间避免每 chunk 都重跑 mermaid
  clearTimeout(debounceTimer)
  debounceTimer = setTimeout(runMermaid, 250)
  nextTick(() => { attachCopyButtons(); updateStreamCursor() })
}

async function runMermaid() {
  const el = containerRef.value
  if (!el) return
  const blocks = el.querySelectorAll('pre.markdown-mermaid')
  if (!blocks.length) return
  try {
    mermaid.initialize({ startOnLoad: false, theme: 'default', securityLevel: 'strict' })
    await mermaid.run({ nodes: blocks })
  } catch (e) {
    console.warn('[MarkdownContent] mermaid 渲染失败:', e)
  }
}

/** 给每个高亮代码块加「复制」按钮（hover 显示） */
function attachCopyButtons() {
  const el = containerRef.value
  if (!el) return
  el.querySelectorAll('pre.hljs').forEach(pre => {
    if (pre.querySelector('.md-copy-btn')) return
    const btn = document.createElement('button')
    btn.className = 'md-copy-btn'
    btn.type = 'button'
    btn.textContent = '复制'
    btn.addEventListener('click', async () => {
      const code = pre.querySelector('code')
      const text = code ? code.innerText : ''
      try {
        await navigator.clipboard.writeText(text)
        btn.textContent = '已复制'
        setTimeout(() => { btn.textContent = '复制' }, 1500)
      } catch (e) {
        btn.textContent = '复制失败'
      }
    })
    pre.classList.add('md-code-block')
    pre.appendChild(btn)
  })
}

/** streaming 时在末尾追加闪烁光标，模拟 DeepSeek 式打字效果 */
function updateStreamCursor() {
  const el = containerRef.value
  if (!el) return
  el.querySelectorAll('.md-stream-cursor').forEach(n => n.remove())
  if (!props.streaming) return
  const cursor = document.createElement('span')
  cursor.className = 'md-stream-cursor'
  cursor.textContent = '▍'
  const last = el.lastElementChild
  if (last && /^(P|LI|TD|H[1-6]|BLOCKQUOTE)$/.test(last.tagName)) {
    last.appendChild(cursor) // 内联在段落末尾
  } else {
    el.appendChild(cursor)
  }
}

watch(() => [props.content, props.streaming], render, { immediate: true })
onBeforeUnmount(() => clearTimeout(debounceTimer))
</script>

<template>
  <div ref="containerRef" class="markdown-content" v-html="renderedHtml"></div>
</template>

<style scoped>
.markdown-content { line-height: 1.7; font-size: 13px; color: var(--color-text, #1d2129); word-break: break-word; }
.markdown-content :deep(h1), .markdown-content :deep(h2), .markdown-content :deep(h3),
.markdown-content :deep(h4), .markdown-content :deep(h5), .markdown-content :deep(h6) { margin: 10px 0 6px; font-weight: 700; }
.markdown-content :deep(p) { margin: 6px 0; }
.markdown-content :deep(ul), .markdown-content :deep(ol) { padding-left: 1.4em; margin: 6px 0; }
.markdown-content :deep(li) { margin: 2px 0; }
.markdown-content :deep(a) { color: #4F7BFF; }
.markdown-content :deep(table) { border-collapse: collapse; margin: 8px 0; }
.markdown-content :deep(th), .markdown-content :deep(td) { border: 1px solid #e2e8f0; padding: 4px 10px; }
.markdown-content :deep(blockquote) { border-left: 3px solid #cbd5e1; margin: 8px 0; padding: 2px 12px; color: #64748b; }
.markdown-content :deep(pre) { background: #f6f8fa; padding: 10px 12px; border-radius: 8px; overflow-x: auto; margin: 8px 0; }
.markdown-content :deep(pre.markdown-mermaid) { background: transparent; text-align: center; }
.markdown-content :deep(code) { font-family: Consolas, 'JetBrains Mono', monospace; font-size: 0.92em; }
.markdown-content :deep(p > code), .markdown-content :deep(li > code) { background: #f1f5f9; padding: 1px 5px; border-radius: 4px; }
.markdown-content :deep(.katex) { font-size: 1.05em; }

/* ═══ 代码块复制按钮（hover 显示）═══ */
.markdown-content :deep(pre.md-code-block) { position: relative; }
.markdown-content :deep(.md-copy-btn) { position: absolute; top: 6px; right: 8px; padding: 2px 8px; border-radius: 6px; font-size: 11px; color: #64748b; background: #fff; border: 1px solid #e2e8f0; cursor: pointer; opacity: 0; transition: opacity .15s; }
.markdown-content :deep(pre.md-code-block:hover .md-copy-btn) { opacity: 1; }

/* ═══ 流式闪烁光标（DeepSeek 式）═══ */
.markdown-content :deep(.md-stream-cursor) { display: inline-block; margin-left: 1px; font-weight: 700; color: #4F7BFF; animation: md-blink 1s step-end infinite; }
@keyframes md-blink { 0%, 100% { opacity: 1; } 50% { opacity: 0; } }
</style>
