<template>
  <div>
    <!-- 筛选 + 触发统计 -->
    <div class="page-card" style="margin-bottom:16px;">
      <div class="page-title" style="margin-bottom:16px;"><el-icon><TrendCharts /></el-icon> 考勤统计分析</div>
      <div class="filter-bar" style="margin-bottom:0;">
        <el-select v-model="query.courseId" placeholder="选择课程" clearable filterable style="width:200px;">
          <el-option v-for="c in courses" :key="c.id" :label="c.courseName" :value="c.id" />
        </el-select>
        <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" format="YYYY-MM-DD" value-format="YYYY-MM-DD" style="width:260px;" />
        <el-button type="primary" :loading="loading" @click="loadStats">查询统计</el-button>
      </div>
    </div>

    <div style="display:grid;grid-template-columns:1fr 1fr;gap:16px;margin-bottom:16px;">
      <!-- 总体分布饼图 -->
      <div class="page-card">
        <div style="font-weight:600;margin-bottom:12px;color:#374151;">考勤状态总体分布</div>
        <div ref="pieRef" style="height:250px;"></div>
      </div>
      <!-- 班级柱状图 -->
      <div class="page-card">
        <div style="font-weight:600;margin-bottom:12px;color:#374151;">各学生缺勤次数</div>
        <div ref="barRef" style="height:250px;"></div>
      </div>
    </div>

    <!-- 明细表格 -->
    <div class="page-card">
      <div style="font-weight:600;margin-bottom:12px;color:#374151;">统计明细</div>
      <el-table :data="statsData" v-loading="loading" border stripe :header-cell-style="{ background:'#f8fafc', color:'#374151', fontWeight:'600' }">
        <el-table-column type="index" label="#" width="50" align="center" />
        <el-table-column label="学号" prop="student_no" width="110" />
        <el-table-column label="姓名" prop="student_name" width="90" />
        <el-table-column label="班级" prop="class_name" width="120" />
        <el-table-column label="总出勤" prop="present_count" width="80" align="center">
          <template #default="{ row }"><span style="color:#059669;font-weight:600;">{{ row.present_count || 0 }}</span></template>
        </el-table-column>
        <el-table-column label="迟到" prop="late_count" width="80" align="center">
          <template #default="{ row }"><span style="color:#d97706;font-weight:600;">{{ row.late_count || 0 }}</span></template>
        </el-table-column>
        <el-table-column label="早退" prop="early_leave_count" width="80" align="center">
          <template #default="{ row }"><span style="color:#2563eb;font-weight:600;">{{ row.early_leave_count || 0 }}</span></template>
        </el-table-column>
        <el-table-column label="缺勤" prop="absent_count" width="80" align="center">
          <template #default="{ row }"><span style="color:#dc2626;font-weight:600;">{{ row.absent_count || 0 }}</span></template>
        </el-table-column>
        <el-table-column label="总计" prop="total_count" width="80" align="center" />
        <el-table-column label="出勤率" width="100" align="center">
          <template #default="{ row }">
            <el-progress :percentage="calcRate(row)" :stroke-width="8" />
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { attendanceApi, courseApi } from '@/api/index'
import * as echarts from 'echarts'

const loading = ref(false)
const courses = ref([])
const statsData = ref([])
const query = reactive({ courseId: null })
const dateRange = ref([])
const pieRef = ref(), barRef = ref()
let pieChart = null, barChart = null

function calcRate(row) {
  const total = Number(row.total_count || 0)
  if (!total) return 0
  return Math.round((Number(row.present_count || 0) / total) * 100)
}

async function loadStats() {
  loading.value = true
  try {
    const params = { courseId: query.courseId }
    if (dateRange.value?.length) { params.startDate = dateRange.value[0]; params.endDate = dateRange.value[1] }
    const res = await attendanceApi.statsByCourse(params)
    statsData.value = res.data
    await nextTick()
    renderCharts()
  } finally { loading.value = false }
}

function renderCharts() {
  // 饼图
  let p = 0, l = 0, el = 0, a = 0
  statsData.value.forEach(r => {
    p += Number(r.present_count || 0)
    l += Number(r.late_count    || 0)
    el += Number(r.early_leave_count || 0)
    a += Number(r.absent_count  || 0)
  })
  if (!pieChart) pieChart = echarts.init(pieRef.value)
  pieChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0, itemWidth: 12, itemHeight: 12 },
    series: [{
      type: 'pie', radius: ['38%', '68%'], center: ['50%', '42%'],
      data: [
        { value: p, name: '出勤', itemStyle: { color: '#10b981' } },
        { value: l, name: '迟到', itemStyle: { color: '#f59e0b' } },
        { value: el, name: '早退', itemStyle: { color: '#3b6ef8' } },
        { value: a,  name: '缺勤', itemStyle: { color: '#ef4444' } }
      ],
      label: { show: false }
    }]
  })
  // 柱状图（缺勤次数排名，取前10）
  const top10 = [...statsData.value].sort((a,b) => (b.absent_count||0) - (a.absent_count||0)).slice(0, 10)
  if (!barChart) barChart = echarts.init(barRef.value)
  barChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 16, right: 16, bottom: 50, top: 16, containLabel: true },
    xAxis: { type: 'category', data: top10.map(r => r.student_name), axisLabel: { rotate: 30, fontSize: 11 } },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{ type: 'bar', data: top10.map(r => r.absent_count || 0), itemStyle: { color: '#ef4444', borderRadius: [4,4,0,0] } }]
  })
}

onMounted(async () => {
  const res = await courseApi.listAll()
  courses.value = res.data
  loadStats()
})
</script>
