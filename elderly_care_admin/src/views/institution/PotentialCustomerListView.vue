<template>
  <div class="potential-customer-page">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :model="query" inline>
        <el-form-item label="老人姓名：">
          <el-input v-model="query.elderlyName" placeholder="请输入老人姓名" clearable style="width:180px" />
        </el-form-item>
        <el-form-item label="身份证号：">
          <el-input v-model="query.idCardNo" placeholder="请输入身份证号" clearable style="width:200px" />
        </el-form-item>
        <el-form-item label="创建日期：">
          <el-date-picker v-model="query.createDate" type="date" placeholder="请选择" value-format="YYYY-MM-DD" clearable style="width:150px" />
        </el-form-item>
        <el-form-item label="状态：">
          <el-select v-model="query.status" placeholder="请选择" clearable style="width:120px">
            <el-option label="未签约" value="POTENTIAL" />
            <el-option label="预定中" value="RESERVED" />
            <el-option label="已入院" value="ADMITTED" />
          </el-select>
        </el-form-item>
      </el-form>
      <div class="search-btns">
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>&nbsp;查询
        </el-button>
        <el-button @click="handleReset">
          <el-icon><Refresh /></el-icon>&nbsp;重置
        </el-button>
      </div>
    </div>

    <!-- 操作栏 -->
    <div class="page-header">
      <el-button type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>&nbsp;新增潜在客户
      </el-button>
      <el-button plain @click="handleExcelImport">
        <el-icon><Upload /></el-icon>&nbsp;EXCEL导入
      </el-button>
    </div>

    <!-- 表格 -->
    <el-table :data="tableData" border stripe v-loading="loading" style="width:100%">
      <el-table-column type="index" label="序号" width="60" align="center" :index="(i) => (query.pageNum - 1) * query.pageSize + i + 1" />
      <el-table-column label="老人" min-width="150" align="center">
        <template #default="{ row }">
          <div class="elder-cell">
            <AvatarCell :name="row.elderlyName" :size="32" :hide-name="true" />
            <span class="elder-name">{{ row.elderlyName }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="性别" width="80" align="center">
        <template #default="{ row }">
          <el-tag :type="genderText(row) === '女' ? 'danger' : 'primary'" effect="light" round size="small">{{ genderText(row) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="身份证号" min-width="180" align="center">
        <template #default="{ row }">{{ formatIdCard(row.idCardNo) }}</template>
      </el-table-column>
      <el-table-column prop="sourceChannel" label="来源渠道" min-width="100" align="center" />
      <el-table-column label="创建日期" min-width="160" align="center">
        <template #default="{ row }">{{ $fmt(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.status)" effect="light" size="small">{{ statusMap[row.status] || row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="240" fixed="right" align="center">
        <template #default="{ row }">
          <OpButtons :row="row" :actions="customerActions" />
        </template>
      </el-table-column>
      <template #empty>
        <EmptyState description="暂无潜在客户" />
      </template>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[10,20,50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>

    <!-- ====== 新增/编辑弹窗 ====== -->
    <el-dialog
      v-model="formDialogVisible"
      :title="isEdit ? '编辑潜在客户' : '新增潜在客户'"
      width="720px"
      destroy-on-close
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="110px">
        <!-- 老人信息 -->
        <div class="dialog-section-title">老人信息</div>
        <el-form-item label="老人姓名：" prop="elderlyName">
          <el-input v-model="form.elderlyName" placeholder="请输入老人姓名" style="width:100%" />
        </el-form-item>
        <el-form-item label="老人性别：" prop="gender">
          <el-select v-model="form.gender" placeholder="请选择" style="width:100%">
            <el-option label="男" value="男" />
            <el-option label="女" value="女" />
          </el-select>
        </el-form-item>
        <el-form-item label="身份证号：" prop="idCardNo">
          <el-input v-model="form.idCardNo" placeholder="请输入老人身份证号" style="width:100%" />
        </el-form-item>
        <el-form-item label="老人状况：">
          <el-input v-model="form.elderlyCondition" type="textarea" :rows="2" placeholder="请输入老人状况" style="width:100%" />
        </el-form-item>

        <!-- 家属信息 -->
        <div class="dialog-section-title" style="margin-top:8px">
          <span>家属信息</span>
          <el-button type="primary" size="small" style="margin-left:12px" @click="handleAddFamily">新增家属</el-button>
        </div>
        <el-table :data="form.family" border stripe size="small" max-height="200" style="width:100%" v-if="form.family.length > 0">
          <el-table-column type="index" label="序号" width="50" align="center" />
          <el-table-column prop="name" label="姓名" min-width="80" align="center" />
          <el-table-column prop="gender" label="性别" width="60" align="center" />
          <el-table-column prop="phone" label="联系电话" min-width="110" align="center" />
          <el-table-column prop="relationship" label="与老人关系" min-width="90" align="center" />
          <el-table-column label="操作" width="120" fixed="right" align="center">
            <template #default="{ $index }">
              <el-button link type="primary" @click="editFamily($index)">编辑</el-button>
              <el-button link type="danger" @click="removeFamily($index)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div v-else style="color:#999;font-size:13px;padding:8px 0">暂无家属信息，点击上方按钮添加</div>

        <!-- 需求信息 -->
        <div class="dialog-section-title" style="margin-top:8px">需求信息</div>
        <el-form-item label="房间需求：">
          <el-input v-model="form.roomRequirement" type="textarea" :rows="2" placeholder="请输入房间需求" style="width:100%" />
        </el-form-item>
        <el-form-item label="意向需求：">
          <el-input v-model="form.intentionRequirement" type="textarea" :rows="2" placeholder="请输入意向需求" style="width:100%" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="formDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 新增/编辑家属子弹窗 -->
    <el-dialog v-model="familyDialogVisible" :title="familyEditIndex >= 0 ? '编辑家属' : '新增家属'" width="500px" append-to-body destroy-on-close :close-on-click-modal="false">
      <el-form :model="familyForm" label-width="100px" :rules="familyRules" ref="familyFormRef">
        <el-form-item label="姓名：" prop="name">
          <el-input v-model="familyForm.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="联系电话：" prop="phone">
          <el-input v-model="familyForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="身份证号：">
          <el-input v-model="familyForm.idCardNo" placeholder="请输入身份证号" />
        </el-form-item>
        <el-form-item label="与老人关系：" prop="relationship">
          <el-select v-model="familyForm.relationship" placeholder="请选择" style="width:100%">
            <el-option label="父子" value="父子" /><el-option label="父女" value="父女" />
            <el-option label="母子" value="母子" /><el-option label="母女" value="母女" />
            <el-option label="配偶" value="配偶" /><el-option label="兄弟姐妹" value="兄弟姐妹" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="性别：">
          <el-radio-group v-model="familyForm.gender">
            <el-radio value="男">男</el-radio><el-radio value="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="联系地址：">
          <el-input v-model="familyForm.address" placeholder="请输入联系地址" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="familyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmFamily">确定</el-button>
      </template>
    </el-dialog>

    <!-- 删除家属确认 -->
    <el-dialog v-model="deleteFamilyDialogVisible" title="删除确认" width="400px" append-to-body>
      <p>是否确认删除该家属？</p>
      <p class="delete-hint">删除后将不可恢复</p>
      <template #footer>
        <el-button @click="deleteFamilyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDeleteFamily">确定</el-button>
      </template>
    </el-dialog>

    <!-- ====== 详情弹窗 ====== -->
    <el-dialog v-model="detailDialogVisible" title="详情" width="680px" destroy-on-body append-to-body>
      <div v-loading="detailLoading">
        <!-- 状态标签 -->
        <div class="status-header">
          <span class="status-tag" :class="detailStatusClass">{{ statusMap[detail.status] || detail.status }}</span>
        </div>

        <!-- 老人信息 -->
        <div class="section-card">
          <div class="section-title"><span class="title-bar"></span>老人信息</div>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="老人姓名">{{ detail.elderlyName }}</el-descriptions-item>
            <el-descriptions-item label="老人性别">{{ detail.gender }}</el-descriptions-item>
            <el-descriptions-item label="身份证号">{{ detail.idCardNo }}</el-descriptions-item>
            <el-descriptions-item label="来源渠道">{{ detail.sourceChannel || '-' }}</el-descriptions-item>
            <el-descriptions-item label="创建日期">{{ $fmt(detail.createTime) }}</el-descriptions-item>
            <el-descriptions-item label="状态">{{ statusMap[detail.status] || detail.status }}</el-descriptions-item>
            <el-descriptions-item label="老人状况" :span="2">{{ detail.elderlyCondition || '-' }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 家属信息 -->
        <div class="section-card">
          <div class="section-title"><span class="title-bar"></span>家属信息</div>
          <el-table :data="detail.family || []" border stripe size="small" style="width:100%" v-if="detail.family && detail.family.length > 0">
            <el-table-column type="index" label="序号" width="50" align="center" />
            <el-table-column prop="name" label="姓名" min-width="80" align="center" />
            <el-table-column prop="gender" label="性别" width="60" align="center" />
            <el-table-column prop="idCardNo" label="身份证号码" min-width="140" align="center" />
            <el-table-column prop="phone" label="联系电话" min-width="110" align="center" />
            <el-table-column prop="address" label="联系地址" min-width="130" align="center" />
            <el-table-column prop="relationship" label="与老人关系" min-width="90" align="center" />
          </el-table>
          <div v-else style="color:#999;font-size:13px;padding:8px 0">暂无家属信息</div>
        </div>

        <!-- 需求信息 -->
        <div class="section-card">
          <div class="section-title"><span class="title-bar"></span>需求信息</div>
          <el-descriptions :column="1" border size="small">
            <el-descriptions-item label="房间需求">{{ detail.roomRequirement || '无要求' }}</el-descriptions-item>
            <el-descriptions-item label="意向需求">{{ detail.intentionRequirement || '无要求' }}</el-descriptions-item>
          </el-descriptions>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 删除确认弹窗 -->
    <el-dialog v-model="deleteDialogVisible" title="删除确认" width="420px" :close-on-click-modal="false">
      <p>是否删除潜在客户？</p>
      <p class="delete-hint">删除后将不可恢复</p>
      <template #footer>
        <el-button @click="deleteDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDelete">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { getDictLabel } from '@/utils/dict'
import { Search, Refresh, Plus, Upload, Edit, Delete, Document, ChatDotRound } from '@element-plus/icons-vue'
import {
  listPotentialCustomer, getPotentialCustomer,
  createPotentialCustomer, updatePotentialCustomer, deletePotentialCustomer
} from '@/api/institution'
import OpButtons from '@/components/common/OpButtons.vue'
import AvatarCell from '@/components/common/AvatarCell.vue'
import EmptyState from '@/components/common/EmptyState.vue'

const userStore = useUserStore()
const loading = ref(false)
const submitting = ref(false)
const tableData = ref([])
const total = ref(0)

// ===== 搜索 =====
const query = reactive({
  pageNum: 1,
  pageSize: 10,
  elderlyName: '',
  idCardNo: '',
  createDate: '',
  status: ''
})

const statusMap = {
  POTENTIAL: '未签约',
  RESERVED: '预定中',
  ADMITTED: '已入院'
}

const statusTagType = (status) => {
  if (status === 'ADMITTED') return 'success'
  if (status === 'RESERVED') return 'warning'
  return 'info'
}

const genderText = (row) => getDictLabel('gender', row.gender, row.gender)

const formatIdCard = (id) => {
  if (!id) return '-'
  const s = String(id)
  return s.length >= 10 ? s.replace(/^(.{6}).*(.{4})$/, '$1********$2') : s
}

function fixStatus(data) {
  if (!Array.isArray(data)) return data
  return data.map(item => {
    const reverseMap = { '未签约': 'POTENTIAL', '预定中': 'RESERVED', '已入院': 'ADMITTED' }
    if (item.status && reverseMap[item.status]) item.status = reverseMap[item.status]
    return item
  })
}

async function loadData() {
  loading.value = true
  try {
    const params = { ...query }
    if (!params.createDate) delete params.createDate
    if (!params.status) delete params.status
    const res = await listPotentialCustomer({ ...params, orgId: userStore.orgId })
    tableData.value = fixStatus(res.data?.records || [])
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.pageNum = 1
  loadData()
}

function handleReset() {
  query.elderlyName = ''
  query.idCardNo = ''
  query.createDate = ''
  query.status = ''
  query.pageNum = 1
  loadData()
}

// ===== 新增 / 编辑（弹窗） =====
const formDialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const formRef = ref(null)
const formRules = {
  elderlyName: [{ required: true, message: '请填写老人姓名', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择老人性别', trigger: 'change' }],
  idCardNo: [{ required: true, message: '请填写身份证号', trigger: 'blur' }]
}
const defaultForm = () => ({
  elderlyName: '', gender: '', idCardNo: '', elderlyCondition: '',
  roomRequirement: '', intentionRequirement: '', family: []
})
const form = reactive(defaultForm())

function handleCreate() {
  isEdit.value = false
  editId.value = null
  Object.assign(form, defaultForm())
  formDialogVisible.value = true
}

async function handleEdit(row) {
  isEdit.value = true
  editId.value = row.id
  Object.assign(form, defaultForm())
  try {
    const res = await getPotentialCustomer(row.id)
    const d = res.data
    form.elderlyName = d.elderlyName || ''
    form.gender = d.gender || ''
    form.idCardNo = d.idCardNo || ''
    form.elderlyCondition = d.elderlyCondition || ''
    form.roomRequirement = d.roomRequirement || ''
    form.intentionRequirement = d.intentionRequirement || ''
    form.family = d.family || []
  } catch (e) {
    ElMessage.error('加载客户数据失败')
    return
  }
  formDialogVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch { return }

  const data = {
    orgId: userStore.orgId,
    elderlyName: form.elderlyName,
    gender: form.gender,
    idCardNo: form.idCardNo,
    sourceChannel: '在线咨询',
    status: isEdit.value ? undefined : 'POTENTIAL',
    elderlyCondition: form.elderlyCondition,
    roomRequirement: form.roomRequirement,
    intentionRequirement: form.intentionRequirement,
    family: form.family
  }

  submitting.value = true
  try {
    if (isEdit.value) {
      await updatePotentialCustomer(editId.value, data)
      ElMessage.success('更新成功')
    } else {
      await createPotentialCustomer(data)
      ElMessage.success('创建成功')
    }
    formDialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error(isEdit.value ? '更新失败' : '创建失败')
  } finally {
    submitting.value = false
  }
}

// ===== 家属管理（子弹窗） =====
const familyDialogVisible = ref(false)
const familyEditIndex = ref(-1)
const familyFormRef = ref(null)
const familyForm = reactive({ name: '', gender: '男', idCardNo: '', phone: '', address: '', relationship: '' })
const familyRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  relationship: [{ required: true, message: '请选择与老人关系', trigger: 'change' }]
}

function resetFamilyForm() {
  Object.assign(familyForm, { name: '', gender: '男', idCardNo: '', phone: '', address: '', relationship: '' })
}

function handleAddFamily() {
  resetFamilyForm()
  familyEditIndex.value = -1
  familyDialogVisible.value = true
}

function editFamily(index) {
  const item = form.family[index]
  Object.assign(familyForm, { ...item })
  familyEditIndex.value = index
  familyDialogVisible.value = true
}

async function confirmFamily() {
  if (!familyFormRef.value) return
  try {
    await familyFormRef.value.validate()
  } catch { return }
  const data = { ...familyForm }
  if (familyEditIndex.value >= 0) {
    form.family[familyEditIndex.value] = data
  } else {
    form.family.push(data)
  }
  familyDialogVisible.value = false
}

const deleteFamilyDialogVisible = ref(false)
const deleteFamilyIndex = ref(-1)

function removeFamily(index) {
  deleteFamilyIndex.value = index
  deleteFamilyDialogVisible.value = true
}

function confirmDeleteFamily() {
  if (deleteFamilyIndex.value >= 0) {
    form.family.splice(deleteFamilyIndex.value, 1)
  }
  deleteFamilyDialogVisible.value = false
}

// ===== 详情（弹窗） =====
const detailDialogVisible = ref(false)
const detailLoading = ref(false)
const detail = ref({})

const detailStatusClass = computed(() => {
  const s = detail.value.status
  if (s === 'POTENTIAL') return 'tag-potential'
  if (s === 'RESERVED') return 'tag-reserved'
  return 'tag-admitted'
})

async function handleDetail(row) {
  detailDialogVisible.value = true
  detailLoading.value = true
  detail.value = {}
  try {
    const res = await getPotentialCustomer(row.id)
    detail.value = res.data || {}
  } catch (e) {
    ElMessage.error('加载详情失败')
  } finally {
    detailLoading.value = false
  }
}

// ===== 咨询登记（仍跳转独立页，内容较多） =====
function handleConsult(row) {
  // 咨询登记页面内容复杂（含回访时间线），保留为独立页
  window.location.href = `/institution/potential-customer/consult/${row.id}`
}

// ===== 删除 =====
const deleteDialogVisible = ref(false)
const deleteTarget = ref(null)

function handleDelete(row) {
  deleteTarget.value = row
  deleteDialogVisible.value = true
}

async function confirmDelete() {
  if (!deleteTarget.value) return
  try {
    await deletePotentialCustomer(deleteTarget.value.id)
    ElMessage.success('删除成功')
    deleteDialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error('删除失败')
  }
}

function handleExcelImport() {
  ElMessage.info('EXCEL导入功能开发中')
}

const customerActions = [
  { label: '编辑', icon: Edit, onClick: (row) => handleEdit(row) },
  { label: '详情', icon: Document, onClick: (row) => handleDetail(row) },
  { label: '咨询登记', icon: ChatDotRound, onClick: (row) => handleConsult(row) },
  { label: '删除', type: 'danger', icon: Delete, onClick: (row) => handleDelete(row) }
]

onMounted(loadData)
</script>

<style scoped>
.potential-customer-page { padding: 0; }
.search-bar {
  background: #fff; padding: 18px 20px; margin-bottom: 16px;
  border-radius: 10px; border: 1px solid #ebeef5; box-shadow: 0 1px 4px rgba(0,0,0,.04);
}
.search-bar .search-btns { margin-top: 12px; display: flex; gap: 10px; }
.page-header {
  background: #fff; padding: 14px 20px; margin-bottom: 16px;
  display: flex; gap: 10px; border-radius: 10px; border: 1px solid #ebeef5; box-shadow: 0 1px 4px rgba(0,0,0,.04);
}
.pagination-wrap {
  display: flex; justify-content: flex-end; padding: 16px 0;
}
.delete-hint { color: #999; font-size: 13px; margin-top: 6px; }
.elder-cell { display: flex; align-items: center; justify-content: center; gap: 10px; }
.elder-name { font-weight: 600; color: #303133; }

/* 弹窗内分区标题 */
.dialog-section-title {
  font-size: 14px; font-weight: 600; color: #303133;
  padding: 8px 0 12px; border-bottom: 1px solid #ebeef5;
  margin-bottom: 12px; display: flex; align-items: center;
}

/* 详情弹窗 */
.status-header { text-align: right; padding: 0 0 10px; }
.status-tag {
  display: inline-block; padding: 4px 16px; font-size: 15px; font-weight: bold;
  border-radius: 4px;
}
.tag-potential { color: #e6a23c; background: #fdf6ec; }
.tag-reserved { color: #409eff; background: #ecf5ff; }
.tag-admitted { color: #67c23a; background: #f0f9eb; }

.section-card {
  background: #fafafa; padding: 16px; margin-bottom: 14px; border-radius: 6px;
  border: 1px solid #ebeef5;
}
.section-title {
  font-size: 14px; font-weight: 600; color: #303133; margin-bottom: 12px;
  display: flex; align-items: center;
}
.title-bar {
  display: inline-block; width: 4px; height: 15px; background: #409eff;
  border-radius: 2px; margin-right: 8px;
}
</style>
