<template>
  <div>
    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card" v-for="s in stats" :key="s.label">
        <div class="stat-icon" :class="s.color"><el-icon><component :is="s.icon" /></el-icon></div>
        <div class="stat-content">
          <div class="stat-value">{{ s.value }}</div>
          <div class="stat-label">{{ s.label }}</div>
        </div>
      </div>
    </div>

    <div style="display:grid;grid-template-columns:1fr 1fr;gap:16px;">
      <!-- 近期考勤状态 -->
      <div class="page-card">
        <div class="page-title" style="margin-bottom:16px;">
          <el-icon><TrendCharts /></el-icon> 考勤状态分布
        </div>
        <div ref="chartRef" style="height:240px;"></div>
      </div>

      <!-- 待处理预警 -->
      <div class="page-card">
        <div class="page-title" style="margin-bottom:16px;">
          <el-icon><Warning /></el-icon> 待处理预警
          <el-tag size="small" type="danger" style="margin-left:8px;">{{ pendingWarnings.length }}</el-tag>
        </div>
        <el-empty v-if="!pendingWarnings.length" description="暂无待处理预警" :image-size="60" />
        <div v-for="w in pendingWarnings" :key="w.id" style="padding:10px 0;border-bottom:1px solid #f3f4f6;display:flex;align-items:center;justify-content:space-between;">
          <div>
            <div style="font-weight:500;font-size:13px;">{{ w.studentName }} <el-tag size="small" type="danger">{{ w.warningType }}</el-tag></div>
            <div style="font-size:12px;color:#6b7280;margin-top:2px;">{{ w.className }} | 累计 {{ w.count }} 次</div>
          </div>
          <el-button size="small" type="primary" plain @click="$router.push('/warnings')">处理</el-button>
        </div>
      </div>
    </div>

    <!-- 快捷入口 -->
    <div class="page-card" style="margin-top:16px;">
      <div class="page-title" style="margin-bottom:16px;"><el-icon><Grid /></el-icon> 快捷入口</div>
      <div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(150px,1fr));gap:12px;">
        <div v-for="q in quickLinks" :key="q.path"
          @click="$router.push(q.path)"
          style="display:flex;flex-direction:column;align-items:center;gap:8px;padding:20px;border-radius:10px;cursor:pointer;transition:all 0.2s;border:2px solid #f3f4f6;"
          onmouseover="this.style.borderColor='#3b6ef8';this.style.background='#eef2ff'"
          onmouseout="this.style.borderColor='#f3f4f6';this.style.background='white'">
          <div :style="`width:44px;height:44px;border-radius:10px;background:${q.bg};display:flex;align-items:center;justify-content:center;color:white;font-size:20px;`">
            <el-icon><component :is="q.icon" /></el-icon>
          </div>
          <span style="font-size:13px;font-weight:500;color:#374151;">{{ q.label }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { studentApi, teacherApi, courseApi, attendanceApi, warningApi } from '@/api/index'
import * as echarts from 'echarts'

const stats = ref([
  { label: '学生总数', value: 0, icon: 'User', color: 'blue' },
  { label: '教师总数', value: 0, icon: 'Avatar', color: 'green' },
  { label: '课程总数', value: 0, icon: 'Reading', color: 'orange' },
  { label: '考勤记录', value: 0, icon: 'Checked', color: 'purple' }
])
const pendingWarnings = ref([])
const chartRef = ref()

const quickLinks = [
  { path: '/students',   label: '学生管理', icon: 'User',       bg: 'linear-gradient(135deg,#3b6ef8,#6c8fff)' },
  { path: '/teachers',   label: '教师管理', icon: 'Avatar',     bg: 'linear-gradient(135deg,#10b981,#34d399)' },
  { path: '/courses',    label: '课程管理', icon: 'Reading',    bg: 'linear-gradient(135deg,#f59e0b,#fbbf24)' },
  { path: '/attendance', label: '考勤记录', icon: 'Checked',    bg: 'linear-gradient(135deg,#8b5cf6,#a78bfa)' },
  { path: '/import',     label: '批量导入', icon: 'Upload',     bg: 'linear-gradient(135deg,#06b6d4,#22d3ee)' },
  { path: '/statistics', label: '统计分析', icon: 'TrendCharts',bg: 'linear-gradient(135deg,#ef4444,#f87171)' },
  { path: '/warnings',   label: '异常预警', icon: 'Warning',    bg: 'linear-gradient(135deg,#f97316,#fb923c)' }
]

onMounted(async () => {
  try {
    const [stuRes, teaRes, courRes, attRes, warnRes] = await Promise.all([
      studentApi.list({ page: 1, size: 1 }),
      teacherApi.list({ page: 1, size: 1 }),
      courseApi.list({ page: 1, size: 1 }),
      attendanceApi.list({ page: 1, size: 1 }),
      warningApi.list({ page: 1, size: 5, status: '待处理' })
    ])
    stats.value[0].value = stuRes.data.total
    stats.value[1].value = teaRes.data.total
    stats.value[2].value = courRes.data.total
    stats.value[3].value = attRes.data.total
    pendingWarnings.value = warnRes.data.records || []
  } catch(e) {}

  // ECharts 考勤状态饼图
  try {
    const statRes = await attendanceApi.statsByCourse({})
    let p = 0, l = 0, el = 0, a = 0
    statRes.data.forEach(s => {
      p += Number(s.present_count || 0)
      l += Number(s.late_count || 0)
      el += Number(s.early_leave_count || 0)
      a += Number(s.absent_count || 0)
    })
    await nextTick()
    const chart = echarts.init(chartRef.value)
    chart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { bottom: 0, itemWidth: 12, itemHeight: 12, textStyle: { fontSize: 12 } },
      series: [{
        type: 'pie',
        radius: ['38%', '68%'],
        center: ['50%', '42%'],
        data: [
          { value: p, name: '出勤', itemStyle: { color: '#10b981' } },
          { value: l, name: '迟到', itemStyle: { color: '#f59e0b' } },
          { value: el, name: '早退', itemStyle: { color: '#3b6ef8' } },
          { value: a, name: '缺勤', itemStyle: { color: '#ef4444' } }
        ],
        label: { show: false },
        emphasis: { itemStyle: { shadowBlur: 10, shadowColor: 'rgba(0,0,0,0.2)' } }
      }]
    })
  } catch(e) {}
})
</script>
