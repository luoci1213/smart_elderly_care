<template>
  <div class="patrol-address-page">
    <!-- 操作栏 -->
    <SearchToolbar>
      <template #right>
        <el-button type="primary" :icon="Plus" @click="openDialog()">新增地址</el-button>
      </template>
    </SearchToolbar>

    <!-- 表格 -->
    <div class="table-card-box">
      <el-table
        :data="tableData"
        border
        stripe
        style="width: 100%"
        v-loading="loading"
        table-layout="fixed"
      >
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="addressName" label="巡检地点" min-width="200" show-overflow-tooltip />
        <el-table-column label="二维码" width="120" align="center">
          <template #default="{ row }">
            <img v-if="row.qrCode" :src="row.qrCode" class="qr-thumb" @click="previewQr(row.qrCode)" />
            <span v-else class="qr-placeholder">—</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" align="center">
          <template #default="{ row }">
            <OpButtons :row="row" :actions="patrolActions" />
          </template>
        </el-table-column>
        <template #empty>
          <EmptyState description="暂无巡检地址" />
        </template>
      </el-table>

    <!-- 分页 -->
    <div class="pagination-wrapper">
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchData"
        @current-change="fetchData"
      />
    </div>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="editId ? '编辑地址' : '新增地址'"
      width="500px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="地址名称：" prop="addressName">
          <el-input v-model="formData.addressName" placeholder="请输入巡检地点名称" maxlength="50" show-word-limit @input="onNameInput" />
        </el-form-item>
        <el-form-item label="地址二维码：">
          <div class="qr-auto-area">
            <div v-if="formData.qrCode" class="qr-generated">
              <img :src="formData.qrCode" class="qr-preview-img" />
              <span class="qr-tip">扫描可获取地址信息</span>
            </div>
            <div v-else class="qr-empty-hint">
              <span>↑ 输入地址名称后自动生成二维码</span>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 二维码预览大图 -->
    <el-dialog v-model="qrPreviewVisible" title="二维码预览" width="400px">
      <div style="text-align: center">
        <img :src="previewUrl" style="max-width: 350px; max-height: 350px" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import axios from '@/utils/request'
import QRCode from 'qrcode'
import OpButtons from '@/components/common/OpButtons.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import SearchToolbar from '@/components/common/SearchToolbar.vue'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const queryParams = reactive({
  keyword: '',
  pageNum: 1,
  pageSize: 10
})

// 弹窗相关
const dialogVisible = ref(false)
const editId = ref(null)
const formRef = ref(null)
const formData = reactive({
  addressName: '',
  qrCode: '',
  sortOrder: 0
})
const formRules = {
  addressName: [{ required: true, message: '请输入地址名称', trigger: 'blur' }]
}

// 输入地址名称时自动生成二维码
let qrTimer = null
function onNameInput(val) {
  clearTimeout(qrTimer)
  if (!val || !val.trim()) {
    formData.qrCode = ''
    return
  }
  // 防抖 300ms
  qrTimer = setTimeout(async () => {
    try {
      // 二维码内容：JSON 格式，扫描后可解析获取地址信息
      const payload = JSON.stringify({
        type: 'patrol_address',
        name: val.trim(),
        id: editId.value || 'NEW'
      })
      const dataUrl = await QRCode.toDataURL(payload, {
        width: 200,
        margin: 2,
        color: { dark: '#000000', light: '#ffffff' }
      })
      formData.qrCode = dataUrl
    } catch (e) {
      console.error('生成二维码失败', e)
      formData.qrCode = ''
    }
  }, 300)
}

// 二维码预览
const qrPreviewVisible = ref(false)
const previewUrl = ref('')

async function fetchData() {
  loading.value = true
  try {
    const res = await axios.get('/web/institution/patrol-address/list', { params: queryParams })
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error('获取巡检地址失败', e)
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  editId.value = row ? row.addressId : null
  if (row) {
    formData.addressName = row.addressName || ''
    formData.qrCode = row.qrCode || ''
    formData.sortOrder = row.sortOrder || 0
    // 编辑时如果没有二维码，自动生成
    if (!row.qrCode && row.addressName) {
      onNameInput(row.addressName)
    }
  } else {
    formData.addressName = ''
    formData.qrCode = ''
    formData.sortOrder = 0
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      const data = { ...formData }
      if (editId.value) data.addressId = editId.value
      await axios.post('/web/institution/patrol-address', data)
      ElMessage.success(editId.value ? '编辑成功' : '新增成功')
      dialogVisible.value = false
      fetchData()
    } catch (e) {
      ElMessage.error('操作失败: ' + (e.response?.data?.message || e.message))
    }
  })
}

function handleDelete(row) {
  ElMessageBox.confirm(`确认删除「${row.addressName}」吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await axios.delete(`/web/institution/patrol-address/${row.addressId}`)
      ElMessage.success('删除成功')
      fetchData()
    } catch (e) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

function previewQr(url) {
  previewUrl.value = url
  qrPreviewVisible.value = true
}

const patrolActions = [
  { label: '编辑', icon: Edit, onClick: (row) => openDialog(row) },
  { label: '删除', type: 'danger', icon: Delete, onClick: (row) => handleDelete(row) }
]

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.patrol-address-page {
  width: 100%;
  padding: 16px 20px;
  box-sizing: border-box;
}
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
.qr-thumb {
  width: 50px;
  height: 50px;
  object-fit: contain;
  cursor: pointer;
  border: 1px solid #eee;
  border-radius: 4px;
}
.qr-placeholder {
  color: #c0c4cc;
}
.qr-auto-area {
  display: flex;
  align-items: center;
  gap: 16px;
}
.qr-generated {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}
.qr-preview-img {
  width: 120px;
  height: 120px;
  object-fit: contain;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  padding: 4px;
  background: #fff;
}
.qr-tip {
  font-size: 12px;
  color: #67c23a;
}
.qr-empty-hint {
  width: 120px;
  height: 120px;
  border: 1px dashed #c0c4cc;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 12px;
  text-align: center;
  padding: 8px;
  box-sizing: border-box;
  line-height: 1.5;
}
</style>
