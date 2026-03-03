<template>
  <div class="forbidden-page">
    <div class="forbidden-card">
      <div class="forbidden-icon">🔒</div>
      <h1>403</h1>
      <p class="forbidden-title">无权访问</p>
      <p class="forbidden-desc">您的账号（{{ roleLabel }}）没有访问该页面的权限，请联系管理员。</p>
      <el-button type="primary" @click="goBack" style="margin-top:24px;min-width:140px;">返回主页</el-button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/store/auth'

const router = useRouter()
const authStore = useAuthStore()
const roleLabel = computed(() => ({ ADMIN: '系统管理员', TEACHER: '教师', STUDENT: '学生' }[authStore.role] || authStore.role))

function goBack() {
  router.push('/dashboard')
}
</script>

<style scoped>
.forbidden-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-page, #f0f2f7);
}
.forbidden-card {
  text-align: center;
  background: white;
  border-radius: 16px;
  padding: 60px 48px;
  box-shadow: 0 8px 32px rgba(0,0,0,0.1);
  max-width: 420px;
}
.forbidden-icon { font-size: 64px; margin-bottom: 12px; }
.forbidden-card h1 { font-size: 72px; font-weight: 800; color: #ef4444; margin: 0; line-height: 1; }
.forbidden-title { font-size: 20px; font-weight: 600; color: #1f2937; margin: 12px 0 8px; }
.forbidden-desc { font-size: 14px; color: #6b7280; line-height: 1.6; }
</style>
