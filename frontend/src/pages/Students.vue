<template>
  <div>
    <div class="page-card">
      <div class="page-header">
        <div class="page-title"><el-icon><User /></el-icon> 学生信息管理</div>
        <el-button type="primary" :icon="Plus" @click="openDialog()">添加学生</el-button>
      </div>
      <div class="filter-bar">
        <el-input v-model="query.keyword" placeholder="搜索姓名/学号" clearable style="width:200px;" @change="loadData" :prefix-icon="Search" />
        <el-input v-model="query.major" placeholder="专业" clearable style="width:160px;" @change="loadData" />
        <el-input v-model="query.className" placeholder="班级" clearable style="width:160px;" @change="loadData" />
        <el-button @click="resetQuery"><el-icon><Refresh /></el-icon> 重置</el-button>
      </div>
      <el-table :data="tableData" v-loading="loading" border stripe style="width:100%;" :header-cell-style="{ background: '#f8fafc', color: '#374151', fontWeight: '600' }">
        <el-table-column type="index" label="#" width="50" align="center" />
        <el-table-column prop="studentNo" label="学号" width="110" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="gender" label="性别" width="70" align="center" />
        <el-table-column prop="major" label="专业" />
        <el-table-column prop="className" label="班级" width="120" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="enrollmentYear" label="入学年份" width="90" align="center" />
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

    <!-- 弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑学生' : '添加学生'" width="500px" destroy-on-close>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="学号" prop="studentNo"><el-input v-model="form.studentNo" /></el-form-item>
        <el-form-item label="姓名" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio label="男">男</el-radio>
            <el-radio label="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="专业" prop="major"><el-input v-model="form.major" /></el-form-item>
        <el-form-item label="班级" prop="className"><el-input v-model="form.className" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="入学年份">
          <el-input-number v-model="form.enrollmentYear" :min="2000" :max="2030" style="width:100%;" />
        </el-form-item>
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
import { studentApi } from '@/api/index'

const loading = ref(false), saving = ref(false), dialogVisible = ref(false)
const tableData = ref([]), total = ref(0)
const formRef = ref()
const query = reactive({ page: 1, size: 10, keyword: '', major: '', className: '' })
const form = reactive({ id: null, studentNo: '', name: '', gender: '男', major: '', className: '', phone: '', email: '', enrollmentYear: 2021 })
const rules = {
  studentNo: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  name:      [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  major:     [{ required: true, message: '请输入专业', trigger: 'blur' }],
  className: [{ required: true, message: '请输入班级', trigger: 'blur' }]
}

async function loadData() {
  loading.value = true
  try {
    const res = await studentApi.list(query)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

function openDialog(row = null) {
  Object.assign(form, { id: null, studentNo: '', name: '', gender: '男', major: '', className: '', phone: '', email: '', enrollmentYear: 2021 })
  if (row) Object.assign(form, row)
  dialogVisible.value = true
}

async function handleSave() {
  await formRef.value?.validate()
  saving.value = true
  try {
    if (form.id) await studentApi.update(form.id, form)
    else await studentApi.create(form)
    ElMessage.success(form.id ? '修改成功' : '添加成功')
    dialogVisible.value = false
    loadData()
  } finally { saving.value = false }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(
    `确定要删除学生 <strong>${row.name}（${row.studentNo}）</strong> 吗？此操作不可撤销。`,
    '⚠️ 删除确认',
    { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning', dangerouslyUseHTMLString: true }
  )
  await studentApi.delete(row.id)
  ElMessage.success('删除成功')
  loadData()
}

function resetQuery() {
  Object.assign(query, { page: 1, keyword: '', major: '', className: '' })
  loadData()
}

onMounted(loadData)
</script>
