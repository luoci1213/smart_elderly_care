<template>
  <CommonPage title="护工管理">
    <template #action>
      <el-button type="primary" @click="handleAdd">新增</el-button>
    </template>

    <template #search>
      <el-form :model="query" inline class="search-form" @submit.prevent="handleSearch">
        <el-form-item label="护工姓名：">
          <el-input v-model="query.staffName" placeholder="请输入" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="联系方式：">
          <el-input v-model="query.phone" placeholder="请输入" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="所属岗位：">
          <el-select v-model="query.position" placeholder="请选择" clearable style="width: 160px">
            <el-option v-for="item in positionOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
      </el-form>
      <el-form :model="query" inline class="search-form" style="margin-top: 10px">
        <el-form-item label="老人姓名：">
          <el-input v-model="query.elderlyName" placeholder="请输入" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </template>

    <!-- 表格 -->
    <el-table v-loading="loading" :data="tableData" border stripe>
      <el-table-column type="index" label="序号" width="60" :index="(index) => (query.pageNum - 1) * query.pageSize + index + 1" />
      <el-table-column label="头像" width="70" align="center">
        <template #default="{ row }">
          <el-avatar :size="36" :src="getAvatar(row.staff_name)">{{ row.staff_name?.charAt(0) }}</el-avatar>
        </template>
      </el-table-column>
      <el-table-column prop="staff_name" label="姓名" min-width="90" />
      <el-table-column prop="phone" label="联系方式" min-width="120" />
      <el-table-column prop="position" label="所属岗位" min-width="100" />
      <el-table-column label="服务老人" min-width="160">
        <template #default="{ row }">
          <span v-if="row.served_elderly">{{ row.served_elderly }}</span>
          <span v-else style="color: #999;">--</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" align="center">
        <template #default="{ row }">
          <OpButtons :row="row" :actions="caregiverActions" />
        </template>
      </el-table-column>
      <template #empty>
        <EmptyState description="暂无护工数据" />
      </template>
    </el-table>

    <!-- 分页 -->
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

    <!-- 选择人员弹窗 -->
    <el-dialog v-model="staffDialogVisible" title="新增护工" width="720px" destroy-on-close>
      <div style="display: flex; align-items: center; gap: 12px; margin-bottom: 16px; flex-wrap: wrap;">
        <span style="white-space: nowrap;">姓名：</span>
        <el-input v-model="staffKeyword" placeholder="请输入" clearable style="width: 150px" @keyup.enter="fetchStaff" />
        <span style="white-space: nowrap;">所属岗位</span>
        <el-select v-model="staffPosition" placeholder="请选择" clearable style="width: 140px" @change="fetchStaff">
          <el-option v-for="item in staffPositionOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-button type="primary" @click="fetchStaff">查询</el-button>
        <el-button @click="resetStaffSearch">重置</el-button>
      </div>

      <el-table :data="staffList" border stripe max-height="400">
        <el-table-column label="头像" width="65" align="center">
          <template #default="{ row }">
            <el-avatar :size="32" :src="getAvatar(row.staffName)">{{ row.staffName?.charAt(0) }}</el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="staffName" label="姓名" min-width="80" />
        <el-table-column prop="phone" label="手机号" min-width="110" />
        <el-table-column prop="dept" label="部门" min-width="90" />
        <el-table-column prop="position" label="岗位" min-width="90" />
        <el-table-column label="操作" min-width="160" align="center">
          <template #default="{ row }">
            <el-button
              v-if="isCaregiver(row.staffName)"
              type="danger"
              size="small"
              @click="toggleSelect(row)"
            >取消选择</el-button>
            <el-button
              v-else
              type="primary"
              size="small"
              @click="toggleSelect(row)"
            >选择</el-button>
          </template>
        </el-table-column>
      </el-table>

      <template #footer>
        <el-button @click="staffDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="staffDialogVisible = false">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分配老人弹窗 -->
    <el-dialog v-model="assignVisible" title="分配老人" width="640px" destroy-on-close>
      <div style="margin-bottom: 12px; color: #666;">
        为护工 <strong>{{ currentCaregiver?.staff_name || currentCaregiver?.staffName }}</strong> 分配服务老人：
      </div>
      <el-input v-model="elderlyKeyword" placeholder="搜索老人姓名" clearable style="width: 240px; margin-bottom: 12px;" @input="filterElderlyList" />

      <el-table ref="elderlyTableRef" :data="filteredElderlyList" border stripe row-key="elderlyId" max-height="350" @selection-change="onElderlySelect">
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column label="头像" width="65" align="center">
          <template #default="{ row }">
            <el-avatar :size="32" :src="getAvatar(row.elderlyName)">{{ row.elderlyName?.charAt(0) }}</el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="elderlyName" label="姓名" min-width="90" />
        <el-table-column prop="gender" label="性别" width="60" />
        <el-table-column prop="age" label="年龄" width="60" />
        <el-table-column label="当前护工" min-width="100">
          <template #default="{ row }">
            {{ row.caregiverName || '未分配' }}
          </template>
        </el-table-column>
      </el-table>

      <template #footer>
        <el-button @click="assignVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmAssign">确定</el-button>
      </template>
    </el-dialog>

    <!-- 删除确认 -->
    <el-dialog v-model="deleteVisible" title="提示" width="400px">
      <p>是否确认删除该护工？</p>
      <p style="color: #999; font-size: 13px;">删除后将不可恢复</p>
      <template #footer>
        <el-button @click="deleteVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmDelete">删除</el-button>
      </template>
    </el-dialog>
  </CommonPage>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Edit, Delete, UserFilled } from '@element-plus/icons-vue'
