<template>
  <div class="admission-page">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :model="query" inline>
        <el-form-item label="老人姓名">
          <el-input v-model="query.elderlyName" placeholder="请输入" clearable style="width:160px" />
        </el-form-item>
        <el-form-item label="身份证号码">
          <el-input v-model="query.idCard" placeholder="请输入" clearable style="width:180px" />
        </el-form-item>
        <el-form-item label="床位">
          <el-select v-model="query.bedId" placeholder="请选择" clearable style="width:140px">
            <el-option v-for="b in bedOptions" :key="b.bedId" :label="b.bedNo || ('床位'+b.bedId)" :value="b.bedId" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="请选择" clearable style="width:120px">
            <el-option label="待提交" value="PENDING" />
            <el-option label="下单" value="ORDERING" />
            <el-option label="评估" value="ASSESSING" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已出院" value="DISCHARGED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 操作栏 -->
    <div class="action-bar">
      <el-button type="primary" @click="handleAdd">新增入院申请</el-button>
    </div>

    <!-- 数据表格 -->
    <el-table v-loading="loading" :data="tableData" border stripe class="admission-table">
      <el-table-column type="index" label="序号" width="55" align="center" />
      <el-table-column label="头像" width="70" align="center">
        <template #default="{ row }">
          <AvatarCell :avatar="row.avatar" :hide-name="true" />
        </template>
      </el-table-column>
      <el-table-column prop="elderlyName" label="老人姓名" min-width="90" show-overflow-tooltip />
      <el-table-column label="性别" width="60" align="center">
        <template #default="{ row }">{{ genderText(row.gender) }}</template>
      </el-table-column>
      <el-table-column prop="idCard" label="身份证号码" min-width="160" show-overflow-tooltip />
      <el-table-column label="床位" min-width="80" align="center">
        <template #default="{ row }">{{ row.bedNo || '-' }}</template>
      </el-table-column>
      <el-table-column label="申请时间" min-width="100" align="center">
        <template #default="{ row }">{{ fmtDate(row.applicantTime) }}</template>
      </el-table-column>
      <el-table-column label="入住开始时间" min-width="110" align="center">
        <template #default="{ row }">{{ row.checkInDate || '-' }}</template>
      </el-table-column>
      <el-table-column prop="durationMonths" label="入住时长（月）" width="110" align="center" />
      <el-table-column label="状态" width="90" align="center">
        <template #default="{ row }">
          <span class="status-text">{{ statusLabel(row) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" fixed="right" min-width="260" align="center">
        <template #default="{ row }">
          <div class="op-btns">
            <!-- 待提交：体检、编辑、详情 -->
            <template v-if="isPending(row)">
              <el-button size="small" type="primary" text @click="handleHealthCheck(row)">提交入院</el-button>
              <el-button size="small" type="primary" text @click="handleEdit(row)">编辑</el-button>
            </template>
            <!-- 下单：下单、取消入院、详情 -->
            <template v-else-if="isOrdering(row)">
              <el-button size="small" type="success" text @click="router.push('/institution/admission/order?id=' + row.id)">下单</el-button>
              <el-button size="small" type="warning" text @click="handleCancel(row)">取消入院</el-button>
            </template>
            <!-- 评估：暂无操作，仅详情（完成入住后续再写） -->
            <!-- 仅已取消：可删除 -->
            <el-button v-if="isCancelled(row)" size="small" type="danger" text @click="handleDelete(row)">删除</el-button>
            <!-- 通用：详情 -->
            <el-button size="small" type="primary" text @click="handleDetail(row)">详情</el-button>
          </div>
        </template>
      </el-table-column>
      <template #empty>
        <EmptyState description="暂无入院记录" />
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
        @change="loadData"
      />
    </div>

    <!-- ====== 选择老人弹窗 ====== -->
    <el-dialog v-model="pickerVisible" title="选择老人" width="720px" :close-on-click-modal="false">
      <div class="picker-search">
        <el-form :model="pickerQuery" inline>
          <el-form-item label="姓名">
            <el-input v-model="pickerQuery.elderlyName" placeholder="请输入" clearable style="width:140px" />
          </el-form-item>
          <el-form-item label="身份证号">
            <el-input v-model="pickerQuery.idCard" placeholder="请输入" clearable style="width:160px" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="loadPickerData">查询</el-button>
            <el-button @click="resetPicker">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      <el-table :data="pickerData" border stripe max-height="400" v-loading="pickerLoading">
        <el-table-column label="头像" width="70" align="center">
          <template #default="{ row }">
            <AvatarCell :avatar="row.avatar" :hide-name="true" />
          </template>
        </el-table-column>
        <el-table-column prop="elderlyName" label="姓名" min-width="80" />
        <el-table-column label="性别" width="60" align="center">
          <template #default="{ row }">{{ genderText(row.gender) }}</template>
        </el-table-column>
        <el-table-column prop="idCard" label="身份证号" min-width="150" />
        <el-table-column label="操作" width="100" align="center">
          <template #default="{ row }">
            <el-button
              :type="pickedIds.includes(row.elderlyId) ? 'danger' : 'primary'"
              size="small"
              @click="togglePick(row)"
            >{{ pickedIds.includes(row.elderlyId) ? '取消选择' : '选择' }}</el-button>
          </template>
        </el-table-column>
      </el-table>
      </el-dialog>

    <!-- ====== 编辑弹窗 ====== -->
    <el-dialog v-model="editVisible" :title="isEdit ? '编辑入院申请' : '新增入院申请'" width="620px" :close-on-click-modal="false">
      <el-form :model="form" label-width="110px">
        <div class="edit-elder" v-if="form.elderlyName">
          <AvatarCell :avatar="editAvatar" :hide-name="true" />
          <div class="edit-elder-info">
            <div><b>{{ form.elderlyName }}</b></div>
            <div>性别：{{ genderText(form.gender) }} | 身份证：{{ form.idCard }}</div>
          </div>
        </div>
        <el-divider v-if="form.elderlyName" />
        <el-form-item label="床位" required>
          <el-select v-model="form.bedId" placeholder="请选择" style="width:100%">
            <el-option v-for="b in editBedOptions" :key="b.bedId" :label="b.bedNo || ('床位'+b.bedId)" :value="b.bedId" />
          </el-select>
        </el-form-item>
        <el-form-item label="入住日期">
          <el-date-picker v-model="form.checkInDate" type="date" placeholder="请选择" style="width:100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="入住时长(月)">
          <el-input-number v-model="form.durationMonths" :min="1" :max="120" style="width:100%" />
        </el-form-item>
        <el-form-item label="护理等级">
          <el-select v-model="form.careLevel" placeholder="请选择" style="width:100%" clearable>
            <el-option label="轻度护理" value="LIGHT" />
            <el-option label="中度护理" value="MEDIUM" />
            <el-option label="重度护理" value="HEAVY" />
            <el-option label="特级护理" value="SPECIAL" />
          </el-select>
        </el-form-item>
        <el-form-item label="预定人/下单人">
          <el-input v-model="form.bookerName" placeholder="请输入" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.bookerPhone" placeholder="请输入" />
        </el-form-item>
        <el-form-item label="与老人关系">
          <el-select v-model="form.relationship" placeholder="请选择" style="width:100%" clearable>
            <el-option label="子女" value="子女" />
            <el-option label="配偶" value="配偶" />
            <el-option label="亲属" value="亲属" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-divider content-position="left">费用信息</el-divider>
        <el-form-item label="床位费">
          <el-input-number v-model="form.bedFee" :min="0" :precision="2" style="width:100%" />
        </el-form-item>
        <el-form-item label="护理费">
          <el-input-number v-model="form.careFee" :min="0" :precision="2" style="width:100%" />
        </el-form-item>
        <el-form-item label="餐食费">
          <el-input-number v-model="form.mealFee" :min="0" :precision="2" style="width:100%" />
        </el-form-item>
        <el-form-item label="押金">
          <el-input-number v-model="form.deposit" :min="0" :precision="2" style="width:100%" />
        </el-form-item>
        <el-form-item label="一次性生活费">
          <el-input-number v-model="form.oneTimeFee" :min="0" :precision="2" style="width:100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="可选填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit">保存</el-button>
      </template>
    </el-dialog>

    <!-- ====== 删除确认 ====== -->
    <el-dialog v-model="deleteDialogVisible" title="删除确认" width="400px">
      <div class="delete-confirm-content">
        <div class="delete-confirm-title">是否确认删除此入住？</div>
        <div class="delete-confirm-sub">删除后将不可恢复</div>
      </div>
      <template #footer>
        <el-button @click="deleteDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmDelete">确定</el-button>
      </template>
    </el-dialog>

    <!-- ====== 取消入院确认 ====== -->
    <el-dialog v-model="cancelDialogVisible" title="取消申请" width="400px">
      <div class="delete-confirm-content">
        <div class="delete-confirm-title">是否确认取消此入住申请？</div>
        <div class="delete-confirm-sub">取消后将不可恢复</div>
      </div>
      <template #footer>
        <el-button @click="cancelDialogVisible = false">取消</el-button>
        <el-button type="warning" @click="confirmCancel">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import AvatarCell from '@/components/common/AvatarCell.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import {
  listAdmissions, saveAdmission, updateAdmission, deleteAdmission,
  submitAdmission, assessAdmission, cancelAdmission, listBeds, listElderly
} from '@/api/institution'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)

