<template>
  <div class="bed-manage-page">
    <!-- 左侧房间树 -->
    <div class="left-panel">
      <div class="panel-title">房间列表</div>
      <div class="room-tree">
        <div v-for="floor in floorList" :key="floor.floorNo" class="floor-group">
          <div class="floor-label">{{ floor.floorNo }}楼</div>
          <div
            v-for="room in floor.rooms"
            :key="room.roomId"
            class="room-item"
            :class="{ active: selectedRoomNo === room.roomNo }"
            @click="selectRoom(room)"
          >
            {{ room.roomNo }}
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧床位列表 -->
    <div class="right-panel">
      <div class="panel-header">
        <el-button type="primary" @click="handleAdd">新增床位</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column type="index" label="序号" width="60" :index="(index) => (query.pageNum - 1) * query.pageSize + index + 1" />
        <el-table-column prop="bedNo" label="床位号" min-width="90" />
        <el-table-column label="入住老人" min-width="140">
          <template #default="{ row }">
            <div v-if="row.elderlyName" class="elderly-cell">
              <el-avatar :size="32" :src="getAvatar(row)" style="flex-shrink:0">
                {{ row.elderlyName?.charAt(0) }}
              </el-avatar>
              <span>{{ row.elderlyName }}</span>
            </div>
            <span v-else>--</span>
          </template>
        </el-table-column>
        <el-table-column prop="monthlyRate" label="床位月价格" min-width="110">
          <template #default="{ row }">
            <span class="price-text">{{ row.monthlyRate || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="creatorName" label="创建人" min-width="90" />
        <el-table-column label="创建日期" min-width="150" >
            <template #default="{ row }">{{ $fmt(row.createdAt) }}</template>
          </el-table-column>
        <el-table-column prop="status" label="状态" min-width="90">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="160" fixed="right" align="center">
          <template #default="{ row }">
            <OpButtons :row="row" :actions="bedActions" />
          </template>
        </el-table-column>
        <template #empty>
          <EmptyState description="暂无床位数据，请先在左侧选择房间" />
        </template>
      </el-table>

      <div class="pagination-wrap">
        <span class="total-text">共 {{ total }} 条</span>
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="prev, pager, next, sizes, jumper"
          small
          @change="loadData"
        />
      </div>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑床位' : '新增床位'" width="480px" :close-on-click-modal="false">
      <el-form :model="form" label-width="90px">
        <el-form-item label="房间号：">
          <span v-if="isEdit">{{ form.roomNo }}</span>
          <span v-else-if="selectedRoomNo">{{ selectedRoomNo }}</span>
          <span v-else style="color:#999">请先在左侧选择房间</span>
        </el-form-item>
        <el-form-item label="*床位号：" required>
          <el-input v-model="form.bedNo" placeholder="请输入床位号" />
        </el-form-item>
        <el-form-item v-if="!isEdit" label="月价格：">
          <el-input-number v-model="form.monthlyRate" :min="0" :precision="2" placeholder="月价格" style="width:100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 删除确认弹窗 -->
    <el-dialog v-model="deleteDialogVisible" title="删除确认" width="400px" :close-on-click-modal="false">
      <div v-if="deleteRow?.currentElderlyId" class="delete-content">
        <p class="delete-title">该床位关联了老人</p>
        <p class="delete-desc">暂不支持删除操作</p>
      </div>
      <div v-else class="delete-content">
        <p class="delete-title">是否确认删除该床位</p>
        <p class="delete-desc">删除后将不可恢复</p>
      </div>
      <template #footer>
        <el-button @click="deleteDialogVisible = false">取消</el-button>
        <el-button type="primary" :disabled="!!deleteRow?.currentElderlyId" @click="confirmDelete">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Edit, Delete } from '@element-plus/icons-vue'
import { listBeds, saveBed, updateBed, deleteBed, bedRoomTree } from '@/api/institution'
import OpButtons from '@/components/common/OpButtons.vue'
import EmptyState from '@/components/common/EmptyState.vue'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const deleteDialogVisible = ref(false)
const deleteRow = ref(null)
const selectedRoomNo = ref('')
const selectedFloorNo = ref('')

// 房间树数据
const rawTree = ref([])

// 按楼层分组的房间列表
const floorList = computed(() => {
  const map = {}
  rawTree.value.forEach(item => {
    const fn = item.floorNo || '未分配'
    if (!map[fn]) map[fn] = { floorNo: fn, rooms: [] }
    if (item.roomId) {
      map[fn].rooms.push({
        roomId: item.roomId,
        roomNo: item.roomNo,
        bedCount: item.bedCount || 0
      })
    }
  })
  return Object.values(map).sort((a, b) => a.floorNo.localeCompare(b.floorNo))
})

const query = reactive({ pageNum: 1, pageSize: 10 })

const form = reactive({
  bedId: null,
  bedNo: '',
  roomNo: '',
  monthlyRate: 0
})

// 加载房间树
const loadTree = async () => {
  try {
    const res = await bedRoomTree()
    rawTree.value = res.data || []
    // 默认选中第一个有房间的楼层
    if (rawTree.value.length > 0 && !selectedRoomNo.value) {
      const firstRoom = rawTree.value.find(r => r.roomId)
      if (firstRoom) selectRoom(firstRoom)
    }
  } catch (e) {
    console.error(e)
  }
}

// 选择房间
const selectRoom = (room) => {
  selectedRoomNo.value = room.roomNo
  // 找到所属楼层
  const parent = rawTree.value.find(r => r.roomId === room.roomId)
  if (parent) selectedFloorNo.value = parent.floorNo
  query.pageNum = 1
  loadData()
}

// 加载床位数据
const loadData = async () => {
  loading.value = true
  try {
    const params = { ...query }
    if (selectedRoomNo.value) params.roomNo = selectedRoomNo.value
    const res = await listBeds(params)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

// 新增
const handleAdd = () => {
  if (!selectedRoomNo.value) {
    ElMessage.warning('请先在左侧选择一个房间')
    return
  }
  isEdit.value = false
  form.bedId = null
  form.bedNo = ''
  form.monthlyRate = 1000
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  isEdit.value = true
  form.bedId = row.bedId
  form.bedNo = row.bedNo
  form.roomNo = row.roomNo
  form.monthlyRate = row.monthlyRate || 0
  dialogVisible.value = true
}

// 删除
const handleDelete = (row) => {
  deleteRow.value = row
  deleteDialogVisible.value = true
}

// 确认删除
const confirmDelete = async () => {
  if (!deleteRow.value) return
  try {
    await deleteBed(deleteRow.value.bedId)
    ElMessage.success('删除成功')
    deleteDialogVisible.value = false
    loadData()
    loadTree()
  } catch (e) {
    console.error(e)
  }
}

// 提交保存
const handleSubmit = async () => {
  if (!form.bedNo.trim()) {
    ElMessage.warning('请输入床位号')
    return
  }
  try {
    const data = {
      bedNo: form.bedNo.trim(),
      roomNo: isEdit ? form.roomNo : selectedRoomNo.value,
      monthlyRate: form.monthlyRate,
      creatorName: '管理员'
    }
    if (isEdit.value) {
      await updateBed(form.bedId, data)
      ElMessage.success('更新成功')
    } else {
      await saveBed(data)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
    loadTree()
  } catch (e) {
    console.error(e)
  }
}

// 头像
const getAvatar = (row) => {
  if (row.elderlyAvatar) return row.elderlyAvatar
  const gender = row.elderlyGender
  const seed = row.currentElderlyId || 1
  if (gender === '男' || gender === 'M') {
    return `https://randomuser.me/api/portraits/men/${seed % 70}.jpg`
  }
  return `https://randomuser.me/api/portraits/women/${seed % 70}.jpg`
}

// 状态标签
const statusType = (s) => ({ '已入住': 'danger', '已预定': 'warning', '空置': 'success', 'OCCUPIED': 'danger', 'RESERVED': 'warning', 'AVAILABLE': 'success' }[s] || 'info')
const statusLabel = (s) => ({ 'AVAILABLE': '空置', 'OCCUPIED': '已入住', 'RESERVED': '已预定' }[s] || s || '--')

const bedActions = [
  { label: '编辑', icon: Edit, onClick: (row) => handleEdit(row) },
  { label: '删除', icon: Delete, onClick: (row) => handleDelete(row) }
]

onMounted(() => {
  loadTree()
})
</script>

<style scoped lang="scss">
.bed-manage-page {
  display: flex;
  gap: 16px;
  height: calc(100vh - 120px);
  padding: 16px;
  background: #f5f7fa;
}

.left-panel {
  width: 200px;
  flex-shrink: 0;
  background: #fff;
  border-radius: 8px;
  padding: 16px 12px;
  overflow-y: auto;

  .panel-title {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 12px;
  }

  .floor-group {
    margin-bottom: 12px;

    .floor-label {
      font-size: 13px;
      font-weight: 600;
      color: #606266;
      margin-bottom: 6px;
      padding-left: 4px;
    }

    .room-item {
      padding: 8px 16px;
      font-size: 14px;
      color: #303133;
      cursor: pointer;
      border-radius: 6px;
      transition: all 0.2s;
      margin-bottom: 2px;

      &:hover {
        background: #ecf5ff;
        color: #409eff;
      }

      &.active {
        background: #409eff;
        color: #fff;
        font-weight: 500;
      }
    }
  }
}

.right-panel {
  flex: 1;
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;

  .panel-header {
    margin-bottom: 16px;
  }

  .elderly-cell {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .price-text {
    color: #409eff;
    font-weight: 500;
  }

  .pagination-wrap {
    margin-top: 16px;
    display: flex;
    align-items: center;
    justify-content: space-between;

    .total-text {
      font-size: 13px;
      color: #909399;
    }
  }
}

.delete-content {
  text-align: left;
  padding: 8px 0;

  .delete-title {
    font-size: 15px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 6px;
  }

  .delete-desc {
    font-size: 13px;
    color: #909399;
  }
}
</style>