import CommonPage from '@/components/common/CommonPage.vue'
import { listCaregivers, saveCaregiver, deleteCaregiver, listStaffForSelect, listElderly, assignCaregiver } from '@/api/institution'
import OpButtons from '@/components/common/OpButtons.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { getAvatar } from '@/utils/avatar'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  staffName: '',
  phone: '',
  position: '',
  elderlyName: ''
})

// 岗位选项（从护工表自身的 position 动态去重）
const positionOptions = ref([])

const loadPositions = async () => {
  try {
    // 从护工列表获取所有岗位去重
    const res = await listCaregivers({ pageNum: 1, pageSize: 200 })
    const records = res.data?.records || []
    const positions = [...new Set(records.map(r => r.position).filter(Boolean))]
    positionOptions.value = positions.map(p => ({ value: p, label: p }))
  } catch (e) {
    console.error(e)
  }
}

// 已成为护工的姓名集合
const caregiverNames = ref([])

const loadData = async () => {
  loading.value = true
  try {
    const res = await listCaregivers(query)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
    caregiverNames.value = tableData.value.map(r => r.staff_name)
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  query.pageNum = 1
  loadData()
}

const handleReset = () => {
  query.staffName = ''
  query.phone = ''
  query.position = ''
  query.elderlyName = ''
  query.pageNum = 1
  loadData()
}

// ---- 删除 ----
const deleteVisible = ref(false)
const currentRow = ref(null)

const handleDelete = (row) => {
  currentRow.value = row
  deleteVisible.value = true
}

const confirmDelete = async () => {
  try {
    await deleteCaregiver(currentRow.value.caregiverId)
    ElMessage.success('删除成功')
    deleteVisible.value = false
    loadData()
  } catch (e) {
    console.error(e)
  }
}

// ---- 选择人员弹窗 ----
const staffDialogVisible = ref(false)
const staffKeyword = ref('')
const staffPosition = ref('')
const staffList = ref([])
const staffPositionOptions = ref([])

const isCaregiver = (staffName) => caregiverNames.value.includes(staffName)

const toggleSelect = async (row) => {
  if (isCaregiver(row.staffName)) {
    try {
      const target = tableData.value.find(c => c.staff_name === row.staffName)
      if (target) {
        await deleteCaregiver(target.caregiverId)
        ElMessage.success(`已移除 ${row.staffName}`)
        loadData()
        fetchStaff()
      }
    } catch (e) {
      console.error(e)
    }
  } else {
    try {
      await saveCaregiver({
        staffName: row.staffName,
        phone: row.phone || '',
        dept: row.dept || '',
        position: row.position || '',
        avatar: getAvatar(row.staffName)
      })
      ElMessage.success(`已添加 ${row.staffName}`)
      loadData()
      fetchStaff()
    } catch (e) {
      console.error(e)
    }
  }
}

const fetchStaff = async () => {
  try {
    const params = { pageNum: 1, pageSize: 50 }
    if (staffKeyword.value) params.keyword = staffKeyword.value
    if (staffPosition.value) params.position = staffPosition.value
    const res = await listStaffForSelect(params)
    staffList.value = res.data?.records || []
    if (staffPositionOptions.value.length === 0) {
      const allRes = await listStaffForSelect({ pageNum: 1, pageSize: 200 })
      const allRecords = allRes.data?.records || []
      const positions = [...new Set(allRecords.map(r => r.position).filter(Boolean))]
      staffPositionOptions.value = positions.map(p => ({ value: p, label: p }))
    }
  } catch (e) {
    console.error('加载员工失败', e)
  }
}

const resetStaffSearch = () => {
  staffKeyword.value = ''
  staffPosition.value = ''
  fetchStaff()
}

const handleAdd = () => {
  staffDialogVisible.value = true
  staffKeyword.value = ''
  staffPosition.value = ''
  fetchStaff()
}

// ---- 分配老人 ----
const assignVisible = ref(false)
const currentCaregiver = ref(null)
const allElderlyList = ref([])
const elderlyKeyword = ref('')
const selectedElderlyIds = ref([])
const previouslyAssignedIds = ref([])  // 打开弹窗时已分配的老人ID
const elderlyTableRef = ref(null)

const filteredElderlyList = computed(() => {
  if (!elderlyKeyword.value) return allElderlyList.value
  const kw = elderlyKeyword.value.toLowerCase()
  return allElderlyList.value.filter(e =>
    (e.elderlyName || '').toLowerCase().includes(kw)
  )
})

const handleAssign = async (row) => {
  currentCaregiver.value = row
  assignVisible.value = true
  selectedElderlyIds.value = []
  previouslyAssignedIds.value = []

  // 加载所有老人列表
  try {
    const res = await listElderly({ pageNum: 1, pageSize: 200 })
    allElderlyList.value = res.data?.list || []
    // 已分配给当前护工的老人默认勾选
    const name = row.staff_name || row.staffName
    const preSelected = allElderlyList.value
      .filter(e => e.caregiverName === name)
      .map(e => e.elderlyId)
    previouslyAssignedIds.value = [...preSelected]  // 记录原始已分配列表
    if (preSelected.length > 0) {
      selectedElderlyIds.value = preSelected
      // 等 DOM 渲染后同步表格勾选状态
      await nextTick()
      const tableRef = elderlyTableRef.value
      if (tableRef) {
        allElderlyList.value.forEach(item => {
          if (preSelected.includes(item.elderlyId)) {
            tableRef.toggleRowSelection(item, true)
          }
        })
      }
    }
  } catch (e) {
    console.error('加载老人失败', e)
    allElderlyList.value = []
  }
}

const onElderlySelect = (rows) => {
  selectedElderlyIds.value = rows.map(r => r.elderlyId)
}

const confirmAssign = async () => {
  const caregiverName = currentCaregiver.value.staff_name || currentCaregiver.value.staffName

  // 计算需要取消分配的老人：之前已分配但现在未选中的
  const toUnassign = previouslyAssignedIds.value.filter(id => !selectedElderlyIds.value.includes(id))
  // 计算需要新分配或保持分配的老人
  const toAssign = selectedElderlyIds.value

  if (toAssign.length === 0 && toUnassign.length === 0) {
    ElMessage.warning('没有变更')
    return
  }

  let successCount = 0
  let unassignCount = 0

  // 取消分配：之前已分配但现在取消勾选的
  for (const eid of toUnassign) {
    try {
      await assignCaregiver(eid, { caregiverName: '' })
      unassignCount++
    } catch (e) {
      console.error('取消分配失败', e)
    }
  }

  // 分配：当前选中的老人
  for (const eid of toAssign) {
    try {
      await assignCaregiver(eid, { caregiverName })
      successCount++
    } catch (e) {
      console.error('分配失败', e)
    }
  }

  const parts = []
  if (successCount > 0) parts.push(`分配 ${successCount} 位`)
  if (unassignCount > 0) parts.push(`取消 ${unassignCount} 位`)
  if (parts.length > 0) {
    ElMessage.success(`成功为 ${caregiverName} ${parts.join('、')}老人`)
  }
  assignVisible.value = false
  loadData()
}

const caregiverActions = [
  { label: '分配老人', icon: UserFilled, onClick: (row) => handleAssign(row) },
  { label: '删除', type: 'danger', icon: Delete, onClick: (row) => handleDelete(row) }
]

onMounted(() => {
  loadPositions()
  loadData()
})
</script>

<style scoped lang="scss">
.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}
.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