// ===== 搜索 =====
const query = reactive({
  elderlyName: '',
  idCard: '',
  bedId: null,
  status: '',
  pageNum: 1,
  pageSize: 10
})

const bedOptions = ref([])
const editBedOptions = ref([])

// 加载床位选项（搜索栏用，排除所有已占用）
const loadBedOptions = async () => {
  try {
    const bedRes = await listBeds({ pageNum: 1, pageSize: 999 })
    let beds = bedRes.data?.records || bedRes.data?.list || []
    const admRes = await listAdmissions({ pageNum: 1, pageSize: 999 })
    const allAdms = admRes.data?.list || admRes.data?.records || []
    const occupiedIds = new Set()
    for (const a of allAdms) {
      if (a.bedId && a.status !== 'CANCELLED' && a.status !== 'DISCHARGED') occupiedIds.add(a.bedId)
    }
    bedOptions.value = beds.filter(b => !occupiedIds.has(b.bedId))
  } catch (e) { console.error(e) }
}

// 加载编辑弹窗床位选项（排除已占用，但保留当前记录自己的床位）
const loadEditBedOptions = async (currentBedId) => {
  try {
    const bedRes = await listBeds({ pageNum: 1, pageSize: 999 })
    let beds = bedRes.data?.records || bedRes.data?.list || []
    const admRes = await listAdmissions({ pageNum: 1, pageSize: 999 })
    const allAdms = admRes.data?.list || admRes.data?.records || []
    const occupiedIds = new Set()
    for (const a of allAdms) {
      if (a.bedId && a.status !== 'CANCELLED' && a.status !== 'DISCHARGED') occupiedIds.add(a.bedId)
    }
    // 过滤：已占用的不显示，除非是当前记录正在使用的床位
    editBedOptions.value = beds.filter(b => !occupiedIds.has(b.bedId) || b.bedId === currentBedId)
  } catch (e) { console.error(e) }
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await listAdmissions(query)
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { query.pageNum = 1; loadData() }

const resetQuery = () => {
  query.elderlyName = ''
  query.idCard = ''
  query.bedId = null
  query.status = ''
  query.pageNum = 1
  loadData()
}

// ===== 状态判断（5种状态） =====
const getStatusVal = (row) => {
  const s = row.status
  if (!s) return ''
  if (Array.isArray(s)) return s[0] || ''
  const str = String(s).trim()
  if (str.startsWith('[') && str.endsWith(']')) {
    const m = str.match(/['"]?(\w+)['"]?\]/)
    return m ? m[1] : str
  }
  return str
}

const isPending = (row) => { const v = getStatusVal(row); return v === 'PENDING' }
const isAssessing = (row) => { const v = getStatusVal(row); return v === 'ASSESSING' }
const isOrdering = (row) => { const v = getStatusVal(row); return v === 'ORDERING' }
const isCompleted = (row) => { const v = getStatusVal(row); return v === 'COMPLETED' }
const isCancelled = (row) => { const v = getStatusVal(row); return v === 'CANCELLED' }

const statusLabel = (row) => {
  const v = getStatusVal(row)
  const map = {
    PENDING: '待提交', ORDERING: '下单', ASSESSING: '评估',
    COMPLETED: '已完成', DISCHARGED: '已出院', CANCELLED: '已取消'
  }
  return map[v] || v || '未知'
}

const genderText = (g) => {
  if (g === 'M' || g === '男') return '男'
  if (g === 'F' || g === '女') return '女'
  return g || '-'
}

const fmtDate = (d) => {
  if (!d) return '-'
  if (typeof d === 'string') return d.substring(0, 10)
  try { return new Date(d).toISOString().substring(0, 10) } catch { return String(d) }
}

// ===== 选择老人弹窗 =====
const pickerVisible = ref(false)
const pickerLoading = ref(false)
const pickerData = ref([])
const pickedIds = ref([])
const allocatedBedIds = ref([])
const pickerQuery = reactive({ elderlyName: '', idCard: '' })

const loadPickerData = async () => {
  pickerLoading.value = true
  try {
    const res = await listElderly({ ...pickerQuery, pageNum: 1, pageSize: 50 })
    pickerData.value = res.data?.list || res.data?.records || []
  } catch (e) {
    console.error(e)
  } finally {
    pickerLoading.value = false
  }
}

const resetPicker = () => {
  pickerQuery.elderlyName = ''
  pickerQuery.idCard = ''
  loadPickerData()
}

const togglePick = async (row) => {
  if (pickedIds.value.includes(row.elderlyId)) {
    // 取消选择 = 删除对应 admission 记录
    try {
      const target = tableData.value.find(a => a.elderlyId === row.elderlyId)
      if (target) {
        await deleteAdmission(target.id)
        ElMessage.success('已取消选择')
        loadData()
      }
      pickedIds.value = pickedIds.value.filter(id => id !== row.elderlyId)
    } catch (e) {
      console.error(e)
    }
  } else {
    // 选择 = 新增入院记录
    try {
      const today = new Date().toISOString().substring(0, 10)
      const bedFee = 2400, careFee = 2000, mealFee = 600, deposit = 3000, oneTime = 500
      const total = (bedFee + careFee + mealFee) * 6 + deposit + oneTime
      const submitData = {
        elderlyId: row.elderlyId,
        elderlyName: row.elderlyName,
        idCard: row.idCard,
        gender: row.gender,
        bookerName: genFamilyName(row.elderlyName),
        bookerPhone: '13' + (row.idCard || '').slice(-8),
        relationship: '子女',
        durationMonths: 6,
        careLevel: 'MEDIUM',
        status: 'PENDING',
        applicantName: genFamilyName(row.elderlyName),
        checkInDate: today,
        bedFee, careFee, mealFee, deposit, oneTimeFee: oneTime, totalAmount: total
      }
      // 自动分配空闲床位
      const availBeds = bedOptions.value.filter(b =>
        b.status === 'AVAILABLE' || b.status === null || !allocatedBedIds.value.includes(b.bedId)
      )
      if (availBeds.length > 0) {
        const bed = availBeds.find(b => !allocatedBedIds.value.includes(b.bedId)) || availBeds[0]
        submitData.bedId = bed.bedId
        allocatedBedIds.value.push(bed.bedId)
      }
      await saveAdmission(submitData)
      ElMessage.success('已添加入院申请')
      pickedIds.value.push(row.elderlyId)
      loadData()
    } catch (e) {
      console.error(e)
      ElMessage.error('添加失败')
    }
  }
}

const genFamilyName = (name) => {
  if (!name) return '家属'
  const surnames = ['张', '王', '李', '刘', '陈', '杨', '赵', '黄', '周', '吴']
  const givenNames = ['建国', '丽华', '秀芳', '明辉', '淑芬', '志强', '美玲', '伟', '敏', '杰']
  const surname = name.charAt(0)
  return surname + givenNames[Math.floor(Math.random() * givenNames.length)]
}

// 新增入院 → 打开选择老人弹窗
const handleAdd = async () => {
  pickerQuery.elderlyName = ''
  pickerQuery.idCard = ''
  // 用全量数据初始化已选中的老人ID
  try {
    const res = await listAdmissions({ pageNum: 1, pageSize: 999 })
    const all = res.data?.list || []
    pickedIds.value = all.filter(a => a.elderlyId).map(a => a.elderlyId)
  } catch (e) { pickedIds.value = [] }
  allocatedBedIds.value = []
  pickerVisible.value = true
  loadPickerData()
}

// ===== 编辑弹窗 =====
const editVisible = ref(false)
const isEdit = ref(false)
const editAvatar = ref('')
const form = reactive({
  id: null, elderlyId: null, elderlyName: '', idCard: '', gender: '',
  bedId: null, checkInDate: '', durationMonths: 6, careLevel: '',
  bookerName: '', bookerPhone: '', relationship: '',
  bedFee: 0, careFee: 0, mealFee: 0, deposit: 0, oneTimeFee: 0,
  remark: ''
})

const handleEdit = async (row) => {
  isEdit.value = true
  Object.keys(form).forEach(k => form[k] = row[k] ?? '')
  editAvatar.value = row.avatar || ''
  // 加载床位选项（保留当前记录自己的床位）
  await loadEditBedOptions(row.bedId)
  editVisible.value = true
}

const submitEdit = async () => {
  try {
    if (isEdit.value) {
      await updateAdmission({ ...form })
      ElMessage.success('更新成功')
    } else {
      await saveAdmission({ ...form })
      ElMessage.success('新增成功')
    }
    editVisible.value = false
    loadData()
  } catch (e) {
    console.error(e)
    ElMessage.error(isEdit.value ? '更新失败' : '新增失败')
  }
}

// ===== 操作按钮 =====
const handleDetail = (row) => {
  router.push({ path: `/institution/admission/detail/${row.id}` })
}

const handleHealthCheck = async (row) => {
  try {
    await submitAdmission(row.id)
    ElMessage.success('已提交入院，状态转为下单')
    loadData()
  } catch (e) { ElMessage.error('操作失败') }
}

const handleAssess = async (row) => {
  try {
    await assessAdmission(row.id)
    ElMessage.success('已转为评估')
    loadData()
  } catch (e) { ElMessage.error('操作失败') }
}

// ===== 删除 / 取消 =====
const deleteDialogVisible = ref(false)
const cancelDialogVisible = ref(false)
const deleteTarget = ref(null)

const handleDelete = (row) => {
  deleteTarget.value = row
  deleteDialogVisible.value = true
}

const confirmDelete = async () => {
  try {
    await deleteAdmission(deleteTarget.value.id)
    ElMessage.success('删除成功')
    deleteDialogVisible.value = false
    loadData()
  } catch (e) { ElMessage.error('删除失败') }
}

const handleCancel = (row) => {
  deleteTarget.value = row
  cancelDialogVisible.value = true
}

const confirmCancel = async () => {
  try {
    await cancelAdmission(deleteTarget.value.id)
    ElMessage.success('已取消')
    cancelDialogVisible.value = false
    loadData()
  } catch (e) { ElMessage.error('取消失败') }
}

// ===== 初始化 =====
onMounted(async () => {
  await loadBedOptions()
  loadData()
})
</script>

<style scoped lang="scss">
.admission-page { padding: 0; }

.search-bar {
  background: #fff;
  padding: 16px 20px;
  margin-bottom: 16px;
  border-radius: 4px;
}
.action-bar {
  background: #fff;
  padding: 12px 20px;
  margin-bottom: 0;
  border-radius: 4px 4px 0 0;
}
.admission-table {
  border-radius: 0;
  :deep(.el-table__header th) { background: #f5f7fa !important; color: #303133; font-weight: 600; }
}
.pager { margin-top: 16px; display: flex; justify-content: flex-end; padding: 12px 0; }

.status-text { font-size: 14px; color: #303133; font-weight: 500; }

.edit-elder {
  display: flex; align-items: center; gap: 12px; padding: 12px; background: #f9fafc; border-radius: 6px;
  .edit-elder-info { line-height: 1.8; font-size: 13px; color: #606266; b { color: #303133; font-size: 15px; } }
}

.picker-search { margin-bottom: 12px; }

.delete-confirm-content { text-align: center; padding: 10px 0; }
.delete-confirm-title { font-size: 15px; font-weight: 600; color: #303133; margin-bottom: 6px; }
.delete-confirm-sub { font-size: 13px; color: #909399; }
</style>
