<template>
  <CommonPage title="房间管理">
    <template #action>
      <el-button type="primary" @click="handleAdd">新增房间</el-button>
    </template>

    <el-table v-loading="loading" :data="tableData" border stripe>
      <el-table-column type="index" label="序号" width="60" :index="(index) => (query.pageNum - 1) * query.pageSize + index + 1" />
      <el-table-column prop="roomNo" label="房间号" min-width="80" />
      <el-table-column prop="floorNo" label="楼层" min-width="60" />
      <el-table-column prop="roomType" label="房间类型" min-width="100">
        <template #default="{ row }">{{ row.roomType || '--' }}</template>
      </el-table-column>
      <el-table-column label="床位数" min-width="70">
        <template #default="{ row }">
          {{ (row.occupiedBeds || 0) + '/' + (row.bedCount || 0) }}
        </template>
      </el-table-column>
      <el-table-column prop="elderlyNames" label="入住老人" min-width="160" show-overflow-tooltip>
        <template #default="{ row }">{{ row.elderlyNames || '--' }}</template>
      </el-table-column>
      <el-table-column label="创建时间" min-width="160" >
            <template #default="{ row }">{{ $fmt(row.createdAt) }}</template>
          </el-table-column>
      <el-table-column prop="creatorName" label="创建人" min-width="90" />
      <el-table-column label="操作" fixed="right" min-width="120" align="center">
        <template #default="{ row }">
          <OpButtons :row="row" :actions="roomActions" />
        </template>
      </el-table-column>
      <template #empty>
        <EmptyState description="暂无房间数据" />
      </template>
    </el-table>

    <el-pagination
      v-model:current-page="query.pageNum"
      v-model:page-size="query.pageSize"
      :total="total"
      :page-sizes="[10, 20, 50]"
      layout="total, sizes, prev, pager, next, jumper"
      class="pagination"
      @change="loadData"
    />

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑房间' : '新增房间'" width="540px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="95px">
        <el-form-item label="房间号：" prop="roomNo">
          <el-input v-model="form.roomNo" :placeholder="isEdit ? '' : '请输入房间号'" />
        </el-form-item>
        <el-form-item label="房间类型：" prop="roomType">
          <el-select v-model="form.roomType" placeholder="请选择" style="width: 100%" @change="onRoomTypeChange">
            <el-option v-for="item in roomTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属楼层：" prop="floorNo">
          <el-select v-model="form.floorNo" placeholder="请选择" style="width: 100%">
            <el-option v-for="item in floorOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="床位数：" prop="bedCount">
          <el-input v-model.number="form.bedCount" placeholder="请输入床位数" />
        </el-form-item>
        <el-form-item label="房间图片：">
          <el-upload
            class="uploader"
            action="#"
            :auto-upload="false"
            :show-file-list="false"
            :on-change="handleImageChange"
            accept="image/*"
          >
            <img v-if="form.imageUrl" :src="form.imageUrl" class="uploaded-img" />
            <el-icon v-else class="uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 删除确认弹窗 -->
    <el-dialog v-model="deleteVisible" title="删除确认" width="420px" :close-on-click-modal="false" :show-close="true">
      <div style="padding: 10px 0">
        <p v-if="deleteInfo.canDelete === false" style="font-size: 15px; font-weight: 500; color: #303133; margin-bottom: 8px">该房间关联了若干床位</p>
        <p v-else style="font-size: 15px; font-weight: 500; color: #303133; margin-bottom: 8px">是否确认删除该房间</p>
        <p v-if="deleteInfo.canDelete === false" style="font-size: 13px; color: #909399">暂不支持删除操作</p>
        <p v-else style="font-size: 13px; color: #909399">删除后将不可恢复</p>
      </div>
      <template #footer>
        <el-button @click="deleteVisible = false">取消</el-button>
        <el-button type="primary" :disabled="deleteInfo.canDelete === false" @click="confirmDelete">确定</el-button>
      </template>
    </el-dialog>
  </CommonPage>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import CommonPage from '@/components/common/CommonPage.vue'
import OpButtons from '@/components/common/OpButtons.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { listRooms, saveRoom, updateRoom, deleteRoom, listFloors, listRoomTypes } from '@/api/institution'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const deleteVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const currentId = ref(null)

