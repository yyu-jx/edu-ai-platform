<script setup>
import { ref } from 'vue'
import AiGeneratedNotice from '@/components/common/AiGeneratedNotice.vue'
import { Sparkles, Upload, Edit3, Download, Eye } from '@lucide/vue'

const step = ref('input')

const generatedQuestions = [
  { id:1, type:'选择题', title:'进程调度算法中，时间片轮转属于？', options:['非抢占式','抢占式','先来先服务','优先级调度'], answer:'B', difficulty:'中等', knowledge:'进程调度' },
  { id:2, type:'简答题', title:'简述虚拟内存的工作原理', answer:'虚拟内存通过页表将虚拟地址映射到物理地址，当访问的页面不在内存时触发缺页中断，从磁盘调入。', difficulty:'中等', knowledge:'虚拟内存' },
  { id:3, type:'选择题', title:'以下哪种页面置换算法性能最优？', options:['FIFO','LRU','OPT','Clock'], answer:'C', difficulty:'简单', knowledge:'页面置换' },
]

function startGenerate() { step.value='generating'; setTimeout(()=>{ step.value='result' },2000) }
</script>

<template>
  <div class="pc">
    <h1 class="pc__title">AI 出题中心</h1>

    <!-- Input Stage -->
    <div v-if="step==='input'" class="pc__card">
      <h2>📝 输入教学信息</h2>
      <div class="pc__form">
        <div class="pc__field"><label>课程名称</label><input placeholder="如：操作系统" class="pc__input"/></div>
        <div class="pc__field"><label>教学章节</label><input placeholder="如：进程管理" class="pc__input"/></div>
        <div class="pc__field"><label>教学目标</label><textarea placeholder="如：掌握进程调度算法并能区分各类调度策略" class="pc__textarea" rows="2"/></div>
        <div class="pc__field"><label>题目数量</label><input type="number" value="5" class="pc__input" style="width:120px"/></div>
      </div>
      <div class="pc__upload">
        <div class="pc__upload-zone">
          <Upload :size="24" color="#94A3B8"/><span>上传教学资料</span><span class="pc__upload-hint">支持 PDF、PPT、Word</span>
        </div>
      </div>
      <button class="pc__btn" @click="startGenerate"><Sparkles :size="16"/> AI 生成试题</button>
    </div>

    <!-- Generating -->
    <div v-if="step==='generating'" class="pc__card" style="text-align:center;padding:60px">
      <div class="pc__gen-anim"><Sparkles :size="40"/></div>
      <h2>AI 正在分析教材并生成试题...</h2>
      <p>正在理解知识点结构，预计需要 15 秒</p>
      <div class="pc__gen-steps">
        <div class="pc__gen-step pc__gen-step--done">📄 上传资料</div>
        <span>→</span><div class="pc__gen-step pc__gen-step--active">🧠 AI理解教材</div>
        <span>→</span><div class="pc__gen-step">📝 生成试题</div>
        <span>→</span><div class="pc__gen-step">✏️ 教师修改</div>
        <span>→</span><div class="pc__gen-step">📢 发布学生</div>
      </div>
    </div>

    <!-- Result -->
    <div v-if="step==='result'" class="pc__card">
      <div class="pc__card-hd"><h2>✨ AI 已生成 {{ generatedQuestions.length }} 道试题</h2><div><button class="pc__btn pc__btn--sm"><Sparkles :size="13"/> 重新生成</button></div></div>
      <div class="pc__qlist">
        <div v-for="q in generatedQuestions" :key="q.id" class="pc__q">
          <div class="pc__q-hd"><span class="pc__q-tag">{{ q.type }}</span><span class="pc__q-diff">{{ q.difficulty }}</span><span class="pc__q-know">{{ q.knowledge }}</span><div class="pc__q-actions"><button class="pc__q-act"><Edit3 :size="13"/> 修改</button><button class="pc__q-act"><Eye :size="13"/> 预览</button></div></div>
          <div class="pc__q-title">{{ q.title }}</div>
          <div v-if="q.options" class="pc__q-opts"><span v-for="(o,i) in q.options" :key="i">{{ ['A','B','C','D'][i] }}. {{ o }}</span></div>
          <div class="pc__q-answer"><strong>答案：</strong>{{ q.answer }}</div>
        </div>
      </div>
      <AiGeneratedNotice/>
      <div class="pc__footer-actions">
        <button class="pc__btn pc__btn--outline"><Download :size="14"/> 保存草稿</button>
        <button class="pc__btn">📢 发布给学生</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.pc{display:flex;flex-direction:column;gap:24px;max-width:900px;margin:0 auto;width:100%;padding-bottom:60px;}
