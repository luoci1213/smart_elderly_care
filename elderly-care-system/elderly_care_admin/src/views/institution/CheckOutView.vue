<template>
  <div class="check-out-page">
    <!-- 搜索栏 -->
    <div class="search-toolbar">
      <el-input v-model="query.elderlyName" placeholder="老人姓名" clearable style="width:180px" />
      <el-input v-model="query.idCard" placeholder="身份证号码" clearable style="width:200px" />
      <el-select v-model="query.gender" placeholder="性别" clearable style="width:100px">
        <el-option label="男" value="M" />
        <el-option label="女" value="F" />
      </el-select>
      <el-select v-model="query.status" placeholder="状态" clearable style="width:120px">
        <el-option label="待出院" value="PENDING" />
        <el-option label="已出院" value="COMPLETED" />
      </el-select>
      <el-button type="primary" @click="loadData">查询</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>

    <!-- 操作栏 -->
    <div class="action-bar">
      <el-button type="primary" @click="handleAdd">新增出院申请</el-button>
    </div>

    <!-- 表格 -->
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="bedNo" label="床位" width="80" align="center" />
      <el-table-column prop="roomNo" label="房间" width="80" align="center" />
      <el-table-column prop="elderlyName" label="老人姓名" min-width="100" />
      <el-table-column prop="gender" label="性别" width="60" align="center">
        <template #default="{ row }">{{ genderText(row.gender) }}</template>
      </el-table-column>
      <el-table-column prop="idCard" label="身份证号" min-width="170" />
      <el-table-column prop="expectedDate" label="预计出院时间" width="120" align="center" />
      <el-table-column prop="dischargeReason" label="出院原因" min-width="140" show-overflow-tooltip />
      <el-table-column label="状态" width="90" align="center">
        <template #default="{ row }"><span class="status-text">{{ statusLabel(row) }}</span></template>
      </el-table-column>
      <el-table-column label="操作" fixed="right" min-width="220" align="center">
        <template #default="{ row }">
          <div class="op-btns">
            <!-- 待出院：编辑、删除、确认出院 -->
            <template v-if="isPending(row)">
              <el-button size="small" type="primary" text @click="handleEdit(row)">编辑</el-button>
              <el-button size="small" type="danger" text @click="handleDelete(row)">删除</el-button>
              <el-button size="small" type="success" text @click="handleConfirm(row)">确认出院</el-button>
            </template>
            <!-- 已出院：删除 -->
            <template v-if="isCompleted(row)">
              <el-button size="small" type="danger" text @click="handleDelete(row)">删除</el-button>
            </template>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[10,20,50]"
        layout="total, sizes, prev, pager, next, jumper"
        background
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>

    <!-- 选择老人弹窗 -->
    <el-dialog v-model="pickerVisible" title="选择老人" width="700px" destroy-on-close>
      <div style="margin-bottom:12px">
        <el-input v-model="pickerQuery.elderlyName" placeholder="搜索老人姓名" clearable style="width:200px;margin-right:8px" />
        <el-input v-model="pickerQuery.idCard" placeholder="身份证号" clearable style="width:200px" />
      </div>
      <el-table :data="elderlyOptions" border max-height="400" @row-click="togglePick">
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="elderlyName" label="姓名" min-width="80" />
        <el-table-column prop="idCard" label="身份证号" min-width="160" />
        <el-table-column prop="gender" label="性别" width="60">
          <template #default="{ row }">{{ row.gender === 'M' ? '男' : row.gender === 'F' ? '女' : '' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100" align="center">
          <template #default="{ row }">
            <el-button
              :type="pickedIds.includes(row.elderlyId) ? 'danger' : 'primary'"
              size="small"
              @click.stop="togglePick(row)"
            >{{ pickedIds.includes(row.elderlyId) ? '取消选择' : '选择' }}</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 新增/编辑出院弹窗 -->
    <el-dialog v-model="formVisible" :title="formTitle" width="520px" destroy-on-close>
      <el-form :model="form" label-width="90px">
        <el-form-item label="老人：" required>
          <el-button type="primary" size="small" @click="openPickerInForm">请选择</el-button>
          <span v-if="form.elderlyName" style="margin-left:10px;color:#303133">{{ form.elderlyName }}</span>
        </el-form-item>
        <el-form-item label="出院原因：">
          <el-input v-model="form.dischargeReason" type="textarea" :rows="4" placeholder="请输入出院原因" />
        </el-form-item>
        <el-form-item label="预计时间：">
          <el-select v-model="form.expectedDate" placeholder="请选择" style="width:100%">
            <el-option v-for="d in dateOptions" :key="d" :label="d" :value="d" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 删除确认弹窗 -->
    <el-dialog v-model="deleteDialogVisible" title="删除出院" width="400px">
      <p>是否删除出院？</p>
      <p style="color:#999;font-size:13px">删除后将不可恢复</p>
      <template #footer>
        <el-button @click="deleteDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDelete">确定</el-button>
      </template>
    </el-dialog>

    <!-- 出院确认弹窗 -->
    <el-dialog v-model="confirmDialogVisible" title="出院确认" width="400px">
      <p>是否确认出院？</p>
      <p style="color:#999;font-size:13px">出院后将不可恢复</p>
      <template #footer>
        <el-button @click="confirmDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="doConfirmDischarge">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  listDischarges, saveDischarge, updateDischarge, deleteDischarge,
  confirmDischarge, listElderly, listAdmissions, listBeds
} from '@/api/institution'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)

