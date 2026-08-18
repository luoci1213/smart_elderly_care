<template>
  <div class="examination-tab">
    <el-button type="primary" @click="openUploadDialog" style="margin-bottom: 16px">上传报告</el-button>

    <!-- 报告列表 -->
    <el-table v-loading="loading" :data="tableData" border stripe style="width: 100%">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="uploadTime" label="上传时间" min-width="160">
        <template #default="{ row }">{{ formatDateTime(row.uploadTime) }}</template>
      </el-table-column>
      <el-table-column prop="uploaderName" label="上传人" min-width="100" />
      <el-table-column label="操作" width="80" align="center">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="goReportDetail(row)">查看</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-model:current-page="pageNum"
      v-model:page-size="pageSize"
      :total="total"
      :page-sizes="[10, 20, 50]"
      layout="total, sizes, prev, pager, next, jumper"
      style="margin-top: 16px; justify-content: flex-end"
      @current-change="loadData"
      @size-change="loadData"
    />

    <!-- 上传报告弹窗 -->
    <el-dialog v-model="uploadVisible" title="上传体检报告" width="600px" @close="resetUploadForm">
      <el-form :model="uploadForm" label-width="100px">
        <el-form-item label="上传时间">
          <el-date-picker v-model="uploadForm.uploadTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width:100%" />
        </el-form-item>
        <el-form-item label="上传人">
          <el-input v-model="uploadForm.uploaderName" placeholder="请输入上传人姓名" />
        </el-form-item>
        <el-form-item label="体检项目">
          <div v-for="(item, idx) in reportItems" :key="idx" class="report-item-row">
            <el-input v-model="item.itemName" placeholder="如：肝功能+HbsAg" style="width: 300px; margin-right: 8px" />
            <el-button type="danger" link size="small" @click="removeItem(idx)" v-if="reportItems.length > 1">删除</el-button>
          </div>
          <el-button type="primary" link size="small" @click="addItem">+ 添加项目</el-button>
        </el-form-item>
        <div class="btn-center">
          <el-button type="primary" @click="handleUpload" :loading="uploading">确定</el-button>
        </div>
      </el-form>
    </el-dialog>

  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()

const props = defineProps({
  elderlyId: [Number, String],
  elderlyName: String,
  elderlyInfo: { type: Object, default: () => ({}) }
})

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

// 上传弹窗
const uploadVisible = ref(false)
const uploading = ref(false)
const uploadForm = reactive({
  uploadTime: '',
  uploaderName: ''
})
const reportItems = ref([{ itemName: '', images: [] }])

// 详情弹窗（已改为独立页面跳转）
function goReportDetail(row) {
  router.push({
    path: '/institution/examination-report-detail',
    query: { id: row.id }
  })
}

async function loadData() {
  if (!props.elderlyId) return
  loading.value = true
  try {
    const res = await request.get('/web/institution/examination-report/list', {
      params: { elderlyId: props.elderlyId, pageNum: pageNum.value, pageSize: pageSize.value }
    })
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

function openUploadDialog() {
  resetUploadForm()
  uploadVisible.value = true
}

function resetUploadForm() {
  uploadForm.uploadTime = ''
  uploadForm.uploaderName = ''
  reportItems.value = [{ itemName: '', images: [] }]
}

function addItem() {
  reportItems.value.push({ itemName: '', images: [] })
}

function removeItem(idx) {
  reportItems.value.splice(idx, 1)
}

async function handleUpload() {
  if (!uploadForm.uploadTime) return ElMessage.warning('请选择上传时间')
  uploading.value = true
  try {
    await request.post('/web/institution/examination-report/upload', {
      elderlyId: props.elderlyId,
      orgId: 1,
      ...uploadForm,
      reportItems: JSON.stringify(reportItems.value)
    })
    ElMessage.success('上传成功')
    uploadVisible.value = false
    loadData()
  } catch (e) {
    console.error(e)
    ElMessage.error('上传失败')
  } finally {
    uploading.value = false
  }
}

function formatDateTime(dt) {
  if (!dt) return '--'
  return dt.replace('T', ' ').substring(0, 16)
}

onMounted(loadData)
</script>

<style scoped>
.examination-tab { padding: 16px; }
.report-item-row { display: flex; align-items: center; margin-bottom: 8px; }
.btn-center { text-align: center; margin-top: 16px; }
</style>