.pc__title{font-size:24px;font-weight:700;color:#1d2129;}
.pc__card{background:#FFFFFF;border-radius:20px;border:1px solid #EEF2F7;padding:28px 32px;}
.pc__card h2{font-size:18px;font-weight:700;color:#1d2129;margin-bottom:20px;}
.pc__card-hd{display:flex;align-items:center;justify-content:space-between;margin-bottom:20px;}
.pc__card-hd h2{font-size:18px;font-weight:700;color:#1d2129;margin:0;}
.pc__form{display:grid;grid-template-columns:1fr 1fr;gap:16px;margin-bottom:20px;}
.pc__field label{display:block;font-size:13px;font-weight:600;color:#64748B;margin-bottom:6px;}
.pc__input{padding:10px 14px;border-radius:10px;border:1px solid #EEF2F7;font-size:14px;outline:none;width:100%;}.pc__input:focus{border-color:#4F7BFF;}
.pc__textarea{padding:10px 14px;border-radius:10px;border:1px solid #EEF2F7;font-size:14px;outline:none;width:100%;resize:vertical;font-family:inherit;}.pc__textarea:focus{border-color:#4F7BFF;}
.pc__upload-zone{display:flex;flex-direction:column;align-items:center;gap:8px;padding:32px;border:2px dashed #EEF2F7;border-radius:16px;cursor:pointer;transition:all 200ms ease;font-size:14px;color:#64748B;margin-bottom:20px;}.pc__upload-zone:hover{border-color:#4F7BFF;background:#F8FAFF;}.pc__upload-hint{font-size:12px;color:#CBD5E1;}
.pc__btn{display:inline-flex;align-items:center;gap:6px;padding:12px 28px;border-radius:14px;font-size:14px;font-weight:600;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;cursor:pointer;transition:all 200ms ease;border:none;}.pc__btn:hover{box-shadow:0 8px 24px rgba(79,123,255,.3);}
.pc__btn--outline{background:#FFFFFF;color:#64748B;border:1px solid #EEF2F7;}.pc__btn--outline:hover{color:#4F7BFF;border-color:#4F7BFF;box-shadow:none;}
.pc__btn--sm{padding:8px 16px;font-size:13px;}
.pc__gen-anim{animation:spin 3s linear infinite;display:inline-block;}@keyframes spin{to{transform:rotate(360deg)}}
.pc__gen-steps{display:flex;align-items:center;justify-content:center;gap:12px;margin-top:24px;font-size:13px;color:#CBD5E1;}.pc__gen-step--done{color:#24C26A;}.pc__gen-step--active{color:#4F7BFF;font-weight:600;}
.pc__qlist{display:flex;flex-direction:column;gap:16px;}
.pc__q{padding:20px 24px;border-radius:16px;background:#F8FAFC;border:1px solid #EEF2F7;}.pc__q-hd{display:flex;align-items:center;gap:8px;margin-bottom:10px;}.pc__q-tag{font-size:11px;padding:3px 8px;border-radius:6px;background:#EEF2FF;color:#4F7BFF;font-weight:600;}.pc__q-diff{font-size:11px;color:#F6A623;}.pc__q-know{font-size:11px;color:#94A3B8;}.pc__q-actions{margin-left:auto;display:flex;gap:6px;}.pc__q-act{display:inline-flex;align-items:center;gap:3px;padding:4px 10px;border-radius:6px;font-size:11px;color:#64748B;cursor:pointer;transition:all 200ms ease;}.pc__q-act:hover{background:#EEF2F7;color:#4F7BFF;}
.pc__q-title{font-size:15px;font-weight:600;color:#1d2129;margin-bottom:8px;}.pc__q-opts{display:flex;flex-direction:column;gap:4px;font-size:13px;color:#64748B;margin-bottom:8px;}
.pc__q-answer{font-size:13px;color:#475569;}.pc__q-answer strong{color:#1d2129;}
.pc__footer-actions{display:flex;gap:12px;justify-content:flex-end;margin-top:20px;padding-top:20px;border-top:1px solid #EEF2F7;}
</style>
