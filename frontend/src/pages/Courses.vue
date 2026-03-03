<template>
  <div>
    <div class="page-card">
      <div class="page-header">
        <div class="page-title"><el-icon><Reading /></el-icon> 课程信息管理</div>
        <el-button type="primary" :icon="Plus" @click="openDialog()">添加课程</el-button>
      </div>
      <div class="filter-bar">
        <el-input v-model="query.keyword" placeholder="搜索课程名/编号" clearable style="width:200px;" @change="loadData" :prefix-icon="Search" />
        <el-select v-model="query.teacherId" placeholder="授课教师" clearable style="width:160px;" @change="loadData">
          <el-option v-for="t in teachers" :key="t.id" :label="t.name" :value="t.id" />
        </el-select>
        <el-input v-model="query.semester" placeholder="学期" clearable style="width:130px;" @change="loadData" />
        <el-button @click="resetQuery"><el-icon><Refresh /></el-icon> 重置</el-button>
      </div>
      <el-table :data="tableData" v-loading="loading" border stripe style="width:100%;" :header-cell-style="{ background: '#f8fafc', color: '#374151', fontWeight: '600' }">
        <el-table-column type="index" label="#" width="50" align="center" />
        <el-table-column prop="courseNo" label="课程编号" width="110" />
        <el-table-column prop="courseName" label="课程名称" min-width="140" />
        <el-table-column label="授课教师" width="100">
          <template #default="{ row }">{{ getTeacherName(row.teacherId) }}</template>
        </el-table-column>
        <el-table-column prop="classTime" label="上课时间" min-width="160" />
        <el-table-column prop="location" label="上课地点" width="120" />
        <el-table-column prop="credits" label="学分" width="70" align="center" />
        <el-table-column prop="semester" label="学期" width="100" />
        <el-table-column label="操作" width="170" align="center">
          <template #default="{ row }">
            <div style="white-space:nowrap;">
              <el-button size="small" type="primary" plain :icon="Edit" @click="openDialog(row)">编辑</el-button>
              <el-button size="small" type="danger" plain :icon="Delete" @click="handleDelete(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
      <div style="display:flex;justify-content:flex-end;margin-top:16px;">
        <el-pagination v-model:current-page="query.page" v-model:page-size="query.size"
          :total="total" :page-sizes="[10,20,50]" layout="total, sizes, prev, pager, next"
          @change="loadData" />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑课程' : '添加课程'" width="520px" destroy-on-close>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
        <el-form-item label="课程编号" prop="courseNo"><el-input v-model="form.courseNo" /></el-form-item>
        <el-form-item label="课程名称" prop="courseName"><el-input v-model="form.courseName" /></el-form-item>
        <el-form-item label="授课教师" prop="teacherId">
          <el-select v-model="form.teacherId" placeholder="请选择" style="width:100%;">
            <el-option v-for="t in teachers" :key="t.id" :label="t.name" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="上课时间" prop="classTime"><el-input v-model="form.classTime" placeholder="如：周一、周三 08:00-09:40" /></el-form-item>
        <el-form-item label="上课地点" prop="location"><el-input v-model="form.location" /></el-form-item>
        <el-form-item label="学分"><el-input-number v-model="form.credits" :precision="1" :min="0" :max="10" style="width:100%;" /></el-form-item>
        <el-form-item label="学期"><el-input v-model="form.semester" placeholder="如：2024春季" /></el-form-item>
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
import { Plus, Edit, Delete, Search, Refresh } from '@element-plus/icons-vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { courseApi, teacherApi } from '@/api/index'

const loading = ref(false), saving = ref(false), dialogVisible = ref(false)
const tableData = ref([]), total = ref(0), teachers = ref([])
const formRef = ref()
const query = reactive({ page: 1, size: 10, keyword: '', teacherId: '', semester: '' })
const form = reactive({ id: null, courseNo: '', courseName: '', teacherId: null, classTime: '', location: '', credits: 2.0, semester: '' })
const rules = {
  courseNo:   [{ required: true, message: '请输入课程编号', trigger: 'blur' }],
  courseName: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  teacherId:  [{ required: true, message: '请选择授课教师', trigger: 'change' }],
  classTime:  [{ required: true, message: '请输入上课时间', trigger: 'blur' }],
  location:   [{ required: true, message: '请输入上课地点', trigger: 'blur' }]
}

function getTeacherName(id) {
  return teachers.value.find(t => t.id === id)?.name || '-'
}

async function loadData() {
  loading.value = true
  try {
    const res = await courseApi.list(query)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

function openDialog(row = null) {
  Object.assign(form, { id: null, courseNo: '', courseName: '', teacherId: null, classTime: '', location: '', credits: 2.0, semester: '' })
  if (row) Object.assign(form, row)
  dialogVisible.value = true
}

async function handleSave() {
  await formRef.value?.validate()
  saving.value = true
  try {
    if (form.id) await courseApi.update(form.id, form)
    else await courseApi.create(form)
    ElMessage.success(form.id ? '修改成功' : '添加成功')
    dialogVisible.value = false
    loadData()
  } finally { saving.value = false }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(
    `确定要删除课程 <strong>${row.courseName}（${row.courseNo}）</strong> 吗？此操作不可撤销。`,
    '⚠️ 删除确认',
    { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning', dangerouslyUseHTMLString: true }
  )
  await courseApi.delete(row.id)
  ElMessage.success('删除成功')
  loadData()
}

function resetQuery() {
  Object.assign(query, { page: 1, keyword: '', teacherId: '', semester: '' })
  loadData()
}

onMounted(async () => {
  const res = await teacherApi.listAll()
  teachers.value = res.data
  loadData()
})
</script>
