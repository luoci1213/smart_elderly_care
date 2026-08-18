<template>
  <div class="complaint-suggestion-view">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-select v-model="searchForm.type" placeholder="类型" clearable style="width: 120px">
        <el-option label="投诉" value="COMPLAINT" />
        <el-option label="建议" value="SUGGESTION" />
      </el-select>
      <el-input v-model="searchForm.submitterName" placeholder="提交人" clearable style="width: 140px" />
      <el-select v-model="searchForm.status" placeholder="状态" clearable style="width: 130px">
        <el-option label="待处理" value="PENDING" />
        <el-option label="已处理" value="RESOLVED" />
      </el-select>
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>

    <!-- 表格 -->
    <el-table :data="tableData" stripe v-loading="loading" border style="width: 100%">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="title" label="标题" min-width="140" show-overflow-tooltip />
      <el-table-column prop="channel" label="反馈渠道" width="100" align="center" />
      <el-table-column prop="submitterName" label="投诉建议人" min-width="100" />
      <el-table-column label="提交时间" width="170">
        <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column prop="handlerName" label="任务执行人" width="100" />
      <el-table-column label="完成处理时间" width="170">
        <template #default="{ row }">{{ formatTime(row.handledAt) || '-' }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="240" align="center" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="primary" @click="handleView(row)">详情</el-button>
          <el-button v-if="row.status === 'PENDING'" link type="primary" @click="handleMarkResolved(row)">标记已处理</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>

    <!-- 新增弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio value="COMPLAINT">投诉</el-radio>
            <el-radio value="SUGGESTION">建议</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="提交人" prop="submitterName">
          <el-input v-model="form.submitterName" placeholder="请输入提交人姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="4" placeholder="请输入详细内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 处理/查看详情弹窗 -->
    <el-dialog v-model="detailVisible" :title="isEditing ? '处理投诉建议' : '查看详情'" width="650px" destroy-on-close>
      <el-descriptions :column="2" border size="small" v-if="!isEditing || currentRow">
        <el-descriptions-item label="类型">
          <el-tag :type="currentRow?.type === 'COMPLAINT' ? 'danger' : 'success'" size="small">
            {{ currentRow?.type === 'COMPLAINT' ? '投诉' : '建议' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusType(currentRow?.status)" size="small">{{ statusLabel(currentRow?.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="提交人">{{ currentRow?.submitterName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentRow?.phone }}</el-descriptions-item>
        <el-descriptions-item label="标题" :span="2">{{ currentRow?.title }}</el-descriptions-item>
        <el-descriptions-item label="内容" :span="2">{{ currentRow?.content }}</el-descriptions-item>
        <el-descriptions-item v-if="currentRow?.handlerName" label="处理人">{{ currentRow.handlerName }}</el-descriptions-item>
        <el-descriptions-item v-if="currentRow?.handledAt" label="处理时间">{{ formatTime(currentRow.handledAt) }}</el-descriptions-item>
        <el-descriptions-item v-if="currentRow?.handleResult" label="处理结果" :span="2">{{ currentRow.handleResult }}</el-descriptions-item>
        <el-descriptions-item v-if="currentRow?.replyContent" label="回复内容" :span="2">{{ currentRow.replyContent }}</el-descriptions-item>
      </el-descriptions>

      <!-- 处理表单 -->
      <div v-if="isEditing" style="margin-top: 16px;">
        <el-form ref="handleFormRef" :model="handleForm" :rules="handleRules" label-width="90px">
          <el-form-item label="状态" prop="status">
            <el-select v-model="handleForm.status" placeholder="选择状态" style="width: 100%">
              <el-option label="已处理" value="RESOLVED" />
            </el-select>
          </el-form-item>
          <el-form-item label="处理人" prop="handlerName">
            <el-input v-model="handleForm.handlerName" placeholder="请输入处理人姓名" />
          </el-form-item>
          <el-form-item label="处理结果" prop="handleResult">
            <el-input v-model="handleForm.handleResult" type="textarea" :rows="3" placeholder="请输入处理结果" />
          </el-form-item>
          <el-form-item label="回复内容" prop="replyContent">
            <el-input v-model="handleForm.replyContent" type="textarea" :rows="3" placeholder="请输入回复内容（可选）" />
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button v-if="isEditing" type="primary" @click="handleProcess">提交处理</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listComplaintSuggestions, saveComplaintSuggestion, updateComplaintSuggestion, deleteComplaintSuggestion } from '@/api/institution'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const searchForm = reactive({ type: '', submitterName: '', status: '' })

// 新增弹窗
const dialogVisible = ref(false)
const dialogTitle = ref('新增投诉建议')
const formRef = ref()
const form = reactive({
  type: 'COMPLAINT',
  submitterName: '',
  phone: '',
  title: '',
  content: ''
})
const rules = {
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  submitterName: [{ required: true, message: '请输入提交人', trigger: 'blur' }],
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

// 详情/处理弹窗
const detailVisible = ref(false)
const isEditing = ref(false)
const currentRow = ref(null)
const handleFormRef = ref()
const handleForm = reactive({
  status: '',
  handlerName: '',
  handleResult: '',
  replyContent: ''
})
const handleRules = {
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
  handlerName: [{ required: true, message: '请输入处理人', trigger: 'blur' }]
}

function statusType(status) {
  const map = { PENDING: 'warning', RESOLVED: 'success' }
  return map[status] || 'info'
}
function statusLabel(status) {
  const map = { PENDING: '待处理', RESOLVED: '已处理' }
  return map[status] || status
}
function formatTime(val) {
  if (!val) return ''
  return val.replace('T', ' ')
}

async function loadData() {
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize: pageSize.value }
    if (searchForm.type) params.type = searchForm.type
    if (searchForm.submitterName) params.submitterName = searchForm.submitterName
    if (searchForm.status) params.status = searchForm.status
    const res = await listComplaintSuggestions(params)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function handleSearch() { pageNum.value = 1; loadData() }
function handleReset() {
  searchForm.type = ''; searchForm.submitterName = ''; searchForm.status = ''
  handleSearch()
}

// 新增
function openAdd() {
  dialogTitle.value = '新增投诉建议'
  Object.assign(form, { type: 'COMPLAINT', submitterName: '', phone: '', title: '', content: '' })
  dialogVisible.value = true
}
async function handleSubmit() {
  await formRef.value.validate()
  await saveComplaintSuggestion(form)
  ElMessage.success('新增成功')
  dialogVisible.value = false
  loadData()
}

// 查看 → 跳转面包屑详情页
function handleView(row) {
  router.push('/institution/complaint-suggestion/detail?id=' + row.id)
}

// 处理
function handleEdit(row) {
  isEditing.value = true
  currentRow.value = row
  // 自动填当前登录账号作为处理人
  const currentUser = userStore.userInfo || {}
  Object.assign(handleForm, {
    status: 'RESOLVED',
    handlerName: row.handlerName || currentUser.realName || '',
    handleResult: row.handleResult || '',
    replyContent: row.replyContent || ''
  })
  detailVisible.value = true
}
async function handleProcess() {
  await handleFormRef.value.validate()
  await updateComplaintSuggestion(currentRow.value.id, handleForm)
  ElMessage.success('处理成功')
  detailVisible.value = false
  loadData()
}

// 标记已处理（一键操作，自动填当前登录人为处理人）
async function handleMarkResolved(row) {
  await ElMessageBox.confirm(`确定将「${row.title}」标记为已处理吗？`, '提示', { type: 'info' })
  const currentUser = userStore.userInfo || {}
  await updateComplaintSuggestion(row.id, {
    status: 'RESOLVED',
    handlerName: row.handlerName || currentUser.realName || ''
  })
  ElMessage.success('已标记为已处理')
  loadData()
}

// 删除
async function handleDelete(row) {
  await ElMessageBox.confirm(`确定要删除「${row.title}」吗？`, '提示', { type: 'warning' })
  await deleteComplaintSuggestion(row.id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.complaint-suggestion-view { padding: 16px; background: #fff; border-radius: 4px; }
.search-bar { display: flex; gap: 10px; margin-bottom: 16px; flex-wrap: wrap; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
