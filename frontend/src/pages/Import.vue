<template>
  <div>
    <div class="page-card" style="margin-bottom:16px;">
      <div class="page-title" style="margin-bottom:20px;"><el-icon><Upload /></el-icon> 批量导入考勤记录</div>

      <!-- 说明卡片 -->
      <el-alert type="info" :closable="false" style="margin-bottom:20px;">
        <template #title><strong>导入说明</strong></template>
        <div style="margin-top:6px;line-height:1.8;font-size:13px;">
          1. Excel 文件格式：A 列「学号」、B 列「课程编号」、C 列「考勤日期（YYYY-MM-DD）」、D 列「考勤状态（出勤/迟到/早退/缺勤）」<br/>
          2. 第一行为表头，从第二行开始填写数据<br/>
          3. 支持 .xlsx 和 .xls 格式，单次最大 10MB<br/>
          4. 学号和课程编号必须是系统中已存在的数据，否则该行导入失败
        </div>
      </el-alert>

      <div style="margin-bottom:20px;">
        <el-button type="success" plain :icon="Download" @click="downloadTemplate">下载 CSV 模板</el-button>
      </div>

      <el-upload ref="uploadRef" drag :auto-upload="false" :limit="1" accept=".xlsx,.xls"
        :on-change="handleFileChange" :on-exceed="handleExceed" :show-file-list="true" style="margin-bottom:20px;">
        <el-icon style="font-size:48px;color:#c0c4cc;"><UploadFilled /></el-icon>
        <div style="margin-top:12px;font-size:14px;color:#606266;">将 Excel 文件拖到此处，或 <span style="color:#3b6ef8;font-weight:600;">点击上传</span></div>
        <div style="font-size:12px;color:#909399;margin-top:4px;">支持 .xlsx .xls 格式</div>
      </el-upload>

      <el-button type="primary" :loading="uploading" :disabled="!selectedFile" @click="handleImport" size="large" style="min-width:140px;">
        {{ uploading ? '导入中...' : '开始导入' }}
      </el-button>

      <!-- 导入结果 -->
      <div v-if="result" style="margin-top:24px;">
        <el-divider content-position="left">本次导入结果</el-divider>
        <div class="import-result-grid">
          <div style="background:#ecfdf5;border-radius:8px;padding:16px 24px;text-align:center;">
            <div style="font-size:28px;font-weight:700;color:#059669;">{{ result.successCount }}</div>
            <div style="font-size:13px;color:#065f46;margin-top:4px;">导入成功</div>
          </div>
          <div style="background:#fef2f2;border-radius:8px;padding:16px 24px;text-align:center;">
            <div style="font-size:28px;font-weight:700;color:#dc2626;">{{ result.failCount }}</div>
            <div style="font-size:13px;color:#7f1d1d;margin-top:4px;">导入失败</div>
          </div>
          <div style="background:#eff6ff;border-radius:8px;padding:16px 24px;">
            <div style="font-size:13px;font-weight:600;color:#1e40af;margin-bottom:6px;">批次号：{{ result.batchNo }}</div>
            <div v-if="result.errors && result.errors.length" style="font-size:12px;color:#dc2626;max-height:120px;overflow-y:auto;">
              <div v-for="(err, i) in result.errors" :key="i">{{ err }}</div>
            </div>
            <div v-else style="font-size:12px;color:#059669;">✅ 所有记录均导入成功</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 操作日志历史 -->
    <div class="page-card">
      <div class="page-header">
        <div class="page-title"><el-icon><Document /></el-icon> 导入操作日志</div>
        <el-button size="small" plain :icon="Refresh" @click="loadLogs" :loading="logsLoading">刷新</el-button>
      </div>
      <el-empty v-if="!logsLoading && !logs.length" description="暂无导入记录" :image-size="60" />
      <el-table v-else :data="logs" v-loading="logsLoading" border stripe
        :header-cell-style="{ background: '#f8fafc', color: '#374151', fontWeight: '600' }">
        <el-table-column type="index" label="#" width="50" align="center" />
        <el-table-column label="操作时间" prop="createdAt" width="175" />
        <el-table-column label="操作描述" prop="operation" min-width="200" />
        <el-table-column label="参数摘要" prop="requestParams" width="180" />
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.responseCode === 200 ? 'success' : 'danger'" size="small">
              {{ row.responseCode === 200 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Upload, Download, UploadFilled, Document, Refresh } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { attendanceApi, logApi } from '@/api/index'

const uploadRef = ref(), selectedFile = ref(null), uploading = ref(false), result = ref(null)
const logs = ref([]), logsLoading = ref(false)

function handleFileChange(file) { selectedFile.value = file.raw }
function handleExceed() { ElMessage.warning('每次只能上传一个文件，请先移除当前文件') }

async function handleImport() {
  if (!selectedFile.value) return
  uploading.value = true
  result.value = null
  try {
    const formData = new FormData()
    formData.append('file', selectedFile.value)
    const res = await attendanceApi.importExcel(formData)
    result.value = res.data
    if (res.data.successCount > 0) ElMessage.success(`成功导入 ${res.data.successCount} 条记录`)
    if (res.data.failCount > 0) ElMessage.warning(`${res.data.failCount} 条记录导入失败，请查看详情`)
    // 刷新日志
    setTimeout(loadLogs, 500)
  } finally { uploading.value = false }
}

async function loadLogs() {
  logsLoading.value = true
  try {
    const res = await logApi.list({ module: '批量导入', limit: 20 })
    logs.value = res.data
  } catch(e) {
    logs.value = []
  } finally { logsLoading.value = false }
}

function downloadTemplate() {
  const rows = [
    ['学号', '课程编号', '考勤日期', '考勤状态'],
    ['2021001', 'CS101', '2024-03-20', '出勤'],
    ['2021002', 'CS101', '2024-03-20', '迟到'],
    ['2021003', 'CS101', '2024-03-20', '缺勤']
  ]
  const csv = '\uFEFF' + rows.map(r => r.join(',')).join('\n')
  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url; a.download = '考勤导入模板.csv'; a.click()
  URL.revokeObjectURL(url)
  ElMessage.info('已下载 CSV 模板，请用 Excel 打开后另存为 .xlsx 格式再上传')
}

onMounted(loadLogs)
</script>

<style scoped>
.import-result-grid {
  display: grid;
  grid-template-columns: 1fr 1fr 3fr;
  gap: 16px;
}
@media (max-width: 768px) {
  .import-result-grid {
    grid-template-columns: 1fr 1fr;
  }
  .import-result-grid > div:last-child {
    grid-column: 1 / -1;
  }
}
</style>

