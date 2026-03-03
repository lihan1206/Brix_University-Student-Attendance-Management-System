<template>
  <div>
    <!-- 学生信息卡片 -->
    <div v-if="student" class="page-card" style="margin-bottom:16px;">
      <div class="page-header">
        <div class="page-title"><el-icon><User /></el-icon> 我的考勤记录</div>
        <div>
          <el-tag type="info" style="margin-right:8px;">{{ student.className }}</el-tag>
          <el-tag>{{ student.name }} ({{ student.studentNo }})</el-tag>
        </div>
      </div>

      <!-- 筛选栏 -->
      <div class="filter-bar" style="margin-bottom:16px;">
        <el-select v-model="query.status" placeholder="考勤状态" clearable style="width:140px;" @change="loadData">
          <el-option label="出勤" value="出勤" />
          <el-option label="迟到" value="迟到" />
          <el-option label="早退" value="早退" />
          <el-option label="缺勤" value="缺勤" />
        </el-select>
        <el-date-picker v-model="query.startDate" type="date" placeholder="开始日期"
          value-format="YYYY-MM-DD" style="width:160px;" @change="loadData" />
        <el-date-picker v-model="query.endDate" type="date" placeholder="结束日期"
          value-format="YYYY-MM-DD" style="width:160px;" @change="loadData" />
        <el-button @click="resetQuery"><el-icon><Refresh /></el-icon> 重置</el-button>
      </div>

      <!-- 统计摘要 -->
      <div class="stats-grid" style="margin-bottom:16px;" v-if="summary.total > 0">
        <div class="stat-card">
          <div class="stat-icon blue"><el-icon><Checked /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ summary.present }}</div>
            <div class="stat-label">出勤</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon orange"><el-icon><Clock /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ summary.late }}</div>
            <div class="stat-label">迟到</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon purple"><el-icon><ArrowLeft /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ summary.early }}</div>
            <div class="stat-label">早退</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon red"><el-icon><Close /></el-icon></div>
          <div class="stat-content">
            <div class="stat-value">{{ summary.absent }}</div>
            <div class="stat-label">缺勤</div>
          </div>
        </div>
      </div>

      <!-- 考勤表格 -->
      <el-table :data="tableData" v-loading="loading" border stripe
        :header-cell-style="{ background:'#f8fafc', color:'#374151', fontWeight:'600' }">
        <el-table-column type="index" label="#" width="50" align="center" />
        <el-table-column prop="course_name" label="课程名称" min-width="150" />
        <el-table-column prop="attendance_date" label="考勤日期" width="130" />
        <el-table-column label="考勤状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag :class="statusClass(row.status)" size="small">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
      <div style="display:flex;justify-content:flex-end;margin-top:16px;">
        <el-pagination v-model:current-page="query.page" v-model:page-size="query.size"
          :total="total" layout="total, prev, pager, next" @change="loadData" />
      </div>
    </div>

    <!-- 未关联学生档案提示 -->
    <div v-else-if="!loading" class="page-card" style="text-align:center;padding:40px;">
      <el-empty description="未找到您的学生档案，请联系管理员绑定账号" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { Refresh, Checked, Clock, ArrowLeft, Close, User } from '@element-plus/icons-vue'
import { studentApi, attendanceApi } from '@/api/index'

const loading = ref(false)
const student = ref(null)
const tableData = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 15, status: '', startDate: '', endDate: '' })

const summary = computed(() => {
  const all = tableData.value
  return {
    total: total.value,
    present: all.filter(r => r.status === '出勤').length,
    late:    all.filter(r => r.status === '迟到').length,
    early:   all.filter(r => r.status === '早退').length,
    absent:  all.filter(r => r.status === '缺勤').length
  }
})

function statusClass(s) {
  return { '出勤': 'status-present', '迟到': 'status-late', '早退': 'status-early', '缺勤': 'status-absent' }[s] || ''
}

async function loadData() {
  if (!student.value) return
  loading.value = true
  try {
    const res = await attendanceApi.list({
      studentId: student.value.id,
      status: query.status || undefined,
      startDate: query.startDate || undefined,
      endDate: query.endDate || undefined,
      page: query.page,
      size: query.size
    })
    tableData.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

function resetQuery() {
  Object.assign(query, { page: 1, status: '', startDate: '', endDate: '' })
  loadData()
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await studentApi.getMe()
    student.value = res.data
    if (student.value) loadData()
  } finally { loading.value = false }
})
</script>
