<script setup>
import AiGeneratedNotice from '@/components/common/AiGeneratedNotice.vue'
import { Target, TrendingUp, Users, AlertTriangle, Sparkles, ChevronRight, ArrowUp, ArrowDown } from '@lucide/vue'

const knowledgePoints = [
  { name:'极限与连续', mastery:88, trend:'up', weakStudents:2 },
  { name:'导数与微分', mastery:76, trend:'up', weakStudents:5 },
  { name:'积分学基础', mastery:70, trend:'down', weakStudents:8 },
  { name:'重积分', mastery:52, trend:'down', weakStudents:18 },
  { name:'曲线积分', mastery:65, trend:'up', weakStudents:10 },
  { name:'无穷级数', mastery:58, trend:'down', weakStudents:14 },
  { name:'微分方程', mastery:72, trend:'up', weakStudents:6 },
  { name:'矩阵运算', mastery:85, trend:'up', weakStudents:3 },
]

const classComparison = [
  { name:'计科2101班', students:42, mastery:74, submit:91, risk:3, trend:'up' },
  { name:'计科2102班', students:38, mastery:62, submit:78, risk:8, trend:'down' },
  { name:'软工2101班', students:40, mastery:80, submit:93, risk:1, trend:'up' },
  { name:'软工2102班', students:36, mastery:68, submit:82, risk:5, trend:'down' },
  { name:'计科2103班', students:45, mastery:77, submit:89, risk:2, trend:'up' },
]

const riskStudents = [
  { name:'张明', class:'计科2101班', mastery:48, trend:'down', issue:'重积分连续3次不及格', suggestion:'建议一对一辅导重点讲解雅可比行列式' },
  { name:'李华', class:'计科2102班', mastery:52, trend:'down', issue:'提交率持续下降', suggestion:'建议联系学生了解学习困难' },
  { name:'赵强', class:'计科2102班', mastery:42, trend:'down', issue:'课堂互动几乎为零', suggestion:'建议安排课后答疑时间' },
  { name:'陈伟', class:'软工2102班', mastery:56, trend:'down', issue:'积分计算频繁出错', suggestion:'建议额外布置基础练习' },
]

const aiInsights = [
  { title:'重积分知识点需重点强化', detail:'全年级掌握率仅52%，其中计科2102班尤为薄弱（38%），建议增加2课时专题训练。', action:'查看详细分析', color:'#FF5C6C' },
  { title:'计科2102班整体下滑需关注', detail:'近3周提交率从85%降至78%，掌握率同步下降6个百分点。AI检测到该班重积分讨论区活跃度归零。', action:'查看班级报告', color:'#F6A623' },
  { title:'推荐优秀教学案例', detail:'软工2101班导数模块掌握率达92%，该班采用的"案例驱动+可视化演示"教学法可推广至其他班级。', action:'查看案例详情', color:'#24C26A' },
]
</script>

