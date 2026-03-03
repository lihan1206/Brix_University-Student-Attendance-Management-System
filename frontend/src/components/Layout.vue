<template>
  <div class="layout-container">
    <!-- 侧边栏 -->
    <div class="layout-sidebar">
      <div class="sidebar-logo">
        <div class="sidebar-logo-icon">
          <el-icon><School /></el-icon>
        </div>
        <div class="sidebar-logo-text">
          考勤管理系统
          <span>高校智能考勤平台</span>
        </div>
      </div>

      <div class="sidebar-menu">
        <div class="sidebar-group-title">主功能</div>
        <div
          v-for="item in menuItems"
          :key="item.path"
          class="sidebar-item"
          :class="{ active: currentPath === item.path }"
          @click="navigate(item.path)"
        >
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </div>
      </div>

      <div class="sidebar-footer">
        <el-dropdown trigger="click" @command="handleDropdown">
          <div class="sidebar-user">
            <div class="user-avatar">{{ avatarChar }}</div>
            <div class="user-info">
              <div class="user-name">{{ authStore.realName }}</div>
              <div class="user-role">{{ roleLabel }}</div>
            </div>
            <el-icon style="color: rgba(255,255,255,0.4); margin-left: auto;"><ArrowDown /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout">
                <el-icon><SwitchButton /></el-icon> 退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>

    <!-- 主内容 -->
    <div class="layout-main">
      <div class="layout-header">
        <div class="header-breadcrumb">
          <el-icon><HomeFilled /></el-icon>
          <span>/</span>
          <span class="current">{{ currentTitle }}</span>
        </div>
        <div style="display:flex;align-items:center;gap:8px;color:var(--text-secondary);font-size:12px;">
          <el-icon><Clock /></el-icon>
          {{ currentTime }}
        </div>
      </div>
      <div class="layout-content">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/store/auth'
import { ElMessageBox, ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const currentTime = ref(dayjs().format('YYYY-MM-DD HH:mm:ss'))
let timer = null

onMounted(() => {
  timer = setInterval(() => {
    currentTime.value = dayjs().format('YYYY-MM-DD HH:mm:ss')
  }, 1000)
})
onUnmounted(() => clearInterval(timer))

const allMenuItems = [
  { path: '/dashboard',     label: '工作台',   icon: 'DataLine',    roles: ['ADMIN', 'TEACHER', 'STUDENT'] },
  { path: '/students',      label: '学生管理',  icon: 'User',        roles: ['ADMIN'] },
  { path: '/teachers',      label: '教师管理',  icon: 'Avatar',      roles: ['ADMIN'] },
  { path: '/courses',       label: '课程管理',  icon: 'Reading',     roles: ['ADMIN', 'TEACHER'] },
  { path: '/attendance',    label: '考勤记录',  icon: 'Checked',     roles: ['ADMIN', 'TEACHER'] },
  { path: '/my-attendance', label: '我的考勤',  icon: 'Checked',     roles: ['STUDENT'] },
  { path: '/import',        label: '批量导入',  icon: 'Upload',      roles: ['ADMIN', 'TEACHER'] },
  { path: '/statistics',    label: '统计分析',  icon: 'TrendCharts', roles: ['ADMIN', 'TEACHER', 'STUDENT'] },
  { path: '/warnings',      label: '异常预警',  icon: 'Warning',     roles: ['ADMIN'] }
]

const menuItems = computed(() =>
  allMenuItems.filter(item => item.roles.includes(authStore.role))
)

const currentPath = computed(() => route.path)
const currentTitle = computed(() => {
  const all = [...allMenuItems]
  return all.find(i => i.path === currentPath.value)?.label || '工作台'
})
const avatarChar = computed(() => authStore.realName?.charAt(0) || 'U')
const roleLabel = computed(() => ({ ADMIN: '系统管理员', TEACHER: '教师', STUDENT: '学生' }[authStore.role] || authStore.role))

function navigate(path) {
  router.push(path)
}

async function handleDropdown(cmd) {
  if (cmd === 'logout') {
    await ElMessageBox.confirm('确定要退出登录吗？', '退出确认', {
      confirmButtonText: '确定退出',
      cancelButtonText: '取消',
      type: 'warning'
    })
    authStore.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  }
}
</script>
