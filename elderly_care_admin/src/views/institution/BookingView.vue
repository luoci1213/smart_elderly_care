<template>
  <CommonPage :breadcrumb="[{ title: '预定登记' }]" :show-table="false">
    <!-- 搜索工具栏 -->
    <SearchToolbar @search="handleSearch" @reset="handleReset">
      <el-form-item label="老人姓名：">
        <el-input v-model="query.elderlyName" placeholder="请输入" clearable style="width: 200px" />
      </el-form-item>
      <el-form-item label="身份证号码：">
        <el-input v-model="query.idCard" placeholder="请输入" clearable style="width: 220px" />
      </el-form-item>
      <el-form-item label="预定床位：">
        <el-select v-model="query.bedId" placeholder="请选择" clearable style="width: 160px">
          <el-option v-for="b in bedOptions" :key="b.bedId || b.id" :label="b.bedNo || b.name" :value="b.bedId || b.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="预定状态：">
        <el-select v-model="query.status" placeholder="请选择" clearable style="width: 140px">
          <el-option label="待提交" value="PENDING" />
          <el-option label="已提交" value="SUBMITTED" />
          <el-option label="已确认" value="CONFIRMED" />
          <el-option label="已取消" value="CANCELLED" />
          <el-option label="已完成" value="COMPLETED" />
        </el-select>
      </el-form-item>
    </SearchToolbar>

    <!-- 新增按钮 -->
    <div class="table-toolbar">
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>&nbsp;新增预定
      </el-button>
    </div>

    <!-- 表格 -->
    <div class="table-wrap">
      <el-table :data="tableData" border stripe class="booking-table" v-loading="loading" :header-cell-class-name="'booking-th'">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column label="头像" width="70" align="center">
          <template #default="{ row }">
            <AvatarCell :name="row.elderlyName" :avatar="row.elderlyAvatar || row.avatar" :size="36" :hide-name="true" />
          </template>
        </el-table-column>
        <el-table-column prop="elderlyName" label="老人姓名" min-width="90" />
        <el-table-column label="性别" width="70" align="center">
          <template #default="{ row }">{{ genderText(row.gender) }}</template>
        </el-table-column>
        <el-table-column prop="idCard" label="身份证号" min-width="170" />
        <el-table-column prop="bookerName" label="预定人姓名" min-width="100" />
        <el-table-column prop="bookerPhone" label="联系电话" width="130" />
        <el-table-column prop="relationship" label="与老人关系" width="100" align="center" />
        <el-table-column label="状态" width="110" align="center">
          <template #default="{ row }">
            <span class="status-text">{{ statusLabel(row) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" min-width="260" align="center">
          <template #default="{ row }">
            <div class="op-btns">
              <!-- 预定待提交：编辑、提交预定、删除 -->
              <template v-if="isPending(row)">
                <el-button size="small" type="primary" text @click="handleEdit(row)">编辑</el-button>
                <el-button size="small" type="primary" text @click="handleSubmitBooking(row)">提交预定</el-button>
                <el-button size="small" type="danger" text @click="handleDelete(row)">删除</el-button>
              </template>
              <!-- 预定中：转入院、取消预定 -->
              <template v-else-if="isActive(row)">
                <el-button size="small" type="success" text @click="handleCheckIn(row)">转入院</el-button>
                <el-button size="small" type="warning" text @click="handleCancel(row)">取消预定</el-button>
              </template>
              <!-- 已取消：删除 -->
              <template v-else>
                <el-button size="small" type="danger" text @click="handleDelete(row)">删除</el-button>
              </template>
              <!-- 通用：详情 -->
              <el-button size="small" type="primary" text @click="handleDetail(row)">详情</el-button>
            </div>
          </template>
        </el-table-column>
        <template #empty>
          <EmptyState description="暂无预定记录" />
        </template>
      </el-table>

      <!-- 分页 -->
      <div class="pager">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </div>

    <!-- ====== 选择老人弹窗（新增预定唯一入口） ====== -->
    <el-dialog v-model="pickerVisible" title="选择老人" width="720px" append-to-body destroy-on-close @open="loadPickerData">
      <div class="picker-search">
        <el-input v-model="pickerQuery.elderlyName" placeholder="姓名" clearable style="width: 160px" @keyup.enter="loadPickerData" />
        <el-input v-model="pickerQuery.idCard" placeholder="身份证号" clearable style="width: 200px" @keyup.enter="loadPickerData" />
        <el-button type="primary" @click="loadPickerData">查询</el-button>
        <el-button @click="resetPicker">重置</el-button>
      </div>

      <el-table :data="pickerData" border size="small" max-height="400" class="picker-table" v-loading="pickerLoading">
        <el-table-column label="头像" width="60" align="center">
          <template #default="{ row }">
            <AvatarCell :avatar="row.avatar" :size="32" :hide-name="true" />
          </template>
        </el-table-column>
        <el-table-column prop="elderlyName" label="姓名" min-width="90" />
        <el-table-column label="性别" width="70" align="center">
          <template #default="{ row }">{{ genderText(row.gender) }}</template>
        </el-table-column>
        <el-table-column prop="idCard" label="身份证号" min-width="170" />
        <el-table-column label="操作" width="100" align="center">
          <template #default="{ row }">
            <el-button
              :type="pickedIds.has(row.elderlyId) ? 'danger' : 'primary'"
              size="small"
              plain
              @click="togglePick(row)"
            >{{ pickedIds.has(row.elderlyId) ? '取消选择' : '选择' }}</el-button>
          </template>
        </el-table-column>
      </el-table>

      <template #footer>
        <el-button @click="pickerVisible = false">取消</el-button>
      </template>
    </el-dialog>

    <!-- ====== 编辑预定弹窗 ====== -->
    <el-dialog v-model="editVisible" title="编辑预定" width="540px" append-to-body @closed="resetEditForm">
      <el-form ref="editFormRef" :model="editForm" :rules="editRules" label-width="110px">
        <el-form-item label="老人">
          <div class="edit-elder">{{ editForm.elderlyName }}（{{ genderText(editForm.gender) }} · {{ editForm.idCard }}）</div>
        </el-form-item>
        <el-form-item label="床位" prop="bedId">
          <el-select v-model="editForm.bedId" placeholder="请选择床位" style="width:100%">
            <el-option v-for="b in bedOptions" :key="b.bedId || b.id" :label="b.bedNo || (b.bedId || b.id)" :value="b.bedId || b.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="预定人姓名" prop="bookerName">
          <el-input v-model="editForm.bookerName" placeholder="请输入预定人姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="bookerPhone">
          <el-input v-model="editForm.bookerPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="与老人关系" prop="relationship">
          <el-input v-model="editForm.relationship" placeholder="如：子女、配偶" />
        </el-form-item>
        <el-form-item label="起始日期" prop="startDate">
          <el-date-picker v-model="editForm.startDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width:100%" />
        </el-form-item>
        <el-form-item label="预定月数" prop="durationMonths">
          <el-input-number v-model="editForm.durationMonths" :min="1" :max="120" style="width:100%" />
        </el-form-item>
        <el-form-item label="定金金额" prop="depositAmount">
          <el-input-number v-model="editForm.depositAmount" :min="0" :precision="2" :step="100" style="width:100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="editLoading" @click="submitEdit">保存</el-button>
      </template>
    </el-dialog>

    <!-- ====== 删除确认弹窗 ====== -->
    <el-dialog v-model="deleteDialogVisible" title="删除确认" width="400px" append-to-body>
      <div class="delete-confirm-content">
        <p class="delete-confirm-title">{{ deleteDialogTitle }}</p>
        <p class="delete-confirm-sub">删除后将不可恢复</p>
      </div>
      <template #footer>
        <el-button @click="deleteDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDelete">确定</el-button>
      </template>
    </el-dialog>

    <!-- ====== 取消预定确认弹窗 ====== -->
    <el-dialog v-model="cancelDialogVisible" title="取消预定确认" width="400px" append-to-body>
      <div class="delete-confirm-content">
        <p class="delete-confirm-title">是否确认取消预定</p>
        <p class="delete-confirm-sub">取消后将不可恢复</p>
      </div>
      <template #footer>
        <el-button @click="cancelDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmCancel">确定</el-button>
      </template>
    </el-dialog>
  </CommonPage>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import CommonPage from '@/components/common/CommonPage.vue'
import SearchToolbar from '@/components/common/SearchToolbar.vue'
import OpButtons from '@/components/common/OpButtons.vue'
import AvatarCell from '@/components/common/AvatarCell.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { listBeds, listElderly, saveBooking, deleteBooking, updateBooking, listBookings, submitBooking, cancelBooking } from '@/api/institution'

const router = useRouter()
const loading = ref(false)
const submitting = ref(false)
const tableData = ref([])
const total = ref(0)

// ===== 搜索 =====
const query = reactive({
  elderlyName: '',
  idCard: '',
  bedId: '',
  status: '',
  pageNum: 1,
  pageSize: 10
})
const bedOptions = ref([])

// ===== 选择老人弹窗 =====
const pickerVisible = ref(false)
const pickerLoading = ref(false)
const pickerData = ref([])
const pickerQuery = reactive({ elderlyName: '', idCard: '' })
const pickedIds = ref(new Set())  // 已选择的老人ID集合
const allocatedBedIds = ref(new Set())  // 本次弹窗已分配的床位ID

// ===== 删除 / 取消 =====
const deleteDialogVisible = ref(false)
const cancelDialogVisible = ref(false)
const deleteTarget = ref(null)
const deleteDialogTitle = ref('')

// ===== 编辑预定 =====
const editVisible = ref(false)
const editLoading = ref(false)
const editFormRef = ref(null)
const editForm = reactive({
  id: '',
  elderlyId: '',
  elderlyName: '',
  gender: '',
  idCard: '',
  bedId: '',
  bookerName: '',
  bookerPhone: '',
  relationship: '',
  startDate: '',
  durationMonths: 6,
  depositAmount: 0
})
const editRules = {
  bookerName: [{ required: true, message: '请输入预定人姓名', trigger: 'blur' }],
  bookerPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  relationship: [{ required: true, message: '请输入与老人关系', trigger: 'blur' }],
  bedId: [{ required: true, message: '请选择床位', trigger: 'change' }]
}
const resetEditForm = () => {
  editFormRef.value?.resetFields()
  Object.assign(editForm, {
    id: '', elderlyId: '', elderlyName: '', gender: '', idCard: '',
    bedId: '', bookerName: '', bookerPhone: '', relationship: '',
    startDate: '', durationMonths: 6, depositAmount: 0
  })
}

// ===== 方法 =====
const genderText = (g) => {
  if (g === 'M' || g === '男') return '男'
  if (g === 'F' || g === '女') return '女'
  return g || '-'
}

// 状态判断：status 可能是字符串、真数组、或 "['PENDING']" 这种类数组字符串
const getStatusVal = (row) => {
  const s = row.status
  if (!s) return ''
  if (Array.isArray(s)) return s[0] || ''
  const str = String(s).trim()
  // 处理 "['PENDING']" 或 '["PENDING"]' 格式
  if (str.startsWith('[') && str.endsWith(']')) {
    const m = str.match(/['"]?(\w+)['"]?\]/)
    return m ? m[1] : str
  }
  return str
}
const isPending = (row) => getStatusVal(row) === 'PENDING' || getStatusVal(row) === '预定待提交'
const isCancelled = (row) => getStatusVal(row) === 'CANCELLED' || getStatusVal(row) === '已取消'
const isActive = (row) => !isPending(row) && !isCancelled(row)  // 其余所有状态归为「预定中」
// 状态中文显示（只有3种）
const statusLabel = (row) => {
  if (isPending(row)) return '预定待提交'
  if (isCancelled(row)) return '已取消'
  return '预定中'
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await listBookings({ ...query })
    if (res.code === 200) {
      tableData.value = res.data?.list || []
      total.value = res.data?.total || 0
    }
  } catch (e) { /* handled by interceptor */ }
  finally { loading.value = false }
}

const loadBedOptions = async () => {
  try {
    const res = await listBeds({ pageNum: 1, pageSize: 999 })
    if (res.code === 200) {
      bedOptions.value = res.data?.list || []
    }
  } catch (e) { /* ignore */ }
}

const handleSearch = () => {
  query.pageNum = 1
  loadData()
}

const handleReset = () => {
  query.elderlyName = ''
  query.idCard = ''
  query.bedId = ''
  query.status = ''
  query.pageNum = 1
  query.pageSize = 10
  loadData()
}

// ---- 新增：直接弹选择老人 ----
const handleAdd = async () => {
  pickerQuery.elderlyName = ''
  pickerQuery.idCard = ''
  // 用全量预定记录初始化已选中的老人ID（不依赖当前分页，避免漏掉非当前页的记录）
  const existingIds = new Set()
  try {
    const res = await listBookings({ pageNum: 1, pageSize: 999 })
    if (res.code === 200) {
      for (const b of (res.data?.list || [])) {
        if (b.elderlyId) existingIds.add(b.elderlyId)
      }
    }
  } catch (e) { /* ignore */ }
  pickedIds.value = existingIds
  allocatedBedIds.value = new Set()
  pickerVisible.value = true
}

// ---- 详情 ----
const handleDetail = (row) => {
  router.push({ path: `/institution/booking/detail/${row.bookingId}` })
}

// ---- 提交预定 ----
const handleSubmitBooking = async (row) => {
  try {
    await ElMessageBox.confirm(`确认提交「${row.bookerName}」的预定？`, '提交预定', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'info' })
  } catch { return }

  try {
    await submitBooking(row.bookingId)
    ElMessage.success('提交成功')
    loadData()
  } catch (e) { /* handled by interceptor */ }
}

// ---- 编辑：打开编辑弹窗 ----
const handleEdit = (row) => {
  Object.assign(editForm, {
    id: row.id ?? row.bookingId,
    elderlyId: row.elderlyId,
    elderlyName: row.elderlyName,
    gender: row.gender,
    idCard: row.idCard,
    bedId: row.bedId,
    bookerName: row.bookerName,
    bookerPhone: row.bookerPhone,
    relationship: row.relationship,
    startDate: row.startDate,
    durationMonths: row.durationMonths ?? 6,
    depositAmount: row.depositAmount ?? 0
  })
  if (!bedOptions.value.length) loadBedOptions()
  editVisible.value = true
}

const submitEdit = async () => {
  try {
    await editFormRef.value.validate()
  } catch { return }
  editLoading.value = true
  try {
    const payload = {
      id: editForm.id,
      bookingId: editForm.id,
      elderlyId: editForm.elderlyId,
      elderlyName: editForm.elderlyName,
      gender: editForm.gender,
      idCard: editForm.idCard,
      bedId: editForm.bedId,
      bookerName: editForm.bookerName,
      bookerPhone: editForm.bookerPhone,
      relationship: editForm.relationship,
      startDate: editForm.startDate,
      durationMonths: editForm.durationMonths,
      depositAmount: editForm.depositAmount
    }
    const res = await updateBooking(payload)
    if (res.code === 200) {
      ElMessage.success('保存成功')
      editVisible.value = false
      loadData()
    } else {
      ElMessage.error(res.msg || '保存失败')
    }
  } catch (e) { /* handled by interceptor */ }
  finally { editLoading.value = false }
}

// ---- 转入院 ----
const handleCheckIn = async (row) => {
  try {
    await ElMessageBox.confirm(`确认将「${row.bookerName}」的预定转入院？`, '转入院确认', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'success' })
  } catch { return }
  try {
    await updateBooking({ ...row, status: 'CONFIRMED' })
    ElMessage.success('已转入院')
    loadData()
  } catch (e) { /* handled by interceptor */ }
}

// ---- 取消预定 ----
const handleCancel = (row) => {
  deleteTarget.value = { type: 'cancel', payload: row }
  deleteDialogTitle.value = `是否取消「${row.bookerName}」的预定？`
  cancelDialogVisible.value = true
}

// ---- 删除 ----
const handleDelete = (row) => {
  deleteTarget.value = { type: 'booking', payload: row }
  deleteDialogTitle.value = `是否删除该预定记录？`
  deleteDialogVisible.value = true
}

const confirmDelete = async () => {
  const t = deleteTarget.value
  if (!t) return
  if (t.type === 'booking') {
    try {
      await deleteBooking(t.payload.bookingId)
      ElMessage.success('删除成功')
      loadData()
    } catch (e) { /* handled by interceptor */ }
  }
  deleteDialogVisible.value = false
  deleteTarget.value = null
}

const confirmCancel = async () => {
  const t = deleteTarget.value
  if (!t || t.type !== 'cancel') return
  try {
    await updateBooking({ ...t.payload, status: 'CANCELLED' })
    ElMessage.success('已取消预定')
    loadData()
  } catch (e) { /* handled by interceptor */ }
  cancelDialogVisible.value = false
  deleteTarget.value = null
}

// ---- 选择老人弹窗 ----
const loadPickerData = async () => {
  pickerLoading.value = true
  try {
    const res = await listElderly({ ...pickerQuery, pageNum: 1, pageSize: 50 })
    if (res.code === 200) {
      pickerData.value = res.data?.list || []
    }
  } catch (e) { /* ignore */ }
  finally { pickerLoading.value = false }
}

const resetPicker = () => {
  pickerQuery.elderlyName = ''
  pickerQuery.idCard = ''
  loadPickerData()
}

// 根据老人姓名生成家属名（取姓 + 常见名）
const genFamilyName = (elderlyName) => {
  if (!elderlyName) return '未填写'
  const surname = elderlyName.charAt(0)
  const givenPool = ['建国', '秀英', '志强', '丽华', '晓东', '美玲', '伟', '芳', '俊杰', '玉兰', '强', '燕']
  const given = givenPool[Math.floor(Math.random() * givenPool.length)]
  return surname + given
}

// 选择/取消选择：选中则添加预定，再点则删除预定；弹窗不关闭
const togglePick = async (row) => {
  const eid = row.elderlyId
  if (pickedIds.value.has(eid)) {
    // 取消选择 → 删除该老人的预定记录
    try {
      // 找到该老人对应的预定记录ID
      const targetRow = tableData.value.find(r => r.elderlyId === eid)
      if (targetRow) {
        await deleteBooking(targetRow.bookingId)
        pickedIds.value.delete(eid)
        ElMessage.success('已取消 ' + (row.elderlyName || '老人') + ' 的预定')
        loadData()
      }
    } catch (e) { /* handled by interceptor */ }
    } else {
      // 选择 → 添加预定记录
      try {
        // 自动分配空闲床位（status=AVAILABLE 且未关联老人，且本次未分配过）
        const availBeds = bedOptions.value.filter(b => b.status === 'AVAILABLE' && !b.currentElderlyId && !allocatedBedIds.value.has(b.bedId || b.id))
        const defaultBed = availBeds[0] || bedOptions.value[0]
        const submitData = {
          elderlyId: eid,
          elderlyName: row.elderlyName,
          gender: row.gender,
          idCard: row.idCard,
          bookerName: genFamilyName(row.elderlyName),
          bookerPhone: row.idCard ? ('13' + String(row.idCard).slice(-8)) : '13800000000',
          relationship: '子女',
          bedId: defaultBed ? (defaultBed.bedId || defaultBed.id) : '',
          startDate: new Date().toISOString().slice(0, 10),
          durationMonths: 6,
          depositAmount: 0,
        status: 'PENDING'
      }
      const res = await saveBooking(submitData)
      if (res.code === 200) {
        pickedIds.value.add(eid)
        // 记录本次已分配的床位，避免同一弹窗会话内重复分配
        if (defaultBed) allocatedBedIds.value.add(defaultBed.bedId || defaultBed.id)
        ElMessage.success('已添加 ' + (row.elderlyName || '老人') + ' 的预定，床位 ' + (defaultBed?.bedNo || '-'))
        loadData()
      } else {
        ElMessage.error(res.msg || '添加失败')
      }
    } catch (e) { /* handled by interceptor */ }
  }
}

onMounted(() => {
  loadData()
  loadBedOptions()
})
</script>

<style scoped lang="scss">
.table-toolbar { margin-bottom: 12px; }
.table-wrap { margin-top: 4px; }
.booking-table { border-radius: 10px; overflow: hidden; }
.booking-th { background: #f5f7fa !important; color: #303133; font-weight: 600; }
.status-text { font-size: 14px; font-weight: 600; color: #303133; }
.pager { margin-top: 16px; display: flex; justify-content: flex-end; }

/* 选择老人弹窗 */
.picker-search {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}
.picker-table { margin-bottom: 0; }

/* 删除确认 */
.delete-confirm-content { text-align: center; padding: 10px 0; }
.delete-confirm-title { font-size: 15px; font-weight: 600; color: #303133; margin-bottom: 6px; }
.delete-confirm-sub { font-size: 13px; color: #909399; }
.edit-elder { font-size: 14px; color: #303133; line-height: 32px; }
</style>
