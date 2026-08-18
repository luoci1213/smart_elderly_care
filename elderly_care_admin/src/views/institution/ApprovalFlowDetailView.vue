<template>
  <div class="approval-flow-detail">
    <!-- 面包屑 -->
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item :to="{ path: '/institution/approval-setting' }">审批设置</el-breadcrumb-item>
      <el-breadcrumb-item>配置审批流程</el-breadcrumb-item>
    </el-breadcrumb>

    <!-- 标题 -->
    <div class="page-header">
      <span class="flow-name-label">审批流名称：</span>
      <span class="flow-name">{{ flowName }}</span>
    </div>

    <!-- 新增审批人按钮 -->
    <el-button type="primary" @click="openStaffDialog" style="margin-bottom: 16px">新增审批人</el-button>

    <!-- 审批人表格 -->
    <el-table :data="nodeList" v-loading="loading" stripe border style="width: 100%">
      <el-table-column type="index" label="次序" width="70" align="center" />
      <el-table-column label="头像" width="80" align="center">
        <template #default="{ row }">
          <el-avatar :size="36" :src="row.avatar || getAvatar(row.staffName)" />
        </template>
      </el-table-column>
      <el-table-column prop="staffName" label="姓名" min-width="100" />
      <el-table-column prop="phone" label="手机号" width="140" align="center" />
      <el-table-column prop="dept" label="部门" width="120" align="center" />
      <el-table-column prop="role" label="角色" width="120" align="center" />
      <el-table-column label="操作" width="160" align="center">
        <template #default="{ row, $index }">
          <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          <el-button v-if="$index > 0" type="primary" link size="small" @click="handleMove(row, 'up')">上移</el-button>
          <el-button v-if="$index < nodeList.length - 1" type="primary" link size="small" @click="handleMove(row, 'down')">下移</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-wrapper">
      <span class="total-text">共 {{ total }} 条</span>
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="prev, pager, next, sizes, jumper"
        background
        @size-change="fetchNodes"
        @current-change="fetchNodes"
      />
    </div>

    <!-- 选择人员弹窗 -->
    <el-dialog v-model="staffDialogVisible" title="选择人员" width="800px" :close-on-click-modal="false" destroy-on-close>
      <!-- 搜索栏 -->
      <div class="staff-search">
        <el-input v-model="staffKeyword" placeholder="姓名" clearable style="width: 150px; margin-right: 12px" />
        <el-select v-model="staffDept" placeholder="所属部门" clearable style="width: 140px; margin-right: 12px">
          <el-option v-for="d in deptOptions" :key="d" :label="d" :value="d" />
        </el-select>
        <el-button type="primary" @click="fetchStaff">查询</el-button>
        <el-button @click="resetStaffSearch">重置</el-button>
      </div>

      <!-- 人员列表 -->
      <el-table :data="staffList" v-loading="staffLoading" stripe border max-height="400" style="width: 100%">
        <el-table-column label="头像" width="70" align="center">
          <template #default="{ row }">
            <el-avatar :size="32" :src="row.avatar || getAvatar(row.staffName)" />
          </template>
        </el-table-column>
        <el-table-column prop="staffName" label="姓名" min-width="90" />
        <el-table-column prop="phone" label="手机号" width="130" align="center" />
        <el-table-column prop="dept" label="部门" width="110" align="center" />
        <el-table-column prop="position" label="岗位" width="110" align="center" />
        <el-table-column label="操作" width="110" align="center">
          <template #default="{ row }">
            <el-button
              v-if="isInFlow(row.staffName)"
              type="danger"
              size="small"
              @click="handleRemoveFromFlow(row)"
            >取消选择</el-button>
            <el-button
              v-else
              type="primary"
              size="small"
              @click="handleAddToFlow(row)"
            >选择</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 弹窗分页 -->
      <div class="dialog-pagination">
        <el-pagination
          v-model:current-page="staffPageNum"
          v-model:page-size="staffPageSize"
          :total="staffTotal"
          layout="prev, pager, next"
          small
          @change="fetchStaff"
        />
      </div>

      <template #footer>
        <el-button @click="staffDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listApprovalNodes, saveApprovalNode, deleteApprovalNode, moveApprovalNode, listStaffForSelect } from '@/api/institution'