<template>
  <div class="la">
    <!-- Stats -->
    <div class="la__stats">
      <div class="la__stat"><span class="la__stat-icon" style="background:#4F7BFF14;color:#4F7BFF"><Target :size="20"/></span><div class="la__stat-body"><div class="la__stat-val">72<span class="la__suf">%</span></div><div class="la__stat-label">年级平均掌握率</div><div class="la__stat-trend up"><ArrowUp :size="10"/> 较上月 +3%</div></div></div>
      <div class="la__stat"><span class="la__stat-icon" style="background:#24C26A14;color:#24C26A"><TrendingUp :size="20"/></span><div class="la__stat-body"><div class="la__stat-val">86<span class="la__suf">%</span></div><div class="la__stat-label">作业提交率</div><div class="la__stat-trend up"><ArrowUp :size="10"/> 较上周 +2%</div></div></div>
      <div class="la__stat"><span class="la__stat-icon" style="background:#F6A62314;color:#F6A623"><Users :size="20"/></span><div class="la__stat-body"><div class="la__stat-val">19<span class="la__suf">人</span></div><div class="la__stat-label">需关注学生</div><div class="la__stat-trend down"><ArrowDown :size="10"/> 较上月 -4人</div></div></div>
      <div class="la__stat"><span class="la__stat-icon" style="background:#FF5C6C14;color:#FF5C6C"><AlertTriangle :size="20"/></span><div class="la__stat-body"><div class="la__stat-val">3<span class="la__suf">个</span></div><div class="la__stat-label">薄弱知识点</div><div class="la__stat-sub">重积分、曲线积分、无穷级数</div></div></div>
    </div>

    <!-- 2-Column Grid -->
    <div class="la__grid">
      <!-- Left: Knowledge Map -->
      <div class="la__card">
        <div class="la__card-hd"><h2><Target :size="18" color="#4F7BFF"/> 知识点掌握度</h2></div>
        <div class="la__kbars">
          <div v-for="kp in knowledgePoints" :key="kp.name" class="la__kbar">
            <div class="la__kbar-info"><span class="la__kbar-name">{{ kp.name }}</span><span class="la__kbar-weak" v-if="kp.weakStudents>5">{{ kp.weakStudents }}人薄弱</span></div>
            <div class="la__kbar-track"><div class="la__kbar-fill" :class="kp.mastery>=80?'good':kp.mastery>=60?'warn':'bad'" :style="{width:kp.mastery+'%'}"/></div>
            <span class="la__kbar-val" :class="kp.mastery>=80?'good':kp.mastery>=60?'warn':'bad'">{{ kp.mastery }}%</span>
            <span class="la__kbar-trend">{{ kp.trend==='up'?'↑':'↓' }}</span>
          </div>
        </div>
      </div>

      <!-- Right: AI Insights -->
      <div class="la__card">
        <div class="la__card-hd"><h2><Sparkles :size="18" color="#4F7BFF"/> AI 学情洞察</h2><span class="la__card-badge">AI驱动</span></div>
        <div class="la__insights">
          <div v-for="ai in aiInsights" :key="ai.title" class="la__insight">
            <div class="la__insight-bar" :style="{background:ai.color}"/>
            <div class="la__insight-body">
              <h4>{{ ai.title }}</h4>
              <p>{{ ai.detail }}</p>
              <button class="la__insight-btn">{{ ai.action }} <ChevronRight :size="12"/></button>
            </div>
          </div>
          <AiGeneratedNotice/>
        </div>
      </div>
    </div>

    <!-- Class Comparison -->
    <div class="la__card">
      <div class="la__card-hd"><h2><Users :size="18" color="#6D5EF9"/> 班级对比</h2></div>
      <table class="la__table">
        <thead><tr><th>班级</th><th>人数</th><th>掌握率</th><th>提交率</th><th>风险学生</th><th>趋势</th><th>详情</th></tr></thead>
        <tbody>
          <tr v-for="c in classComparison" :key="c.name" :class="{'la__row--warn':c.risk>=5}">
            <td class="la__td-name">{{ c.name }}</td>
            <td>{{ c.students }}人</td>
            <td><span :style="{color:c.mastery>=75?'#24C26A':c.mastery>=60?'#F6A623':'#FF5C6C',fontWeight:700}">{{ c.mastery }}%</span></td>
            <td>{{ c.submit }}%</td>
            <td><span class="la__risk" v-if="c.risk>0" :class="{'la__risk--high':c.risk>=5}">{{ c.risk }}人</span><span v-else class="la__no-risk">无</span></td>
            <td><span :style="{color:c.trend==='up'?'#24C26A':'#FF5C6C'}">{{ c.trend==='up'?'↑ 上升':'↓ 下降' }}</span></td>
            <td><button class="la__detail-btn">查看 <ChevronRight :size="12"/></button></td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- Risk Alert -->
    <div class="la__card">
      <div class="la__card-hd"><h2><AlertTriangle :size="18" color="#FF5C6C"/> 学生风险预警</h2><span class="la__card-badge" style="background:#FFF0F2;color:#FF5C6C">需关注</span></div>
      <div class="la__risks">
        <div v-for="s in riskStudents" :key="s.name" class="la__risk-card">
          <span class="la__risk-avatar">{{ s.name.charAt(0) }}</span>
          <div class="la__risk-body">
            <div class="la__risk-top"><strong>{{ s.name }}</strong><span class="la__risk-class">{{ s.class }}</span><span class="la__risk-score" :class="s.mastery<50?'bad':'warn'">掌握率 {{ s.mastery }}%</span></div>
            <div class="la__risk-issue">⚠ {{ s.issue }}</div>
            <div class="la__risk-sug"><Sparkles :size="11" color="#4F7BFF"/> {{ s.suggestion }}</div>
          </div>
          <button class="la__risk-btn">联系学生</button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.la{display:flex;flex-direction:column;gap:20px;max-width:1440px;margin:0 auto;width:100%;padding-bottom:60px;}

