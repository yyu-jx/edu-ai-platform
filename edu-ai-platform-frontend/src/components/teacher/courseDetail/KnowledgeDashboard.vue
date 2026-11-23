<script setup>

defineProps({
  items: { type: Array, default: () => [] },
  suggestions: { type: Array, default: () => [] }
})

function barColor(v) {
  if (v >= 80) return 'linear-gradient(90deg,#24C26A,#34D399)'
  if (v >= 60) return 'linear-gradient(90deg,#F6A623,#FBBF24)'
  return 'linear-gradient(90deg,#FF5C6C,#FF8A80)'
}
</script>

<template>
  <div class="kd">
    <div class="kd__left">
      <h3 class="kd__title">知识掌握热力图</h3>
      <div class="kd__bars">
        <div v-for="item in items" :key="item.name" class="kd__bar-row">
          <span class="kd__bar-label">{{ item.name }}</span>
          <div class="kd__bar-track">
            <div class="kd__bar-fill" :style="{width:item.mastery+'%',background:barColor(item.mastery)}" />
          </div>
          <span class="kd__bar-val" :style="{color:item.mastery>=80?'#24C26A':item.mastery>=60?'#F6A623':'#FF5C6C'}">{{ item.mastery }}%</span>
        </div>
      </div>
    </div>
    <div class="kd__right">
      <h3 class="kd__title">本周教学建议</h3>
      <div class="kd__suggestions">
        <div v-for="(sg, i) in suggestions" :key="sg.id" class="kd__sg" :style="{animationDelay:(i*100)+'ms'}">
          <span class="kd__sg-num">{{ i + 1 }}</span>
          <span class="kd__sg-text">{{ sg.text }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.kd{display:grid;grid-template-columns:1fr 1fr;gap:24px;}
.kd__left,.kd__right{background:#FFFFFF;border-radius:24px;border:1px solid #EEF2F7;box-shadow:0 8px 32px rgba(15,23,42,.05);padding:24px;min-height:300px;}
.kd__title{font-size:18px;font-weight:700;color:#1d2129;margin-bottom:20px;}
.kd__bars{display:flex;flex-direction:column;gap:14px;}
.kd__bar-row{display:flex;align-items:center;gap:12px;}
.kd__bar-label{font-size:13px;color:#475569;width:80px;flex-shrink:0;}
.kd__bar-track{flex:1;height:10px;background:#EEF2F7;border-radius:5px;overflow:hidden;}
.kd__bar-fill{height:100%;border-radius:5px;transition:width 1s cubic-bezier(0.23,1,0.32,1);}
.kd__bar-val{font-size:13px;font-weight:700;width:36px;text-align:right;}
.kd__suggestions{display:flex;flex-direction:column;gap:16px;}
.kd__sg{display:flex;align-items:flex-start;gap:12px;animation:fadeIn 400ms ease-out both;}
@keyframes fadeIn{from{opacity:0;transform:translateX(8px)}to{opacity:1;transform:translateX(0)}}
.kd__sg-num{width:28px;height:28px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;font-size:13px;font-weight:700;flex-shrink:0;}
.kd__sg-text{font-size:14px;color:#475569;line-height:1.5;padding-top:4px;}
@media(max-width:900px){.kd{grid-template-columns:1fr}}
</style>
