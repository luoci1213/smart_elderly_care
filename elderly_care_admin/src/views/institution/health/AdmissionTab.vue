<template>
  <div class="admission-tab">
    <el-button type="primary" @click="openAddDialog" style="margin-bottom: 16px">新增入院记录</el-button>

    <!-- 时间线 -->
    <div class="timeline-list" v-loading="loading">
      <div v-if="list.length === 0 && !loading" class="empty-text">暂无入院记录</div>
      <el-timeline v-else>
        <el-timeline-item v-for="(item, idx) in list" :key="item.id" :timestamp="formatTime(item.admissionDate)" placement="top">
          <div class="timeline-content">
            <div class="meta-row">{{ formatDateTime(item.admissionDate) }} &nbsp; {{ item.operatorName || '--' }}</div>
            <div class="content-text">{{ item.content }}</div>
          </div>
        </el-timeline-item>
      </el-timeline>
    </div>

    <!-- 新增弹窗 -->
    <el-dialog v-model="dialogVisible" title="新增入院记录" width="500px" @close="resetForm">
      <el-form :model="form" label-width="100px">
        <el-form-item label="入院时间">
          <el-date-picker v-model="form.admissionDate" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width:100%" />
        </el-form-item>
        <el-form-item label="操作人">
          <el-input v-model="form.operatorName" placeholder="请输入操作人姓名" />
        </el-form-item>
        <el-form-item label="记录内容">
          <el-input v-model="form.content" type="textarea" :rows="6" placeholder="请输入入院记录内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const props = defineProps({ elderlyId: [Number, String] })
const loading = ref(false)
const list = ref([])
const dialogVisible = ref(false)
const form = reactive({
  admissionDate: '',
  operatorName: '',
  content: ''
})

async function loadData() {
  if (!props.elderlyId) return
  loading.value = true
  try {
    const res = await request.get('/web/institution/admission-record/list', { params: { elderlyId: props.elderlyId } })
    list.value = res.data || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

function openAddDialog() {
  resetForm()
  dialogVisible.value = true
}

function resetForm() {
  form.admissionDate = ''
  form.operatorName = ''
  form.content = ''
}

async function handleSave() {
  if (!form.admissionDate) return ElMessage.warning('请选择入院时间')
  try {
    await request.post('/web/institution/admission-record/save', {
      elderlyId: props.elderlyId,
      orgId: 1,
      ...form
    })
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } catch (e) {
    console.error(e)
    ElMessage.error('保存失败')
  }
}

function formatTime(dt) {
  if (!dt) return '--'
  const d = new Date(dt.replace(/-/g, '/'))
  return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')} ${String(d.getHours()).padStart(2,'0')}:${String(d.getMinutes()).padStart(2,'0')}`
}

function formatDateTime(dt) {
  if (!dt) return '--'
  return dt.replace('T', ' ').substring(0, 16)
}

onMounted(loadData)
</script>

<style scoped>
.admission-tab { padding: 16px; min-height: 300px; }
.timeline-content .meta-row { font-weight: bold; color: #303133; margin-bottom: 6px; }
.timeline-content .content-text { color: #606266; line-height: 1.8; white-space: pre-wrap; }
.empty-text { text-align: center; color: #909399; padding: 60px 0; }
</style>
