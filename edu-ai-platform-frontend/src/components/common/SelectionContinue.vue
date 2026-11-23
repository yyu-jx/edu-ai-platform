<script setup>
import { ref, reactive, watch, onMounted, onBeforeUnmount } from 'vue'

/**
 * SelectionContinue — 在 AI 消息中选中文字后，浮动显示「继续讲解」按钮。
 * 点击后把「请继续讲解这段内容：\n"..."」作为完整提示词通过 continue 事件发出，
 * 由父组件调用 sendMessage(text) 发送。
 *
 * props:
 *   - aiMsgSelector: 匹配 AI 消息气泡祖先的 CSS 选择器（.at__msg--ai / .wt__msg--ai）
 *   - streaming:     AI 正在回复时为 true，隐藏且不显示按钮
 *   - color:         按钮主题色
 * emit:
 *   - continue(prompt): 点击按钮时抛出的完整提示词
 */
const props = defineProps({
  aiMsgSelector: { type: String, required: true },
  streaming: { type: Boolean, default: false },
  color: { type: String, default: '#4F7BFF' },
})
const emit = defineEmits(['continue'])

const btnRef = ref(null)
const visible = ref(false)
const selectedText = ref('')
const pos = reactive({ top: 0, left: 0 })

const MAX_LEN = 1000

function hide() {
  visible.value = false
  selectedText.value = ''
}

function onMouseUp(e) {
  // 点击按钮本身的 mouseup 先于 click 触发，这里直接跳过，避免按钮在 click 前被隐藏
  if (btnRef.value && btnRef.value.contains(e.target)) return
  if (props.streaming) return hide()

  const sel = window.getSelection()
  if (!sel || sel.rangeCount === 0 || sel.isCollapsed) return hide()
  const text = sel.toString().trim()
  if (!text) return hide()

  const range = sel.getRangeAt(0)
  const common = range.commonAncestorContainer
  const el = common.nodeType === Node.ELEMENT_NODE ? common : common.parentElement
  if (!el || typeof el.closest !== 'function') return hide()
  // 只允许选中完全落在 AI 消息内；跨消息/用户气泡/历史面板的公共祖先匹配不到 → 拒绝
  if (!el.closest(props.aiMsgSelector)) return hide()

  const rect = range.getBoundingClientRect()
  if (!rect || (!rect.width && !rect.height)) return hide()
  // 靠近视口顶部时改为显示在选区下方
  pos.top = rect.top < 50 ? rect.bottom + 8 : rect.top - 44
  pos.left = Math.min(Math.max(24, rect.left + rect.width / 2), window.innerWidth - 24)
  selectedText.value = text.length > MAX_LEN ? text.slice(0, MAX_LEN) + '…' : text
  visible.value = true
}

function onMouseDown(e) {
  if (btnRef.value && btnRef.value.contains(e.target)) return
  hide() // 点击按钮之外任意处 → 收起
}

function onScrollCapture() { hide() } // capture 捕获 .wt__chat / .at__chat 的内部滚动

function onKeyUp(e) { if (e.shiftKey) onMouseUp(e) } // Shift+方向键 键盘选中也能触发

function onClick() {
  if (!selectedText.value) return
  emit('continue', `请继续讲解这段内容：\n"${selectedText.value}"`)
  hide()
}

// 发送态变为 true 时立即收起（覆盖用户直接点发送按钮的场景）
watch(() => props.streaming, v => { if (v) hide() })

onMounted(() => {
  document.addEventListener('mouseup', onMouseUp)
  document.addEventListener('mousedown', onMouseDown, true)
  document.addEventListener('scroll', onScrollCapture, true)
  document.addEventListener('keyup', onKeyUp)
})
onBeforeUnmount(() => {
  document.removeEventListener('mouseup', onMouseUp)
  document.removeEventListener('mousedown', onMouseDown, true)
  document.removeEventListener('scroll', onScrollCapture, true)
  document.removeEventListener('keyup', onKeyUp)
})
</script>

<template>
  <button
    ref="btnRef"
    v-show="visible"
    type="button"
    class="sc-continue-btn"
    :style="{ top: pos.top + 'px', left: pos.left + 'px', background: color }"
    @mousedown.prevent
    @click="onClick"
  >继续讲解</button>
</template>

<style scoped>
.sc-continue-btn{
  position: fixed;
  z-index: 999;
  transform: translateX(-50%);
  padding: 6px 14px;
  border: none;
  border-radius: 8px;
  color: #fff;
  font-size: 13px;
  line-height: 1.4;
  cursor: pointer;
  white-space: nowrap;
  box-shadow: 0 4px 16px rgba(15,23,42,.18);
  user-select: none;
  transition: opacity .12s ease;
}
</style>