// ===== 搜索 =====
const query = reactive({
  elderlyName: '', idCard: '', gender: '', status: '',
  pageNum: 1, pageSize: 10
})
const handleReset = () => {
  query.elderlyName = ''; query.idCard = ''; query.gender = ''; query.status = ''
  query.pageNum = 1; loadData()
}

// ===== 数据加载 =====
const loadData = async () => {
  loading.value = true
  try {
    const res = await listDischarges(query)
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (e) { console.error(e) }
  loading.value = false
}

// ===== 状态判断 =====
const getStatusVal = (row) => row.status || ''
const isPending = (row) => getStatusVal(row) === 'PENDING'
const isCompleted = (row) => getStatusVal(row) === 'COMPLETED'
const isCancelled = (row) => getStatusVal(row) === 'CANCELLED'
const statusLabel = (row) => {
  const map = { PENDING: '待出院', COMPLETED: '已出院', CANCELLED: '已取消' }
  return map[getStatusVal(row)] || ''
}

const genderText = (g) => {
  if (!g) return '-'
  if (g === 'M' || g === '男') return '男'
  if (g === 'F' || g === '女') return '女'
  return g
}

// ===== 新增/编辑表单 =====
const formVisible = ref(false)
const formTitle = ref('新增出院申请')
const form = reactive({
  id: null, elderlyId: null, elderlyName: '', idCard: '', gender: '',
  bedId: null, bedNo: '', roomNo: '',
  dischargeReason: '', expectedDate: '', status: 'PENDING', applicantName: ''
})

// 预计时间选项（未来30天）
const dateOptions = ref([])
const initDateOptions = () => {
  const arr = []
  for (let i = 1; i <= 30; i++) {
    const d = new Date()
    d.setDate(d.getDate() + i)
    arr.push(d.toISOString().substring(0, 10))
  }
  dateOptions.value = arr
}

const handleAdd = () => {
  Object.assign(form, { id: null, elderlyId: null, elderlyName: '', idCard: '', gender: '',
    bedId: null, bedNo: '', roomNo: '', dischargeReason: '', expectedDate: '', status: 'PENDING', applicantName: '' })
  pickedIds.length = 0
  formTitle.value = '新增出院申请'
  formVisible.value = true
}

const handleEdit = (row) => {
  Object.assign(form, { ...row })
  if (form.elderlyId && !pickedIds.includes(form.elderlyId)) pickedIds.push(form.elderlyId)
  formTitle.value = '编辑出院申请'
  formVisible.value = true
}

const handleSubmitForm = async () => {
  if (!form.elderlyId) return ElMessage.warning('请选择老人')
  try {
    // 从 admission 表获取床位信息
    const admRes = await listAdmissions({ pageNum: 1, pageSize: 999 })
    const adms = admRes.data?.list || admRes.data?.records || []
    const myAdm = adms.find(a => a.elderlyId === form.elderlyId && a.status !== 'CANCELLED')
    if (myAdm) {
      form.bedId = myAdm.bedId
      form.bedNo = myAdm.bedNo || ''
      // 房间号由床位号推导（如 A401-2 -> A401），避免房间与床位对不上
      form.roomNo = (myAdm.bedNo || '').split('-')[0] || ''
    }

    if (form.id) {
      await updateDischarge(form)
      ElMessage.success('修改成功')
    } else {
      await saveDischarge(form)
      ElMessage.success('新增成功')
    }
    formVisible.value = false
    loadData()
  } catch (e) { console.error(e); ElMessage.error('操作失败') }
}

// ===== 选择老人 =====
const pickerVisible = ref(false)
const pickerQuery = reactive({ elderlyName: '', idCard: '' })
const elderlyOptions = ref([])
const pickedIds = ref([])

const openPickerInForm = async () => {
  pickerQuery.elderlyName = ''; pickerQuery.idCard = ''
  // 先加载出院列表中已有的老人ID，用于标记"已选/未选"
  try {
    const disRes = await listDischarges({ pageNum: 1, pageSize: 999 })
    const disList = disRes.data?.list || []
    pickedIds.value = disList.map(d => d.elderlyId).filter(Boolean)
  } catch { pickedIds.value = [] }
  loadElderlyOptions()
  pickerVisible.value = true
}

const loadElderlyOptions = async () => {
  try {
    // 直接从入院管理拿"已完成"状态的记录，数据与入院管理页面100%一致
    const admRes = await listAdmissions({ pageNum: 1, pageSize: 999, status: 'COMPLETED' })
    const adms = admRes.data?.list || admRes.data?.records || []
    // 前端搜索过滤
    let filtered = adms
    if (pickerQuery.elderlyName) {
      const kw = pickerQuery.elderlyName.trim().toLowerCase()
      filtered = filtered.filter(a => (a.elderlyName || '').toLowerCase().includes(kw))
    }
    if (pickerQuery.idCard) {
      const kw2 = pickerQuery.idCard.trim()
      filtered = filtered.filter(a => (a.idCard || '').includes(kw2))
    }
    // 把 admission 记录映射成老人选择格式
    elderlyOptions.value = filtered.map(a => ({
      elderlyId: a.elderlyId,
      elderlyName: a.elderlyName,
      idCard: a.idCard || '',
      gender: a.gender || '',
      bedId: a.bedId,
      bedNo: a.bedNo || ''
    }))
  } catch (e) { console.error(e) }
}

const togglePick = async (row) => {
  const eid = row.elderlyId
  if (pickedIds.value.includes(eid)) {
    // 取消选择：查找并删除该老人的出院记录
    try {
      const disRes = await listDischarges({ pageNum: 1, pageSize: 999 })
      const disList = disRes.data?.list || []
      const existing = disList.find(d => d.elderlyId === eid)
      if (existing) {
        await deleteDischarge(existing.id)
        ElMessage.success(`已取消 ${row.elderlyName} 的出院申请`)
        loadData() // 刷新列表
      }
    } catch { /* ignore */ }
    pickedIds.value = pickedIds.value.filter(id => id !== eid)
    if (form.elderlyId === eid) { form.elderlyId = null; form.elderlyName = ''; form.idCard = ''; form.gender = '' }
  } else {
    pickedIds.value = [eid]  // 只选一个
    form.elderlyId = eid
    form.elderlyName = row.elderlyName
    form.idCard = row.idCard || ''
    form.gender = row.gender || ''
    pickerVisible.value = false
  }
}

// ===== 删除 =====
const deleteDialogVisible = ref(false)
const deleteTarget = ref(null)
const handleDelete = (row) => { deleteTarget.value = row; deleteDialogVisible.value = true }
const confirmDelete = async () => {
  if (!deleteTarget.value) return
  try {
    await deleteDischarge(deleteTarget.value.id)
    ElMessage.success('已删除')
    deleteDialogVisible.value = false
    loadData()
  } catch (e) { ElMessage.error('删除失败') }
}

// ===== 确认出院 =====
const confirmDialogVisible = ref(false)
const confirmTarget = ref(null)
const handleConfirm = (row) => { confirmTarget.value = row; confirmDialogVisible.value = true }
const doConfirmDischarge = async () => {
  if (!confirmTarget.value) return
  try {
    await confirmDischarge(confirmTarget.value.id)
    ElMessage.success('已确认出院')
    confirmDialogVisible.value = false
    loadData()
  } catch (e) { ElMessage.error('操作失败') }
}

// ===== 详情 =====
const handleDetail = (row) => {
  router.push('/institution/discharge/detail?id=' + row.id)
}

// ===== 初始化 =====
onMounted(async () => {
  initDateOptions()
  loadData()
})
</script>

<style scoped lang="scss">
.check-out-page { padding: 16px; background: #fff; border-radius: 6px; }
.search-toolbar {
  display: flex; gap: 10px; margin-bottom: 14px; flex-wrap: wrap;
  align-items: center;
}
.action-bar { margin-bottom: 14px; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
.op-btns { display: flex; gap: 0; flex-wrap: wrap; }
.status-text { font-size: 15px; font-weight: bold; color: #303133; }
</style>
