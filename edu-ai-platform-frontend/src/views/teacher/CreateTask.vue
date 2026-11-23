<script setup>
import { ref } from 'vue'
import { Sparkles, CheckCircle, ChevronRight } from '@lucide/vue'

const step = ref(1)
const steps = ['基本信息','AI选题','试卷预览','发布确认']
</script>

<template>
  <div class="ct">
    <!-- Steps -->
    <div class="ct__steps">
      <div v-for="(s,i) in steps" :key="i" class="ct__step" :class="{'ct__step--active':step===i+1,'ct__step--done':step>i+1}">
        <span class="ct__step-num">{{ step>i+1?'✓':i+1 }}</span>
        <span class="ct__step-label">{{ s }}</span>
        <ChevronRight v-if="i<3" :size="14" class="ct__step-arrow"/>
      </div>
    </div>

    <!-- Content -->
    <div class="ct__body">
      <div v-if="step===1" class="ct__form">
        <div class="ct__field"><label>任务标题</label><input class="ct__input" placeholder="如：第三章重积分课后作业"/></div>
        <div class="ct__row">
          <div class="ct__field" style="flex:1"><label>课程</label><select class="ct__input"><option>高等数学A</option></select></div>
          <div class="ct__field" style="flex:1"><label>截止时间</label><input type="datetime-local" class="ct__input"/></div>
        </div>
        <div class="ct__field"><label>任务说明</label><textarea class="ct__input" rows="3" placeholder="输入任务说明..."></textarea></div>
        <div class="ct__row">
          <div class="ct__field" style="flex:1"><label>总分</label><input type="number" class="ct__input" value="100"/></div>
          <div class="ct__field" style="flex:1;display:flex;align-items:flex-end;gap:8px"><label style="margin-bottom:8px"><input type="checkbox"/> 允许补交</label></div>
        </div>
      </div>

      <div v-if="step===2" class="ct__split">
        <div class="ct__split-left"><h4>题库</h4><div class="ct__search-box"><input placeholder="搜索题目..." class="ct__search-in"/></div><div v-for="i in 6" :key="i" class="ct__qbank-item">📝 题目{{ i }}：计算重积分... <span class="ct__qbank-tag">重积分</span></div></div>
        <div class="ct__split-right"><h4>已选题 (0)</h4><p class="ct__empty">从左侧题库选择题目</p><div class="ct__ai-rec"><Sparkles :size="14"/> AI推荐：根据知识点自动推荐题目</div></div>
      </div>

      <div v-if="step===3"><h4>试卷预览</h4><div class="ct__preview"><div v-for="i in 5" :key="i" class="ct__preview-item"><strong>{{ i }}.</strong> 计算二重积分... <span class="ct__preview-score">(20分)</span></div></div></div>

      <div v-if="step===4" class="ct__confirm">
        <CheckCircle :size="48" color="#24C26A"/>
        <h3>确认发布</h3>
        <p>课程：高等数学A · 班级：计科2101、2102 · 人数：82人 · 预计完成率：85%</p>
      </div>
    </div>

    <!-- Actions -->
    <div class="ct__actions">
      <button v-if="step>1" class="ct__btn ct__btn--outline" @click="step--">上一步</button>
      <button v-if="step<4" class="ct__btn ct__btn--primary" @click="step++">下一步</button>
      <button v-if="step===4" class="ct__btn ct__btn--primary" @click="step=1">立即发布</button>
    </div>
  </div>
</template>

<style scoped>
.ct{display:flex;flex-direction:column;gap:24px;max-width:1440px;margin:0 auto;width:100%;}
.ct__steps{display:flex;align-items:center;gap:0;background:#FFFFFF;border-radius:16px;padding:16px 24px;border:1px solid #EEF2F7;}
.ct__step{display:flex;align-items:center;gap:8px;opacity:.4;transition:opacity 200ms ease;}
.ct__step--active,.ct__step--done{opacity:1;}
.ct__step-num{width:28px;height:28px;border-radius:50%;background:#EEF2F7;display:flex;align-items:center;justify-content:center;font-size:12px;font-weight:700;}
.ct__step--active .ct__step-num{background:#4F7BFF;color:#fff;}
.ct__step--done .ct__step-num{background:#24C26A;color:#fff;}
.ct__step-label{font-size:14px;font-weight:600;color:#1d2129;}
.ct__step-arrow{color:#CBD5E1;margin:0 12px;}
.ct__body{background:#FFFFFF;border-radius:20px;border:1px solid #EEF2F7;padding:24px;min-height:400px;}
.ct__field{margin-bottom:16px;}
.ct__field label{display:block;font-size:13px;font-weight:600;color:#64748B;margin-bottom:6px;}
.ct__input{width:100%;padding:10px 14px;border-radius:10px;border:1px solid #EEF2F7;font-size:13px;outline:none;font-family:inherit;}
.ct__input:focus{border-color:#4F7BFF;}
.ct__row{display:flex;gap:16px;}
.ct__split{display:flex;gap:20px;}
.ct__split-left,.ct__split-right{flex:1;}
.ct__split h4{font-size:15px;font-weight:600;margin-bottom:12px;}
.ct__search-box input{width:100%;padding:8px 12px;border-radius:10px;border:1px solid #EEF2F7;font-size:12px;outline:none;margin-bottom:10px;}
.ct__qbank-item{padding:10px 12px;background:#F8FAFC;border-radius:10px;margin-bottom:6px;font-size:13px;cursor:pointer;transition:all 200ms ease;}
.ct__qbank-item:hover{background:#EEF2FF;}
.ct__qbank-tag{font-size:10px;padding:2px 6px;border-radius:10px;background:#EEF2FF;color:#4F7BFF;margin-left:6px;}
.ct__ai-rec{display:flex;align-items:center;gap:6px;padding:10px 14px;background:#EEF2FF;border-radius:10px;font-size:13px;color:#4F7BFF;margin-top:12px;}
.ct__empty{color:#94A3B8;font-size:13px;text-align:center;padding:30px;}
.ct__preview-item{padding:12px;border-bottom:1px solid #F1F5F9;font-size:14px;}
.ct__preview-score{color:#4F7BFF;font-weight:600;}
.ct__confirm{text-align:center;padding:40px;display:flex;flex-direction:column;align-items:center;gap:12px;}
.ct__confirm h3{font-size:20px;font-weight:700;}
.ct__confirm p{color:#64748B;font-size:14px;}
.ct__actions{display:flex;gap:12px;justify-content:flex-end;}
.ct__btn{padding:10px 24px;border-radius:12px;font-size:14px;font-weight:500;cursor:pointer;transition:all 200ms ease;}
.ct__btn--primary{background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;border:none;}
.ct__btn--primary:hover{box-shadow:0 4px 16px rgba(79,123,255,.3);}
.ct__btn--outline{background:#FFFFFF;border:1px solid #EEF2F7;color:#64748B;}
.ct__btn--outline:hover{background:#F8FAFC;}
</style>
