<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { get, post } from '@/api/request'
import { useAuthStore } from '@/stores/auth'
import { X, BookOpen, Plus } from '@lucide/vue'

const router = useRouter()
const authStore = useAuthStore()

const loading = ref(false)
const courses = ref([])
const stats = ref({ courseTotal: 0, studentTotal: 0, avgProgressTotal: 0 })

const showAddModal = ref(false)
const newCourse = ref({ name: '', description: '', credit: 3 })
const adding = ref(false)
const addMsg = ref('')

const STATUS_TEXT = { opening: '开课中', archived: '已结课' }

async function load() {
  loading.value = true
  try {
    const uid = authStore.userId ?? 1
    const [list, stat] = await Promise.all([
      get('/course/list', { userId: uid }),
      get('/course/info', { teacherId: uid }),
    ])
    courses.value = Array.isArray(list) ? list : []
    const s = stat || {}
    stats.value = {
      courseTotal: s.courseTotal ?? courses.value.length,
      studentTotal: s.studentTotal ?? 0,
      avgProgressTotal: Math.round(s.avgProgressTotal ?? 0),
    }
  } catch (e) {
    console.error('[MyCourses] 加载失败:', e)
  } finally {
    loading.value = false
  }
}

async function addCourse() {
  if (!newCourse.value.name.trim()) { addMsg.value = '请填写课程名称'; return }
  adding.value = true
  addMsg.value = ''
  try {
    await post('/course', {
      name: newCourse.value.name.trim(),
      description: newCourse.value.description.trim(),
      credit: Number(newCourse.value.credit) || 3,
      teacherId: authStore.userId ?? 1,
    })
    showAddModal.value = false
    newCourse.value = { name: '', description: '', credit: 3 }
    load()
  } catch (e) {
    addMsg.value = e.message || '添加失败'
  } finally {
    adding.value = false
  }
}

onMounted(load)
</script>

<template>
  <div class="mc">
    <div class="mc__hd">
      <div>
        <h2>我的课程</h2>
        <p class="mc__sub">管理你的授课课程，查看课程信息与学情统计</p>
      </div>
      <button class="mc__add" @click="showAddModal = true"><Plus :size="15"/> 添加课程</button>
    </div>

    <div class="mc__stats">
      <div class="mc__stat"><span class="mc__stat-val">{{ stats.courseTotal }}<small>门</small></span><span class="mc__stat-lbl">课程总数</span></div>
      <div class="mc__stat"><span class="mc__stat-val">{{ courses.filter(c => c.status === 'opening').length }}<small>门</small></span><span class="mc__stat-lbl">授课中</span></div>
      <div class="mc__stat"><span class="mc__stat-val">{{ stats.studentTotal }}<small>人</small></span><span class="mc__stat-lbl">在读学生</span></div>
      <div class="mc__stat"><span class="mc__stat-val">{{ stats.avgProgressTotal }}<small>%</small></span><span class="mc__stat-lbl">平均进度</span></div>
    </div>

    <div v-if="loading" class="mc__state">加载中…</div>
    <div v-else-if="!courses.length" class="mc__state">暂无课程，点击右上角添加</div>
    <div v-else class="mc__grid">
      <div v-for="c in courses" :key="c.id" class="mc__course" @click="router.push('/teacher/course/' + c.id)">
        <div class="mc__course-top">
          <span class="mc__course-icon"><BookOpen :size="18"/></span>
          <strong>{{ c.name }}</strong>
        </div>
        <p class="mc__course-desc">{{ c.description || '暂无简介' }}</p>
        <div class="mc__course-meta">
          <span class="mc__course-tag">{{ STATUS_TEXT[c.status] || c.status }}</span>
          <span>{{ c.credit }} 学分</span>
          <span>{{ c.teacherName || '讲师' }}</span>
        </div>
      </div>
    </div>

    <Transition name="modal">
      <div v-if="showAddModal" class="modal-overlay" @click.self="showAddModal = false">
        <div class="modal">
          <div class="modal__hd"><h2>添加课程</h2><button @click="showAddModal = false"><X :size="18"/></button></div>
          <div class="modal__body">
            <div class="modal__field"><label>课程名称</label>
              <input v-model="newCourse.name" placeholder="如：操作系统" class="modal__input"/>
            </div>
            <div class="modal__field"><label>课程简介</label>
              <textarea v-model="newCourse.description" rows="3" placeholder="课程简介" class="modal__input"/>
            </div>
            <div class="modal__field"><label>学分</label>
              <input v-model.number="newCourse.credit" type="number" min="1" max="10" class="modal__input"/>
            </div>
            <p v-if="addMsg" class="modal__msg">{{ addMsg }}</p>
          </div>
          <div class="modal__ft">
            <button class="modal__btn modal__btn--cancel" @click="showAddModal = false">取消</button>
            <button class="modal__btn modal__btn--primary" :disabled="adding || !newCourse.name.trim()" @click="addCourse">{{ adding ? '添加中…' : '确认添加' }}</button>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<style scoped>
