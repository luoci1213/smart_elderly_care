<template>
  <CommonPage title="护理等级变更">
    <template #search>
      <el-form :model="query" inline @submit.prevent="handleSearch">
        <el-form-item label="老人姓名：">
          <el-input v-model="query.elderlyName" placeholder="请输入老人姓名" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="状态：">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 140px">
            <el-option label="待审批" value="PENDING" />
            <el-option label="已通过" value="APPROVED" />
            <el-option label="已驳回" value="REJECTED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </template>

    <el-table v-loading="loading" :data="tableData" border stripe>
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="elderlyName" label="老人姓名" min-width="100" />
      <el-table-column label="性别" width="70" align="center">
        <template #default="{ row }">{{ genderText(row.gender) }}</template>
      </el-table-column>
      <el-table-column prop="idCard" label="身份证号" min-width="180" />
      <el-table-column prop="oldLevel" label="原护理等级" width="110" align="center" />
      <el-table-column prop="newLevel" label="现护理等级" width="110" align="center" />
      <el-table-column prop="applicant" label="申请人" width="100" align="center" />
      <el-table-column prop="applyDate" label="申请日期" width="120" align="center" />
      <el-table-column label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="statusMeta(row.status).type" effect="light">{{ statusMeta(row.status).text }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" align="center" fixed="right">
        <template #default="{ row }">
          <div class="op-btns">
            <el-button
              v-if="row.status === 'REJECTED'"
              size="small" type="primary" text @click="handleEdit(row)"
            >编辑</el-button>
            <el-button size="small" type="primary" text @click="goDetail(row)">查看详情</el-button>
          </div>
        </template>
      </el-table-column>
      <template #empty>
        <EmptyState description="暂无护理等级变更申请" />
      </template>
    </el-table>

    <div class="pagination">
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

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="护理等级变更详情" width="880px" destroy-on-close>
      <div v-loading="detailLoading">
        <!-- 老人信息 -->
        <div class="section-title"><span class="dot blue" />老人信息</div>
        <div class="elderly-card">
          <el-avatar :size="72" :src="resolveUrl(detail.elderly?.profilePhoto)" />
          <el-descriptions :column="3" border size="small" class="elderly-desc">
            <el-descriptions-item label="姓名">{{ detail.elderly?.elderlyName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="性别">{{ genderText(detail.elderly?.gender) }}</el-descriptions-item>
            <el-descriptions-item label="年龄">{{ detail.elderly?.age || '-' }}</el-descriptions-item>
            <el-descriptions-item label="身份证号">{{ detail.elderly?.idCard || '-' }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ detail.elderly?.phone || '-' }}</el-descriptions-item>
            <el-descriptions-item label="婚姻状况">{{ maritalText(detail.elderly?.maritalStatus) }}</el-descriptions-item>
            <el-descriptions-item label="房间号">{{ detail.bed?.roomNo || '-' }}</el-descriptions-item>
            <el-descriptions-item label="床位号">{{ detail.bed?.bedNo || '-' }}</el-descriptions-item>
            <el-descriptions-item label="入住时间">{{ detail.elderly?.checkInDate || '-' }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 变更信息 -->
        <div class="section-title"><span class="dot blue" />变更信息</div>
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="原护理等级">{{ detail.row?.oldLevel || '-' }}</el-descriptions-item>
          <el-descriptions-item label="现护理等级">{{ detail.row?.newLevel || '-' }}</el-descriptions-item>
          <el-descriptions-item label="申请日期">{{ detail.row?.applyDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="申请人">{{ detail.row?.applicant || '-' }}</el-descriptions-item>
          <el-descriptions-item label="变更原因" :span="2">{{ detail.row?.changeReason || '-' }}</el-descriptions-item>
        </el-descriptions>

        <!-- 审批流程 -->
        <div class="section-title"><span class="dot blue" />审批流程</div>
        <el-steps :active="stepActive(detail.row?.status)" align-center finish-status="success">
          <el-step title="提交申请" :description="detail.row?.elderlyName || ''" />
          <el-step
            :title="detail.row?.status === 'REJECTED' ? '已驳回' : '审批'"
            :description="detail.row?.applicant || ''"
          />
          <el-step title="完成" :description="detail.row?.status === 'ACTIVE' || detail.row?.status === 'APPROVED' ? '已生效' : '待处理'" />
        </el-steps>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button
          v-if="detail.row?.status === 'PENDING'"
          type="success" @click="handleApprove(detail.row)"
        >通过审批</el-button>
      </template>
    </el-dialog>

    <!-- 删除确认 -->
    <el-dialog v-model="deleteVisible" title="删除确认" width="400px">
      <p>是否确认删除该护理等级变更申请？</p>
      <p style="color:#999;font-size:13px">删除后将不可恢复</p>
      <template #footer>
        <el-button @click="deleteVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDelete">确定</el-button>
      </template>
    </el-dialog>
  </CommonPage>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import CommonPage from '@/components/common/CommonPage.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import {
  crudList, crudApprove, crudReject, crudDelete,
  listElderly, getElderlyDetail, listBeds
} from '@/api/institution'

const PREFIX = 'care-level-change'
const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const query = reactive({ pageNum: 1, pageSize: 10, elderlyName: '', status: '' })

// 老人/床位 字典，用于补全 性别/身份证号/房间号/床位号
const elderlyMap = ref({})
const bedMap = ref({})

const genderText = (g) => {
  if (g === 'M' || g === '男') return '男'
  if (g === 'F' || g === '女') return '女'
  return g || '-'
}
const maritalText = (m) => {
  const map = { MARRIED: '已婚', UNMARRIED: '未婚', WIDOWED: '丧偶', DIVORCED: '离异' }
  return map[m] || m || '-'
}
const statusMeta = (s) => {
  const map = {
    PENDING: { text: '待审批', type: 'warning' },
    APPROVED: { text: '已通过', type: 'success' },
    REJECTED: { text: '已驳回', type: 'danger' }
  }
  return map[s] || { text: s || '未知', type: 'info' }
}
const stepActive = (s) => {
  if (s === 'APPROVED') return 3
  if (s === 'REJECTED') return 2
  return 1
}

const resolveUrl = (p) => {
  if (!p) return ''
  if (p.startsWith('http')) return p
  return '/api' + (p.startsWith('/') ? '' : '/') + p
}

const loadDicts = async () => {
  try {
    const [elRes, bedRes] = await Promise.all([
      listElderly({ pageNum: 1, pageSize: 999 }),
      listBeds({ pageNum: 1, pageSize: 999 })
    ])
    const els = elRes.data?.list || elRes.data?.records || []
    const elsMap = {}
    els.forEach(e => { elsMap[e.elderlyId] = e })
    elderlyMap.value = elsMap

    const beds = bedRes.data?.list || bedRes.data?.records || []
    const bedsMap = {}
    beds.forEach(b => { bedsMap[b.bedId] = b })
    bedMap.value = bedsMap
  } catch (e) { console.error('加载字典失败', e) }
}

const mergeRow = (row) => {
  const e = elderlyMap.value[row.elderlyId]
  return {
    ...row,
    gender: e?.gender || '',
    idCard: e?.idCard || '',
    applicant: row.reviewer || e?.elderlyName || '-'
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await crudList(PREFIX, { ...query })
    const list = res.data?.list || res.data?.records || []
    tableData.value = list.map(mergeRow)
    total.value = res.data?.total || 0
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

const handleSearch = () => { query.pageNum = 1; loadData() }
const handleReset = () => { query.elderlyName = ''; query.status = ''; query.pageNum = 1; loadData() }

// ===== 跳转详情页 =====
const goDetail = (row) => {
  router.push({ path: '/institution/care-level-change/detail', query: { id: row.id } })
}

// ===== 编辑（仅审批拒绝状态可编辑）=====
const handleEdit = (row) => {
  // TODO: 打开编辑弹窗或跳转编辑页，预填当前记录数据
  ElMessage.info(`编辑 ${row.elderlyName} 的变更申请（功能开发中）`)
}

// ===== 详情弹窗（保留供审批入口使用）=====
const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = reactive({ row: null, elderly: null, bed: null })

const openDetail = async (row) => {
  detail.row = row
  detail.elderly = null
  detail.bed = null
  detailVisible.value = true
  detailLoading.value = true
  try {
    if (row.elderlyId) {
      const elRes = await getElderlyDetail(row.elderlyId)
      detail.elderly = elRes.data?.elderly || elRes.data || null
      if (detail.elderly?.bedId) detail.bed = bedMap.value[detail.elderly.bedId] || null
    }
  } catch (e) { console.error(e) }
  finally { detailLoading.value = false }
}

// ===== 审批 / 驳回 =====
const handleApprove = async (row) => {
  try {
    await crudApprove(PREFIX, row.id, '管理员')
    ElMessage.success('已通过审批')
    detailVisible.value = false
    loadData()
  } catch (e) { ElMessage.error('操作失败') }
}

// ===== 删除 =====
const deleteVisible = ref(false)
const deleteTarget = ref(null)
const handleDelete = (row) => { deleteTarget.value = row; deleteVisible.value = true }
const confirmDelete = async () => {
  try {
    await crudDelete(PREFIX, deleteTarget.value.id)
    ElMessage.success('已删除')
    deleteVisible.value = false
    loadData()
  } catch (e) { ElMessage.error('删除失败') }
}

onMounted(async () => {
  await loadDicts()
  loadData()
})
</script>

<style scoped lang="scss">
.pagination { display: flex; justify-content: flex-end; margin-top: 16px; }
.op-btns { display: flex; gap: 0; flex-wrap: wrap; justify-content: center; }
.section-title {
  font-size: 15px; font-weight: 600; color: #303133; margin: 18px 0 12px;
  display: flex; align-items: center; gap: 8px;
  &:first-child { margin-top: 0; }
  .dot { width: 8px; height: 8px; border-radius: 50%; display: inline-block; }
  .dot.blue { background: #409eff; }
}
.elderly-card {
  display: flex; gap: 18px; align-items: flex-start;
  background: #f7f9fc; border-radius: 8px; padding: 16px; margin-bottom: 4px;
}
.elderly-desc { flex: 1; }
</style>