const form = reactive({ roomNo: '', roomType: '', floorNo: '', bedCount: null, imageUrl: '' })
const rules = {
  roomNo: [{ required: true, message: '请输入房间号', trigger: 'blur' }],
  roomType: [{ required: true, message: '请选择房间类型', trigger: 'change' }],
  floorNo: [{ required: true, message: '请选择所属楼层', trigger: 'change' }],
  bedCount: [{ required: true, message: '请输入床位数', trigger: 'blur' }]
}

const deleteInfo = reactive({
  canDelete: null,
  message: ''
})

const roomTypeOptions = ref([])

const loadRoomTypes = async () => {
  try {
    const res = await listRoomTypes({ pageNum: 1, pageSize: 100 })
    roomTypeOptions.value = (res.data?.records || []).map(item => ({
      value: item.typeName,
      label: item.typeName,
      bedCount: item.bedCount
    }))
  } catch (e) {
    console.error('加载房型失败', e)
  }
}

// 选中房间类型时，床位数自动跟随房型管理里的标准床位数
const onRoomTypeChange = (typeName) => {
  const opt = roomTypeOptions.value.find(o => o.value === typeName)
  if (opt && opt.bedCount != null) {
    form.bedCount = opt.bedCount
  }
}

const floorOptions = ref([])

const query = reactive({
  pageNum: 1,
  pageSize: 10
})

const loadFloors = async () => {
  try {
    const res = await listFloors({ pageNum: 1, pageSize: 100 })
    const records = res.data?.records || []
    floorOptions.value = records.map(r => ({ value: r.floorNo, label: r.floorNo }))
  } catch (e) {
    console.error(e)
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await listRooms(query)
    const data = res.data || {}
    tableData.value = data.records || []
    total.value = data.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, { roomNo: '', roomType: '', floorNo: '', bedCount: null, imageUrl: '' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  currentId.value = row.roomId
  Object.assign(form, {
    roomNo: row.roomNo || '',
    roomType: row.roomType || '',
    floorNo: row.floorNo || '',
    bedCount: row.bedCount || null,
    imageUrl: row.imageUrl || ''
  })
  // 编辑时按房型标准对齐床位数，避免类型与床位数割裂
  onRoomTypeChange(row.roomType)
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  currentId.value = row.roomId
  deleteInfo.canDelete = null
  deleteInfo.message = ''
  deleteVisible.value = true

  try {
    const res = await deleteRoom(currentId.value)
    const data = res.data || {}
    if (data.canDelete === false) {
      deleteInfo.canDelete = false
    } else {
      deleteInfo.canDelete = true
    }
  } catch (e) {
    console.error(e)
    deleteInfo.canDelete = true
  }
}

const confirmDelete = async () => {
  if (deleteInfo.canDelete === false) return
  try {
    await deleteRoom(currentId.value)
    ElMessage.success('删除成功')
    deleteVisible.value = false
    loadData()
  } catch (e) {
    console.error(e)
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      if (isEdit.value) {
        await updateRoom(currentId.value, form)
        ElMessage.success('更新成功')
      } else {
        await saveRoom({ ...form, creatorName: '管理员' })
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      loadData()
    } catch (e) {
      console.error(e)
    }
  })
}

const handleImageChange = (file) => {
  const reader = new FileReader()
  reader.onload = (e) => {
    form.imageUrl = e.target.result
  }
  reader.readAsDataURL(file.raw)
}

const roomActions = [
  { label: '编辑', icon: Edit, onClick: (row) => handleEdit(row) },
  { label: '删除', icon: Delete, onClick: (row) => handleDelete(row) }
]

onMounted(() => {
  loadRoomTypes()
  loadFloors()
  loadData()
})
</script>

<style scoped lang="scss">
.pagination {
  margin-top: 16px;
  justify-content: flex-end;
}
.uploader {
  :deep(.el-upload) {
    width: 64px;
    height: 64px;
    border: 1px dashed #dcdfe6;
    border-radius: 4px;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    &:hover { border-color: #409eff; }
  }
}
.uploader-icon { font-size: 24px; color: #8c939d; }
.uploaded-img { width: 64px; height: 64px; object-fit: cover; border-radius: 4px; }
</style>
