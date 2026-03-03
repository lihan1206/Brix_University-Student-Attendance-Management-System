<template>
  <div>
    <div class="page-card">
      <div class="page-header">
        <div class="page-title"><el-icon><Checked /></el-icon> 考勤记录管理</div>
        <div style="display:flex;gap:8px;">
          <el-button @click="$router.push('/import')" :icon="Upload">批量导入</el-button>
          <el-button type="primary" :icon="Plus" @click="openDialog()">添加记录</el-button>
        </div>
      </div>
      <!-- 多条件筛选 -->
      <div class="filter-bar">
        <el-select v-model="query.studentId" placeholder="选择学生" clearable filterable style="width:160px;" @change="loadData">
          <el-option v-for="s in students" :key="s.id" :label="`${s.name}(${s.studentNo})`" :value="s.id" />
        </el-select>
        <el-select v-model="query.courseId" placeholder="选择课程" clearable filterable style="width:180px;" @change="loadData">
          <el-option v-for="c in courses" :key="c.id" :label="c.courseName" :value="c.id" />
        </el-select>
        <el-select v-model="query.status" placeholder="考勤状态" clearable style="width:120px;" @change="loadData">
          <el-option v-for="s in statusOptions" :key="s" :label="s" :value="s" />
        </el-select>
        <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" format="YYYY-MM-DD" value-format="YYYY-MM-DD" style="width:260px;" @change="handleDateChange" />
        <el-button @click="resetQuery"><el-icon><Refresh /></el-icon> 重置</el-button>
      </div>
      <el-table :data="tableData" v-loading="loading" border stripe style="width:100%;" :header-cell-style="{ background: '#f8fafc', color: '#374151', fontWeight: '600' }">
        <el-table-column type="index" label="#" width="50" align="center" />
        <el-table-column label="学号" width="110">
          <template #default="{ row }">{{ row.student_no }}</template>
        </el-table-column>
        <el-table-column label="姓名" width="90">
          <template #default="{ row }">{{ row.student_name }}</template>
        </el-table-column>
        <el-table-column label="班级" width="120">
          <template #default="{ row }">{{ row.class_name }}</template>
        </el-table-column>
        <el-table-column label="课程" min-width="130">
          <template #default="{ row }">{{ row.course_name }}</template>
        </el-table-column>
        <el-table-column label="考勤日期" width="110">
          <template #default="{ row }">{{ row.attendance_date }}</template>
        </el-table-column>
        <el-table-column label="考勤状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :class="statusClass(row.status)" size="small">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="备注" prop="remark" min-width="120" />
        <el-table-column label="操作" width="170" align="center" :show-overflow-tooltip="false">
          <template #default="{ row }">
            <el-button size="small" type="primary" plain :icon="Edit" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" plain :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="display:flex;justify-content:flex-end;margin-top:16px;">
        <el-pagination v-model:current-page="query.page" v-model:page-size="query.size"
          :total="total" :page-sizes="[10,20,50]" layout="total, sizes, prev, pager, next" @change="loadData" />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑考勤记录' : '添加考勤记录'" width="500px" destroy-on-close>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
        <el-form-item label="学生" prop="studentId">
          <el-select v-model="form.studentId" placeholder="请选择学生" filterable style="width:100%;">
            <el-option v-for="s in students" :key="s.id" :label="`${s.name}(${s.studentNo})`" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="课程" prop="courseId">
          <el-select v-model="form.courseId" placeholder="请选择课程" filterable style="width:100%;">
            <el-option v-for="c in courses" :key="c.id" :label="c.courseName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="考勤日期" prop="attendanceDate">
          <el-date-picker v-model="form.attendanceDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width:100%;" />
        </el-form-item>
        <el-form-item label="考勤状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio v-for="s in statusOptions" :key="s" :label="s">{{ s }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Plus, Edit, Delete, Refresh, Upload } from '@element-plus/icons-vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { attendanceApi, studentApi, courseApi } from '@/api/index'

const loading = ref(false), saving = ref(false), dialogVisible = ref(false)
const tableData = ref([]), total = ref(0)
const students = ref([]), courses = ref([])
const formRef = ref()
const dateRange = ref([])
const statusOptions = ['出勤', '迟到', '早退', '缺勤']
const query = reactive({ page: 1, size: 10, studentId: '', courseId: '', status: '', startDate: '', endDate: '' })
const form = reactive({ id: null, studentId: null, courseId: null, attendanceDate: '', status: '出勤', remark: '' })
const rules = {
  studentId:      [{ required: true, message: '请选择学生', trigger: 'change' }],
  courseId:       [{ required: true, message: '请选择课程', trigger: 'change' }],
  attendanceDate: [{ required: true, message: '请选择考勤日期', trigger: 'change' }],
  status:         [{ required: true, message: '请选择考勤状态', trigger: 'change' }]
}

const statusClass = (s) => ({
  '出勤': 'status-present', '迟到': 'status-late', '早退': 'status-early', '缺勤': 'status-absent'
}[s] || '')

function handleDateChange(val) {
  if (val) { query.startDate = val[0]; query.endDate = val[1] }
  else { query.startDate = ''; query.endDate = '' }
  loadData()
}

async function loadData() {
  loading.value = true
  try {
    const res = await attendanceApi.list(query)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

function openDialog(row = null) {
  Object.assign(form, { id: null, studentId: null, courseId: null, attendanceDate: '', status: '出勤', remark: '' })
  if (row) {
    Object.assign(form, { id: row.id, studentId: row.student_id, courseId: row.course_id, attendanceDate: row.attendance_date, status: row.status, remark: row.remark })
  }
  dialogVisible.value = true
}

async function handleSave() {
  await formRef.value?.validate()
  saving.value = true
  try {
    const payload = { ...form, attendanceTime: form.attendanceDate + 'T08:00:00' }
    if (form.id) await attendanceApi.update(form.id, payload)
    else await attendanceApi.create(payload)
    ElMessage.success(form.id ? '修改成功' : '添加成功')
    dialogVisible.value = false
    loadData()
  } finally { saving.value = false }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(
    `确定要删除 <strong>${row.student_name}</strong> 在 <strong>${row.course_name}</strong> 的考勤记录吗？此操作不可撤销。`,
    '⚠️ 删除确认',
    { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning', dangerouslyUseHTMLString: true }
  )
  await attendanceApi.delete(row.id)
  ElMessage.success('删除成功')
  loadData()
}

function resetQuery() {
  Object.assign(query, { page: 1, studentId: '', courseId: '', status: '', startDate: '', endDate: '' })
  dateRange.value = []
  loadData()
}

onMounted(async () => {
  const [stuRes, courRes] = await Promise.all([studentApi.list({ page: 1, size: 100 }), courseApi.listAll()])
  students.value = stuRes.data.records
  courses.value = courRes.data
  loadData()
})
</script>
