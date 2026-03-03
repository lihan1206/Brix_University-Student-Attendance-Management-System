<template>
  <div>
    <!-- 预警配置 -->
    <div class="page-card" style="margin-bottom:16px;">
      <div class="page-header">
        <div class="page-title"><el-icon><Setting /></el-icon> 预警阈值配置</div>
      </div>
      <el-form :model="config" label-width="120px" style="max-width:500px;">
        <el-form-item label="缺勤预警阈值">
          <el-input-number v-model="config.absenceThreshold" :min="1" :max="20" style="width:150px;" />
          <span style="margin-left:8px;color:#6b7280;font-size:13px;">次（超过此次数触发预警）</span>
        </el-form-item>
        <el-form-item label="迟到预警阈值">
          <el-input-number v-model="config.lateThreshold" :min="1" :max="20" style="width:150px;" />
          <span style="margin-left:8px;color:#6b7280;font-size:13px;">次</span>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="savingConfig" @click="saveConfig">保存配置</el-button>
          <el-button type="warning" :loading="checking" @click="checkWarnings" style="margin-left:8px;">
            <el-icon><Bell /></el-icon> 立即检测预警
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 预警列表 -->
    <div class="page-card">
      <div class="page-header">
        <div class="page-title"><el-icon><Warning /></el-icon> 预警记录列表</div>
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width:130px;" @change="loadWarnings">
          <el-option label="待处理" value="待处理" />
          <el-option label="已处理" value="已处理" />
          <el-option label="已忽略" value="已忽略" />
        </el-select>
      </div>
      <el-table :data="tableData" v-loading="loading" border stripe :header-cell-style="{ background:'#f8fafc', color:'#374151', fontWeight:'600' }">
        <el-table-column type="index" label="#" width="50" align="center" />
        <el-table-column label="学生" width="100">
          <template #default="{ row }">{{ row.studentName }}</template>
        </el-table-column>
        <el-table-column label="学号" width="110">
          <template #default="{ row }">{{ row.studentNo }}</template>
        </el-table-column>
        <el-table-column label="班级" width="120">
          <template #default="{ row }">{{ row.className }}</template>
        </el-table-column>
        <el-table-column label="预警类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.warningType === '缺勤预警' ? 'danger' : 'warning'" size="small">{{ row.warningType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="违规次数" width="100" align="center">
          <template #default="{ row }">
            <span style="color:#dc2626;font-weight:700;font-size:16px;">{{ row.count }}</span>
            <span style="color:#6b7280;font-size:12px;"> / {{ row.threshold }}</span>
          </template>
        </el-table-column>
        <el-table-column label="处理状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="{ '待处理':'danger', '已处理':'success', '已忽略':'info' }[row.status]" size="small">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="预警时间" width="170">
          <template #default="{ row }">{{ row.createdAt }}</template>
        </el-table-column>
        <el-table-column label="操作" width="230" align="center" :show-overflow-tooltip="false">
          <template #default="{ row }">
            <div style="white-space:nowrap;display:flex;align-items:center;justify-content:center;gap:4px;flex-wrap:nowrap;">
              <el-button v-if="row.status === '待处理'" size="small" type="primary" plain @click="openNoteDialog(row)">约谈记录</el-button>
              <el-button v-if="row.status === '待处理'" size="small" type="info" plain @click="updateStatus(row, '已忽略')">忽略</el-button>
              <el-button size="small" plain @click="viewNotes(row)">查看记录</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
      <div style="display:flex;justify-content:flex-end;margin-top:16px;">
        <el-pagination v-model:current-page="query.page" v-model:page-size="query.size"
          :total="total" layout="total, prev, pager, next" @change="loadWarnings" />
      </div>
    </div>

    <!-- 约谈弹窗 -->
    <el-dialog v-model="noteDialog" title="添加约谈记录" width="500px" destroy-on-close>
      <el-form :model="noteForm" :rules="noteRules" ref="noteFormRef" label-width="90px">
        <el-form-item label="辅导员名" prop="counselorName"><el-input v-model="noteForm.counselorName" /></el-form-item>
        <el-form-item label="约谈日期" prop="interviewDate">
          <el-date-picker v-model="noteForm.interviewDate" type="date" value-format="YYYY-MM-DD" style="width:100%;" />
        </el-form-item>
        <el-form-item label="约谈内容" prop="content">
          <el-input v-model="noteForm.content" type="textarea" :rows="4" placeholder="记录约谈情况..." />
        </el-form-item>
        <el-form-item label="处理结果"><el-input v-model="noteForm.result" placeholder="如：已告知家长、列入观察" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="noteDialog = false">取消</el-button>
        <el-button type="primary" :loading="savingNote" @click="saveNote">保存</el-button>
      </template>
    </el-dialog>

    <!-- 查看约谈记录弹窗 -->
    <el-dialog v-model="notesViewDialog" title="约谈记录列表" width="600px">
      <el-empty v-if="!notesList.length" description="暂无约谈记录" />
      <div v-for="n in notesList" :key="n.id" style="padding:12px;margin-bottom:8px;background:#f8fafc;border-radius:8px;border-left:3px solid #3b6ef8;">
        <div style="font-weight:600;margin-bottom:4px;">{{ n.counselorName }} · {{ n.interviewDate }}</div>
        <div style="font-size:13px;color:#374151;">{{ n.content }}</div>
        <div v-if="n.result" style="font-size:12px;color:#6b7280;margin-top:4px;">处理结果：{{ n.result }}</div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { warningApi } from '@/api/index'

const loading = ref(false), checking = ref(false), savingConfig = ref(false), savingNote = ref(false)
const tableData = ref([]), total = ref(0)
const noteDialog = ref(false), notesViewDialog = ref(false)
const noteFormRef = ref(), notesList = ref([])
const query = reactive({ page: 1, size: 10, status: '' })
const config = reactive({ id: null, absenceThreshold: 3, lateThreshold: 5 })
const noteForm = reactive({ warningId: null, studentId: null, counselorName: '', interviewDate: '', content: '', result: '' })
const noteRules = {
  counselorName: [{ required: true, message: '请输入辅导员姓名', trigger: 'blur' }],
  interviewDate: [{ required: true, message: '请选择约谈日期', trigger: 'change' }],
  content:       [{ required: true, message: '请输入约谈内容', trigger: 'blur' }]
}

async function loadWarnings() {
  loading.value = true
  try {
    const res = await warningApi.list(query)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

async function checkWarnings() {
  checking.value = true
  try {
    const res = await warningApi.check()
    ElMessage.success(res.data.message)
    loadWarnings()
  } finally { checking.value = false }
}

async function saveConfig() {
  savingConfig.value = true
  try {
    await warningApi.saveConfig(config)
    ElMessage.success('配置保存成功')
  } finally { savingConfig.value = false }
}

async function updateStatus(row, status) {
  await warningApi.updateStatus(row.id, status)
  ElMessage.success('状态已更新')
  loadWarnings()
}

function openNoteDialog(row) {
  Object.assign(noteForm, { warningId: row.id, studentId: row.studentId, counselorName: '', interviewDate: '', content: '', result: '' })
  noteDialog.value = true
}

async function saveNote() {
  await noteFormRef.value?.validate()
  savingNote.value = true
  try {
    await warningApi.addNote(noteForm)
    ElMessage.success('约谈记录已保存，预警状态已更新为已处理')
    noteDialog.value = false
    loadWarnings()
  } finally { savingNote.value = false }
}

async function viewNotes(row) {
  const res = await warningApi.getNotesByStudent(row.studentId)
  notesList.value = res.data
  notesViewDialog.value = true
}

onMounted(async () => {
  const res = await warningApi.getConfig()
  if (res.data && res.data.id) Object.assign(config, res.data)
  loadWarnings()
})
</script>
