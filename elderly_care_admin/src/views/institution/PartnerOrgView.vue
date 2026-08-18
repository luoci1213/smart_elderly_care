<template>
  <div class="partner-org-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <div class="search-item">
        <span class="search-label">合作组织</span>
        <el-input v-model="queryParams.orgName" placeholder="请输入" clearable style="width: 200px" @keyup.enter="handleQuery" />
      </div>
      <div class="search-item">
        <span class="search-label">组织类型</span>
        <el-select v-model="queryParams.orgType" placeholder="请选择" clearable style="width: 160px">
          <el-option v-for="t in orgTypeOptions" :key="t" :label="t" :value="t" />
        </el-select>
      </div>
      <el-button type="primary" @click="handleQuery">查询</el-button>
      <el-button @click="resetQuery">重置</el-button>
    </div>

    <!-- 操作按钮 -->
    <div class="action-bar">
      <el-button type="primary" @click="handleAdd">新增合作组织</el-button>
      <el-button @click="showPointsDialog">积分奖励设置</el-button>
    </div>

    <!-- 表格 -->
    <el-table :data="tableData" stripe border v-loading="loading" style="width: 100%"
      :header-cell-style="{ background: '#fafafa', color: '#333', fontWeight: 500 }"
      :cell-style="{ color: '#333' }">
      <el-table-column type="index" label="序号" width="60" align="center"
        :index="(i) => (queryParams.pageNum - 1) * queryParams.pageSize + i + 1" />
      <el-table-column prop="orgName" label="合作组织" min-width="180" show-overflow-tooltip />
      <el-table-column prop="orgType" label="组织类型" min-width="110" align="center" />
      <el-table-column prop="contactName" label="联系人" min-width="90" align="center" />
      <el-table-column prop="contactPhone" label="联系方式" min-width="130" align="center" />
      <el-table-column prop="referralCount" label="推荐人次" min-width="90" align="center">
        <template #default="{ row }">
          <span class="link-num">{{ row.referralCount }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="points" label="推荐积分" min-width="90" align="center">
        <template #default="{ row }">
          <span class="link-num">{{ row.points }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="110" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
          <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-wrapper">
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchData"
        @current-change="fetchData"
      />
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑合作组织' : '新增合作组织'" width="500px" destroy-on-close @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="90px">
        <el-form-item label="合作组织" prop="orgName">
          <el-input v-model="form.orgName" placeholder="请输入组织名称" maxlength="50" />
        </el-form-item>
        <el-form-item label="组织类型" prop="orgType">
          <el-select v-model="form.orgType" placeholder="请选择" style="width: 100%">
            <el-option v-for="t in orgTypeOptions" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系人" prop="contactName">
          <el-input v-model="form.contactName" placeholder="请输入联系人姓名" maxlength="30" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="form.contactPhone" placeholder="请输入联系电话" maxlength="20" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 积分奖励设置弹窗 -->
    <el-dialog v-model="pointsDialogVisible" title="积分奖励设置" width="440px" destroy-on-close>
      <el-form :model="pointsForm" label-width="90px">
        <el-form-item label="积分奖励" required>
          <el-input v-model.number="pointsForm.pointsPerReferral" placeholder="积分/人" style="width: 200px" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pointsDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSavePoints">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listPartnerOrgs, savePartnerOrg, updatePartnerOrg, deletePartnerOrg, setPointsPerReferral } from '@/api/institution'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const pointsDialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  orgName: '',
  orgType: ''
})

const orgTypeOptions = ['医院', '体检中心', '药品公益', '康健器具商']

const form = reactive({
  partnerOrgId: null,
  orgName: '',
  orgType: '',
  contactName: '',
  contactPhone: ''
})

const pointsForm = reactive({
  pointsPerReferral: null
})

const formRules = {
  orgName: [{ required: true, message: '请输入组织名称', trigger: 'blur' }],
  orgType: [{ required: true, message: '请选择组织类型', trigger: 'change' }],
  contactName: [{ required: true, message: '请输入联系人姓名', trigger: 'blur' }],
  contactPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
}

function fetchData() {
  loading.value = true
  listPartnerOrgs(queryParams).then(res => {
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  }).finally(() => { loading.value = false })
}

function handleQuery() {
  queryParams.pageNum = 1
  fetchData()
}

function resetQuery() {
  queryParams.orgName = ''
  queryParams.orgType = ''
  handleQuery()
}

function handleAdd() {
  isEdit.value = false
  Object.assign(form, { partnerOrgId: null, orgName: '', orgType: '', contactName: '', contactPhone: '' })
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  Object.assign(form, {
    partnerOrgId: row.partnerOrgId,
    orgName: row.orgName,
    orgType: row.orgType,
    contactName: row.contactName,
    contactPhone: row.contactPhone
  })
  dialogVisible.value = true
}

function handleSubmit() {
  formRef.value?.validate(valid => {
    if (!valid) return
    const action = isEdit.value ? updatePartnerOrg(form.partnerOrgId, form) : savePartnerOrg(form)
    action.then(() => {
      ElMessage.success(isEdit.value ? '编辑成功' : '新增成功')
      dialogVisible.value = false
      fetchData()
    })
  })
}

function handleDelete(row) {
  ElMessageBox.confirm(`确认删除「${row.orgName}」？`, '提示', { type: 'warning' }).then(() => {
    deletePartnerOrg(row.partnerOrgId).then(() => {
      ElMessage.success('删除成功')
      fetchData()
    })
  }).catch(() => {})
}

function showPointsDialog() {
  pointsForm.pointsPerReferral = null
  pointsDialogVisible.value = true
}

function handleSavePoints() {
  if (!pointsForm.pointsPerReferral || pointsForm.pointsPerReferral <= 0) {
    ElMessage.warning('请输入有效的积分奖励值')
    return
  }
  setPointsPerReferral(pointsForm).then(() => {
    ElMessage.success('设置成功')
    pointsDialogVisible.value = false
  })
}

function resetForm() {
  formRef.value?.resetFields()
}

onMounted(fetchData)
</script>

<style scoped>
.partner-org-container { padding: 16px; }

.search-bar {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 18px 24px;
  background: #fff;
  border-radius: 4px;
  margin-bottom: 16px;
}
.search-item {
  display: flex;
  align-items: center;
  gap: 8px;
}
.search-label {
  font-size: 14px;
  color: #606266;
  white-space: nowrap;
}

.action-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

/* 推荐人次/积分 蓝色数字 */
.link-num {
  color: #409eff;
  font-weight: 500;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
  padding: 10px 0;
}
</style>