const route = useRoute()
const router = useRouter()
const flowId = ref(Number(route.query.flowId) || 0)
const flowName = ref(decodeURIComponent(route.query.flowName || ''))

const loading = ref(false)
const nodeList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

// 选择人员弹窗
const staffDialogVisible = ref(false)
const staffLoading = ref(false)
const staffList = ref([])
const staffTotal = ref(0)
const staffPageNum = ref(1)
const staffPageSize = ref(10)
const staffKeyword = ref('')
const staffDept = ref('')
const deptOptions = ref([])
const inFlowNames = ref([]) // 已在审批流中的人员姓名

const getAvatar = (name) => {
  if (!name) return ''
  const idx = name.charCodeAt(0) % 10
  const gender = ['张晓雅','李梦辰','许金花','周淑珍','赵秀英','郑月娥','蒋美玲','韩玉兰','朱丽萍','陈桂芳'].includes(name) ? 'women' : 'men'
  return `https://randomuser.me/api/portraits/${gender}/${idx}.jpg`
}

// 已在审批流中
const isInFlow = (staffName) => inFlowNames.value.includes(staffName)

// 点击"选择" → 立即添加到审批流
const handleAddToFlow = async (row) => {
  try {
    await saveApprovalNode({
      flowId: flowId.value,
      staffName: row.staffName,
      phone: row.phone || '',
      dept: row.dept || '',
      role: row.position || '',
      avatar: row.avatar || ''
    })
    ElMessage.success(`已添加 ${row.staffName}`)
    inFlowNames.value.push(row.staffName)
    fetchNodes()
  } catch (e) {
    // 错误由拦截器处理
  }
}

// 点击"取消选择" → 从审批流中移除
const handleRemoveFromFlow = async (row) => {
  try {
    // 找到该人员在当前节点列表中的记录
    const node = nodeList.value.find(n => n.staffName === row.staffName)
    if (node) {
      await deleteApprovalNode(node.nodeId)
      ElMessage.success(`已移除 ${row.staffName}`)
      inFlowNames.value = inFlowNames.value.filter(n => n !== row.staffName)
      fetchNodes()
    }
  } catch (e) {
    // 错误由拦截器处理
  }
}

const fetchNodes = async () => {
  if (!flowId.value) return
  loading.value = true
  try {
    const res = await listApprovalNodes({ flowId: flowId.value, pageNum: pageNum.value, pageSize: pageSize.value })
    if (res.code === 200) {
      nodeList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } finally {
    loading.value = false
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该审批人？', '提示', { type: 'warning' }).then(async () => {
    await deleteApprovalNode(row.nodeId)
    ElMessage.success('删除成功')
    fetchNodes()
  }).catch(() => {})
}

const handleMove = async (row, direction) => {
  await moveApprovalNode({ nodeId: row.nodeId, direction })
  fetchNodes()
}

const openStaffDialog = () => {
  staffDialogVisible.value = true
  // 记录已在审批流中的人员
  inFlowNames.value = nodeList.value.map(n => n.staffName)
  fetchStaff()
}

const fetchStaff = async () => {
  staffLoading.value = true
  try {
    const res = await listStaffForSelect({
      pageNum: staffPageNum.value,
      pageSize: staffPageSize.value,
      keyword: staffKeyword.value || undefined,
      dept: staffDept.value || undefined
    })
    if (res.code === 200) {
      staffList.value = res.data.records || []
      staffTotal.value = res.data.total || 0
      deptOptions.value = res.data.depts || []
    }
  } finally {
    staffLoading.value = false
  }
}

const resetStaffSearch = () => {
  staffKeyword.value = ''
  staffDept.value = ''
  staffPageNum.value = 1
  fetchStaff()
}

onMounted(fetchNodes)
</script>

<style scoped>
.approval-flow-detail {
  padding: 20px;
}
.breadcrumb {
  margin-bottom: 20px;
}
.page-header {
  margin-bottom: 16px;
  font-size: 14px;
}
.flow-name-label {
  color: #606266;
}
.flow-name {
  color: #303133;
  font-weight: 500;
}
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  margin-top: 16px;
  gap: 12px;
}
.total-text {
  color: #909399;
  font-size: 13px;
}
.staff-search {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}
.dialog-pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 12px;
}
</style>
