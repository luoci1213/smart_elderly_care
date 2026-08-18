<template>
  <div class="bed-change-page">
    <!-- 搜索 + 操作栏 -->
    <SearchToolbar>
      <template #left>
        <el-form :inline="true" :model="queryParams" class="search-form">
          <el-form-item label="老人姓名：">
            <el-input v-model="queryParams.elderlyName" placeholder="请输入" clearable style="width: 160px" />
          </el-form-item>
          <el-form-item label="身份证号码：">
            <el-input v-model="queryParams.idCard" placeholder="请输入" clearable style="width: 180px" />
          </el-form-item>
          <el-form-item label="性别：">
            <el-select v-model="queryParams.gender" placeholder="请选择" clearable style="width: 120px">
              <el-option label="男" value="男" />
              <el-option label="女" value="女" />
            </el-select>
          </el-form-item>
          <el-form-item label="审批状态：">
            <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 140px">
              <el-option label="待审批" :value="0" />
              <el-option label="待审核" :value="1" />
              <el-option label="审批驳回" :value="2" />
              <el-option label="审批拒绝" :value="3" />
            </el-select>
          </el-form-item>
        </el-form>
      </template>
      <template #right>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
        <el-button type="primary" :icon="Plus" @click="openDialog()">新增床位更换申请</el-button>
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
        <el-table-column prop="elderlyName" label="老人姓名" min-width="120" align="center">
          <template #default="{ row }">
            <AvatarCell :name="row.elderlyName" :src="getAvatar(row.elderlyName)" />
          </template>
        </el-table-column>
        <el-table-column prop="gender" label="性别" width="60" align="center" />
        <el-table-column prop="idCard" label="身份证号码" min-width="170" align="center" />
        <el-table-column prop="originalBed" label="原床位" min-width="90" align="center" />
        <el-table-column prop="targetBed" label="更换后床位" min-width="110" align="center" />
        <el-table-column prop="applicantName" label="申请人" min-width="90" align="center" />
        <el-table-column label="申请日期" min-width="120" align="center" >
              <template #default="{ row }">{{ $fmt(row.applyDate) }}</template>
            </el-table-column>
        <el-table-column prop="status" label="状态" min-width="100" align="center">
          <template #default="{ row }">
            <span :class="'status-' + row.status">{{ statusText(row.status) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template #default="{ row }">
            <OpButtons :row="row" :actions="bedActions" />
          </template>
        </el-table-column>
        <template #empty>
          <EmptyState description="暂无床位更换申请" />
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
      :title="editId ? '编辑床位更换申请' : '新增床位更换申请'"
      width="540px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="老人：" prop="elderlyId">
          <el-select v-model="formData.elderlyId" placeholder="请选择" filterable style="width: 100%">
            <el-option
              v-for="e in elderlyOptions"
              :key="e.elderlyId"
              :label="e.elderlyName + ' (' + e.idCard + ')'"
              :value="e.elderlyId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="原床号位：">
          <el-input v-model="formData.originalBed" disabled style="width: 100%" />
        </el-form-item>
        <el-form-item label="更换后床号位：" prop="toBedId">
          <el-select v-model="formData.toBedId" placeholder="请选择" filterable style="width: 100%">
            <el-option
              v-for="b in bedOptions"
              :key="b.bedId"
              :label="b.bedNo"
              :value="b.bedId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="变更原因：" prop="reason">
          <el-input
            v-model="formData.reason"
            type="textarea"
            :rows="4"
            placeholder=""
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { listBedChanges, saveBedChange, listElderly, listBeds } from '@/api/institution'
import { ElMessage } from 'element-plus'
import { Plus, View, Edit } from '@element-plus/icons-vue'
import SearchToolbar from '@/components/common/SearchToolbar.vue'
import AvatarCell from '@/components/common/AvatarCell.vue'
import OpButtons from '@/components/common/OpButtons.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { getAvatar } from '@/utils/avatar'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const editId = ref(null)
const formRef = ref(null)

const queryParams = reactive({
  elderlyName: '',
  idCard: '',
  gender: '',
  status: '',
  pageNum: 1,
  pageSize: 10,
  orgId: 1
})

const formData = reactive({
  elderlyId: '',
  originalBed: '',
  toBedId: '',
  reason: ''
})

const formRules = {
  elderlyId: [{ required: true, message: '请选择老人', trigger: 'change' }],
  toBedId: [{ required: true, message: '请选择更换后床位', trigger: 'change' }],
  reason: [{ required: true, message: '请填写变更原因', trigger: 'blur' }]
}

// 老人选项（用于弹窗下拉）
const elderlyOptions = ref([])
// 床位选项
const bedOptions = ref([])

function statusText(status) {
  const map = { 0: '待审批', 1: '待审核', 2: '审批驳回', 3: '审批拒绝' }
  return map[status] || '未知'
}

async function fetchData() {
  loading.value = true
  try {
    const res = await listBedChanges(queryParams)
    tableData.value = res.data?.list || res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error('获取床位更换记录失败', e)
  } finally {
    loading.value = false
  }
}

async function loadElderlyOptions() {
  try {
    const res = await listElderly({ pageSize: 200 })
    elderlyOptions.value = res.data?.list || res.data?.records || []
  } catch (e) {
    console.error('获取老人列表失败', e)
  }
}

async function loadBedOptions() {
  try {
    const res = await listBeds({ pageSize: 200 })
    bedOptions.value = res.data?.list || res.data?.records || []
  } catch (e) {
    console.error('获取床位列表失败', e)
  }
}

function handleSearch() {
  queryParams.pageNum = 1
  fetchData()
}

function handleReset() {
  queryParams.elderlyName = ''
  queryParams.idCard = ''
  queryParams.gender = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  fetchData()
}

function openDialog(row) {
  editId.value = row ? row.changeId : null
  if (row) {
    formData.elderlyId = row.elderlyId
    formData.originalBed = row.originalBed
    // 编辑模式：优先使用后端返回的 toBedId，否则从床号反查
    formData.toBedId = row.toBedId || ''
    if (!formData.toBedId && row.targetBed) {
      const matched = bedOptions.value.find(b => b.bedNo === row.targetBed)
      formData.toBedId = matched ? matched.bedId : ''
    }
    formData.reason = row.reason || ''
  } else {
    formData.elderlyId = ''
    formData.originalBed = ''
    formData.toBedId = ''
    formData.reason = ''
  }
  dialogVisible.value = true
}

// 选择老人后自动填充原床位
watch(() => formData.elderlyId, async (val) => {
  if (!val) return
  const selected = elderlyOptions.value.find(e => e.elderlyId === val)
  if (selected) {
    formData.originalBed = selected.bedNo || selected.bedNumber || (selected.building ? selected.building + '-' + selected.roomNo + '-' + selected.bedNo : '')
  }
})

async function handleSubmit() {
  try {
    await formRef.value.validate()
  } catch { return }

  try {
    const data = {
      elderlyId: formData.elderlyId,
      toBedId: formData.toBedId,
      reason: formData.reason
    }
    if (editId.value) {
      data.changeId = editId.value
    }
    await saveBedChange(data)
    ElMessage.success(editId.value ? '修改成功' : '提交成功')
    dialogVisible.value = false
    fetchData()
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

function viewDetail(row) {
  ElMessage.info('查看详情功能开发中 - 申请编号: ' + (row.changeId || row.id))
}

const bedActions = [
  { label: '查看详情', icon: View, onClick: (row) => viewDetail(row) },
  { label: '编辑', icon: Edit, onClick: (row) => openDialog(row) }
]

onMounted(() => {
  fetchData()
  loadElderlyOptions()
  loadBedOptions()
})
</script>

<style scoped>
.bed-change-page {
  width: 100%;
  padding: 16px 20px;
  box-sizing: border-box;
}
.search-form .el-form-item {
  margin-bottom: 12px;
}
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
.status-0 { color: #e6a23c; font-weight: 500; }
.status-1 { color: #409eff; font-weight: 500; }
.status-2 { color: #f56c6c; font-weight: 500; }
.status-3 { color: #909399; font-weight: 500; }
</style>
