<template>
  <CommonPage title="楼层管理">
    <template #action>
      <el-button type="primary" @click="handleAdd">新增楼层</el-button>
    </template>

    <el-table v-loading="loading" :data="tableData" border stripe>
      <el-table-column type="index" label="序号" width="60" :index="(index) => (query.pageNum - 1) * query.pageSize + index + 1" />
      <el-table-column prop="floorNo" label="楼层" min-width="100" />
      <el-table-column prop="roomCount" label="关联房间数" min-width="120">
        <template #default="{ row }">
          <el-link type="primary" :underline="false">{{ row.roomCount || 0 }}</el-link>
        </template>
      </el-table-column>
      <el-table-column prop="creatorName" label="创建人" min-width="120" />
      <el-table-column label="创建时间" min-width="170" >
            <template #default="{ row }">{{ $fmt(row.createdAt) }}</template>
          </el-table-column>
      <el-table-column label="操作" fixed="right" min-width="120" align="center">
        <template #default="{ row }">
          <OpButtons :row="row" :actions="floorActions" />
        </template>
      </el-table-column>
      <template #empty>
        <EmptyState description="暂无楼层数据" />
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
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑楼层' : '新增楼层'" width="500px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="楼层号：" prop="floorNo">
          <el-input v-model="form.floorNo" :placeholder="isEdit ? '' : '请输入楼层号'" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 删除确认弹窗 -->
    <el-dialog v-model="deleteVisible" title="删除确认" width="420px" :close-on-click-modal="false" :show-close="true">
      <div v-if="deleteInfo.canDelete === false" style="padding: 10px 0">
        <p style="font-size: 15px; font-weight: 500; color: #303133; margin-bottom: 8px">{{ deleteInfo.title }}</p>
        <p style="font-size: 13px; color: #909399">{{ deleteInfo.subtitle }}</p>
      </div>
      <div v-else style="padding: 10px 0">
        <p style="font-size: 15px; font-weight: 500; color: #303133; margin-bottom: 8px">是否确认删除该楼层</p>
        <p style="font-size: 13px; color: #909399">删除后将不可恢复</p>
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
import { Edit, Delete } from '@element-plus/icons-vue'
import CommonPage from '@/components/common/CommonPage.vue'
import OpButtons from '@/components/common/OpButtons.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { listFloors, saveFloor, updateFloor, deleteFloor } from '@/api/institution'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const deleteVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const currentId = ref(null)

const form = reactive({ floorNo: '' })
const rules = {
  floorNo: [{ required: true, message: '请输入楼层号', trigger: 'blur' }]
}

const deleteInfo = reactive({
  canDelete: null,
  title: '',
  subtitle: ''
})

const query = reactive({
  pageNum: 1,
  pageSize: 10
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await listFloors(query)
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
  form.floorNo = ''
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  currentId.value = row.floorId
  form.floorNo = row.floorNo
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  currentId.value = row.floorId
  deleteInfo.canDelete = null
  deleteInfo.title = ''
  deleteInfo.subtitle = ''
  deleteVisible.value = true

  // 先查询是否可删
  try {
    const res = await deleteFloor(currentId.value)
    const data = res.data || {}
    if (data.canDelete === false) {
      deleteInfo.canDelete = false
      deleteInfo.title = '该楼层关联了若干房间'
      deleteInfo.subtitle = '暂不支持删除操作'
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
    await deleteFloor(currentId.value)
    ElMessage.success('删除成功')
    deleteVisible.value = false
    loadData()
  } catch (e) {
    console.error(e)
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    ElMessage.warning('请检查表单填写是否正确')
    return
  }
  try {
    console.log('[FloorView DEBUG] isEdit:', isEdit.value, 'currentId:', currentId.value, 'floorNo:', form.floorNo)
    if (isEdit.value) {
      const res = await updateFloor(currentId.value, { floorNo: form.floorNo })
      console.log('[FloorView DEBUG] updateFloor response:', JSON.stringify(res))
      ElMessage.success(`更新成功：${form.floorNo} (id=${currentId.value})`)
    } else {
      await saveFloor({ floorNo: form.floorNo, creatorName: '管理员' })
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    // 延迟 300ms 刷新，确保后端事务已提交
    setTimeout(() => loadData(), 300)
  } catch (e) {
    console.error(e)
    ElMessage.error('操作失败，请重试')
  }
}

const floorActions = [
  { label: '编辑', icon: Edit, onClick: (row) => handleEdit(row) },
  { label: '删除', icon: Delete, onClick: (row) => handleDelete(row) }
]

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.pagination {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
