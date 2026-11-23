<script setup>
import { ref } from 'vue'
import { Search, SlidersHorizontal, Plus } from '@lucide/vue'
import { filterOptions, sortOptions } from '../../../mock/courses'

const activeFilter = ref('全部')
const activeSort = ref('掌握率')
</script>

<template>
  <div class="csb">
    <div class="csb__search">
      <Search :size="18" class="csb__search-icon" />
      <input type="text" placeholder="搜索课程..." class="csb__input" />
    </div>
    <div class="csb__filters">
      <button
        v-for="f in filterOptions" :key="f"
        class="csb__filter" :class="{ 'csb__filter--active': activeFilter === f }"
        @click="activeFilter = f"
      >{{ f }}</button>
    </div>
    <div class="csb__sort">
      <SlidersHorizontal :size="16" />
      <select v-model="activeSort" class="csb__select">
        <option v-for="s in sortOptions" :key="s" :value="s">{{ s }}</option>
      </select>
    </div>
    <button class="csb__add-btn" @click="$emit('add')">
      <Plus :size="16" /> 添加课程
    </button>
  </div>
</template>

<style scoped>
.csb{display:flex;align-items:center;gap:16px;flex-wrap:wrap;}
.csb__search{display:flex;align-items:center;gap:10px;height:52px;width:420px;padding:0 18px;border-radius:16px;background:#FFFFFF;border:1px solid #EEF2F7;transition:border-color 200ms ease;}
.csb__search:focus-within{border-color:#4F7BFF;box-shadow:0 0 0 3px rgba(79,123,255,0.08);}
.csb__search-icon{color:#94A3B8;flex-shrink:0;}
.csb__input{flex:1;border:none;background:none;font-size:14px;color:#1d2129;outline:none;}
.csb__input::placeholder{color:#94A3B8;}
.csb__filters{display:flex;gap:8px;}
.csb__filter{padding:8px 18px;border-radius:20px;font-size:13px;font-weight:500;color:#64748B;background:#FFFFFF;border:1px solid #EEF2F7;cursor:pointer;transition:all 200ms ease;}
.csb__filter:hover{background:#EEF2FF;color:#4F7BFF;}
.csb__filter--active{background:#4F7BFF;color:#FFFFFF;border-color:#4F7BFF;}
.csb__sort{display:flex;align-items:center;gap:8px;color:#64748B;}
.csb__select{font-size:13px;color:#64748B;border:none;background:none;cursor:pointer;outline:none;}
.csb__add-btn{display:inline-flex;align-items:center;gap:6px;padding:10px 20px;border-radius:14px;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;font-size:13px;font-weight:600;cursor:pointer;transition:all 200ms ease;flex-shrink:0;}
.csb__add-btn:hover{box-shadow:0 4px 16px rgba(79,123,255,0.3);transform:translateY(-1px);}
</style>