.la__stats{display:grid;grid-template-columns:repeat(4,1fr);gap:16px;}
.la__stat{display:flex;align-items:flex-start;gap:14px;padding:18px 20px;height:110px;background:#FFFFFF;border-radius:24px;border:1px solid #EEF2F7;box-shadow:0 8px 30px rgba(15,23,42,.05);transition:all 250ms ease;}
.la__stat:hover{transform:translateY(-4px);box-shadow:0 16px 40px rgba(15,23,42,.1);}
.la__stat-icon{width:44px;height:44px;border-radius:14px;display:flex;align-items:center;justify-content:center;flex-shrink:0;}
.la__stat-val{font-size:32px;font-weight:700;color:#1d2129;line-height:1;margin-bottom:2px;}
.la__suf{font-size:15px;font-weight:500;color:#94A3B8;}
.la__stat-label{font-size:14px;color:#64748B;}
.la__stat-trend{font-size:12px;font-weight:600;display:flex;align-items:center;gap:2px;margin-top:2px;}
.la__stat-trend.up{color:#24C26A;}.la__stat-trend.down{color:#FF5C6C;}
.la__stat-sub{font-size:11px;color:#94A3B8;margin-top:2px;}

.la__grid{display:grid;grid-template-columns:1fr 1fr;gap:20px;}

.la__card{background:#FFFFFF;border-radius:24px;border:1px solid #EEF2F7;box-shadow:0 8px 30px rgba(15,23,42,.05);padding:24px;}
.la__card-hd{display:flex;align-items:center;justify-content:space-between;margin-bottom:20px;}
.la__card-hd h2{display:flex;align-items:center;gap:8px;font-size:18px;font-weight:700;color:#1d2129;}
.la__card-badge{font-size:11px;font-weight:600;padding:3px 10px;border-radius:20px;background:#EEF2FF;color:#4F7BFF;}

/* Knowledge Bars */
.la__kbars{display:flex;flex-direction:column;gap:12px;}
.la__kbar{display:flex;align-items:center;gap:10px;}
.la__kbar-info{width:90px;flex-shrink:0;display:flex;flex-direction:column;gap:1px;}
.la__kbar-name{font-size:13px;font-weight:600;color:#1d2129;}
.la__kbar-weak{font-size:10px;color:#FF5C6C;}
.la__kbar-track{flex:1;height:10px;background:#EEF2F7;border-radius:5px;overflow:hidden;}
.la__kbar-fill{height:100%;border-radius:5px;transition:width 1s ease;}
.la__kbar-fill.good{background:linear-gradient(90deg,#24C26A,#34D399);}
.la__kbar-fill.warn{background:linear-gradient(90deg,#F6A623,#FBBF24);}
.la__kbar-fill.bad{background:linear-gradient(90deg,#FF5C6C,#FF8A80);}
.la__kbar-val{font-size:13px;font-weight:700;width:34px;text-align:right;}
.la__kbar-val.good{color:#24C26A;}.la__kbar-val.warn{color:#F6A623;}.la__kbar-val.bad{color:#FF5C6C;}
.la__kbar-trend{font-size:12px;width:14px;text-align:center;}

/* Insights */
.la__insights{display:flex;flex-direction:column;gap:14px;}
.la__insight{display:flex;gap:12px;padding:16px;background:#F8FAFC;border-radius:14px;transition:all 200ms ease;}
.la__insight:hover{background:#F0F4FA;}
.la__insight-bar{width:3px;border-radius:3px;flex-shrink:0;}
.la__insight-body{flex:1;}
.la__insight-body h4{font-size:14px;font-weight:600;color:#1d2129;margin-bottom:4px;}
.la__insight-body p{font-size:13px;color:#64748B;line-height:1.5;margin-bottom:6px;}
.la__insight-btn{display:inline-flex;align-items:center;gap:4px;font-size:12px;font-weight:500;color:#4F7BFF;cursor:pointer;transition:gap 200ms ease;}
.la__insight-btn:hover{gap:8px;}

/* Table */
.la__table{width:100%;border-collapse:collapse;font-size:13px;}
.la__table th{text-align:left;padding:10px 12px;font-size:12px;font-weight:600;color:#94A3B8;border-bottom:2px solid #EEF2F7;}
.la__table td{padding:14px 12px;border-bottom:1px solid #F1F5F9;color:#475569;}
.la__table tbody tr:hover{background:#F8FAFC;}
.la__td-name{font-weight:600;color:#1d2129;}
.la__risk{font-size:12px;font-weight:600;padding:3px 8px;border-radius:8px;background:#FFF8ED;color:#F6A623;}
.la__risk--high{background:#FFF0F2;color:#FF5C6C;}
.la__no-risk{color:#24C26A;}
.la__detail-btn{display:inline-flex;align-items:center;gap:3px;font-size:12px;color:#4F7BFF;cursor:pointer;transition:all 150ms ease;}
.la__detail-btn:hover{text-decoration:underline;}

/* Risk Students */
.la__risks{display:flex;flex-direction:column;gap:12px;}
.la__risk-card{display:flex;align-items:flex-start;gap:14px;padding:18px;background:#F8FAFC;border-radius:14px;border:1px solid #EEF2F7;transition:all 200ms ease;}
.la__risk-card:hover{border-color:#FF5C6C;box-shadow:0 4px 12px rgba(255,92,108,.08);}
.la__risk-avatar{width:40px;height:40px;border-radius:50%;background:linear-gradient(135deg,#FF5C6C,#FF8A80);color:#fff;display:flex;align-items:center;justify-content:center;font-size:15px;font-weight:700;flex-shrink:0;}
.la__risk-body{flex:1;}
.la__risk-top{display:flex;align-items:center;gap:10px;margin-bottom:4px;}
.la__risk-top strong{font-size:14px;color:#1d2129;}
.la__risk-class{font-size:12px;color:#94A3B8;}
.la__risk-score{font-size:11px;font-weight:700;padding:2px 8px;border-radius:8px;}
.la__risk-score.warn{background:#FFF8ED;color:#F6A623;}
.la__risk-score.bad{background:#FFF0F2;color:#FF5C6C;}
.la__risk-issue{font-size:12px;color:#64748B;margin-bottom:4px;}
.la__risk-sug{font-size:12px;color:#4F7BFF;display:flex;align-items:center;gap:4px;}
.la__risk-btn{font-size:12px;font-weight:500;padding:8px 16px;border-radius:10px;background:#FFFFFF;border:1px solid #EEF2F7;color:#64748B;cursor:pointer;transition:all 200ms ease;flex-shrink:0;margin-top:4px;}
.la__risk-btn:hover{background:#EEF2FF;color:#4F7BFF;border-color:#4F7BFF;}
@media(max-width:1200px){.la__stats{grid-template-columns:repeat(2,1fr)}.la__grid{grid-template-columns:1fr}}
</style>