.mc{display:flex;flex-direction:column;gap:16px;max-width:1440px;margin:0 auto;width:100%;padding:16px 24px 40px;height:100%;overflow-y:auto;}
.mc__hd{display:flex;align-items:flex-start;justify-content:space-between;}
.mc__hd h2{font-size:18px;font-weight:700;color:#1d2129;}
.mc__sub{font-size:11px;color:#94a3b8;margin-top:2px;}
.mc__add{display:inline-flex;align-items:center;gap:5px;padding:8px 16px;border-radius:10px;font-size:12px;font-weight:600;color:#fff;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);border:none;cursor:pointer;}
.mc__stats{display:grid;grid-template-columns:repeat(4,1fr);gap:12px;}
.mc__stat{text-align:center;padding:16px;background:#fff;border-radius:16px;border:1px solid #eef2f7;}
.mc__stat-val{font-size:26px;font-weight:700;color:#1d2129;line-height:1.1;display:block;}
.mc__stat-val small{font-size:14px;font-weight:500;color:#94a3b8;}
.mc__stat-lbl{font-size:12px;color:#64748b;margin-top:4px;display:block;}
.mc__state{display:flex;align-items:center;justify-content:center;height:200px;color:#94a3b8;font-size:14px;}
.mc__grid{display:grid;grid-template-columns:repeat(3,1fr);gap:14px;}
.mc__course{background:#fff;border:1px solid #eef2f7;border-radius:16px;padding:18px 20px;cursor:pointer;transition:all .2s ease;}
.mc__course:hover{transform:translateY(-3px);box-shadow:0 10px 30px rgba(15,23,42,.08);border-color:#c7d6ff;}
.mc__course-top{display:flex;align-items:center;gap:10px;}
.mc__course-icon{width:36px;height:36px;border-radius:10px;background:#EEF2FF;color:#4F7BFF;display:flex;align-items:center;justify-content:center;flex-shrink:0;}
.mc__course-top strong{font-size:15px;font-weight:700;color:#1d2129;}
.mc__course-desc{font-size:12px;color:#64748b;margin:10px 0;min-height:34px;}
.mc__course-meta{display:flex;align-items:center;gap:10px;font-size:11px;color:#94a3b8;}
.mc__course-tag{background:#EAFBF1;color:#16A34A;padding:2px 8px;border-radius:20px;font-weight:600;}
.modal-overlay{position:fixed;inset:0;background:rgba(15,23,42,.3);backdrop-filter:blur(8px);z-index:500;display:flex;align-items:center;justify-content:center;}
.modal{background:#fff;border-radius:24px;padding:28px 32px;width:480px;max-width:90vw;box-shadow:0 24px 80px rgba(15,23,42,.15);}
.modal__hd{display:flex;align-items:center;justify-content:space-between;margin-bottom:24px;}
.modal__hd h2{font-size:20px;font-weight:700;color:#1d2129;}.modal__hd button{color:#94a3b8;cursor:pointer;padding:4px;border-radius:8px;}
.modal__body{display:flex;flex-direction:column;gap:14px;margin-bottom:24px;}
.modal__field label{display:block;font-size:13px;font-weight:600;color:#64748b;margin-bottom:6px;}
.modal__input{width:100%;padding:10px 14px;border-radius:10px;border:1px solid #eef2f7;font-size:14px;outline:none;box-sizing:border-box;}
.modal__msg{font-size:12px;color:#FF5C6C;margin:0;}
.modal__ft{display:flex;gap:10px;justify-content:flex-end;}
.modal__btn{padding:10px 24px;border-radius:12px;font-size:14px;font-weight:600;cursor:pointer;border:none;}
.modal__btn--cancel{background:#f1f5f9;color:#64748b;}.modal__btn--primary{background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;}
.modal-enter-active{transition:all .25s ease-out;}.modal-leave-active{transition:all .2s ease-in;}
</style>
