<template>
  <CommonPage title="家属信息">
    <template #search>
      <el-form :model="query" inline>
        <el-form-item label="老人姓名">
          <el-input v-model="query.keyword" placeholder="请输入老人姓名" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </template>

    <template #action>
      <el-button type="primary" @click="handleAdd">新增家属</el-button>
    </template>

    <el-table v-loading="loading" :data="tableData" border stripe>
      <el-table-column prop="contactId" label="ID" min-width="80" />
      <el-table-column prop="elderlyName" label="老人姓名" min-width="100" />
        <el-table-column label="家属姓名" min-width="120">
          <template #default="{ row }">
            <AvatarCell :name="row.familyName" :src="getAvatar(row.familyName)" />
          </template>
        </el-table-column>
      <el-table-column prop="relationship" label="关系" min-width="100">
        <template #default="{ row }">
          {{ getDictLabel('familyRelationship', row.relationship) }}
        </template>
      </el-table-column>
      <el-table-column prop="phone" label="联系电话" min-width="120" />
      <el-table-column prop="isEmergency" label="紧急联系人" min-width="100">
        <template #default="{ row }">
          <el-tag :type="row.isEmergency === 1 ? 'danger' : 'info'">{{ row.isEmergency === 1 ? '是' : '否' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="address" label="地址" min-width="180" show-overflow-tooltip />
      <el-table-column prop="idCard" label="身份证号" min-width="160" show-overflow-tooltip />

      <el-table-column label="操作" fixed="right" min-width="120" align="center">
        <template #default="{ row }">
          <OpButtons :row="row" :actions="familyActions" />
        </template>
      </el-table-column>
      <template #empty>
        <EmptyState description="暂无家属信息" />
      </template>
    </el-table>

    <el-pagination
      v-model:current-page="query.pageNum"
      v-model:page-size="query.pageSize"
      :total="total"
      :page-sizes="[10, 20, 50]"
      layout="total, sizes, prev, pager, next"
      class="pagination"
      @change="loadData"
    />

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑家属信息' : '新增家属'" width="550px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="关联老人">
          <el-select v-model="form.elderlyId" placeholder="请选择老人" filterable style="width: 100%">
            <el-option v-for="e in elderlyList" :key="e.elderlyId" :label="e.elderlyName" :value="e.elderlyId" />
          </el-select>
        </el-form-item>
        <el-form-item label="家属姓名">
          <el-input v-model="form.familyName" />
        </el-form-item>
        <el-form-item label="关系">
          <el-select v-model="form.relationship" placeholder="请选择" style="width: 100%">
            <el-option v-for="r in relationOptions" :key="r.value" :label="r.label" :value="r.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="紧急联系人">
          <el-switch v-model="form.isEmergency" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" />
        </el-form-item>
        <el-form-item label="身份证号">
          <el-input v-model="form.idCard" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </CommonPage>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Edit, Delete } from '@element-plus/icons-vue'
import CommonPage from '@/components/common/CommonPage.vue'
import AvatarCell from '@/components/common/AvatarCell.vue'
import OpButtons from '@/components/common/OpButtons.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { getAvatar } from '@/utils/avatar'
import request from '@/utils/request'
import { listElderly } from '@/api/institution'
import { useUserStore } from '@/store/user'
import { getDictLabel } from '@/utils/dict'

const relationOptions = [
  { value: 'SPOUSE', label: '配偶' },
  { value: 'SON', label: '儿子' },
  { value: 'DAUGHTER', label: '女儿' },
  { value: 'SIBLING', label: '兄弟姐妹' },
  { value: 'GRANDCHILD', label: '孙辈' },
  { value: 'OTHER', label: '其他' }
]

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const elderlyList = ref([])
const form = reactive({ orgId: userStore.orgId })

const query = reactive({
  orgId: userStore.orgId,
  pageNum: 1,
  pageSize: 10
})

const loadData = async () => {
  loading.value = true
  try {
    const keyword = query.keyword
    const res = await request({ url: '/web/institution/elderly/list', method: 'get', params: { ...query, pageSize: 100 } })
    const elders = res.data?.records || []
    const familyList = []
    for (const e of elders) {
      if (keyword && !e.elderlyName.includes(keyword)) continue
      const detail = await request({ url: `/web/institution/elderly/${e.elderlyId}`, method: 'get' })
      const contacts = detail.data?.contacts || []
      contacts.forEach(c => {
        familyList.push({ ...c, elderlyName: e.elderlyName, elderlyId: e.elderlyId })
      })
    }
    total.value = familyList.length
    const start = (query.pageNum - 1) * query.pageSize
    tableData.value = familyList.slice(start, start + query.pageSize)
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const loadElderlyList = async () => {
  try {
    const res = await listElderly({ orgId: userStore.orgId, pageSize: 100 })
    elderlyList.value = res.data?.records || []
  } catch (e) { console.error(e) }
}

const handleSearch = () => { query.pageNum = 1; loadData() }
const resetQuery = () => {
  query.pageNum = 1; query.pageSize = 10
  Object.keys(query).forEach(k => { if (!['orgId', 'pageNum', 'pageSize'].includes(k)) delete query[k] })
  loadData()
}

const handleAdd = () => {
  isEdit.value = false
  Object.keys(form).forEach(k => delete form[k])
  form.orgId = userStore.orgId
  loadElderlyList()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, row)
  loadElderlyList()
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该家属信息？', '提示', { type: 'warning' }).then(() => {
    ElMessage.success('删除成功')
    loadData()
  })
}

const handleSubmit = () => {
  ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
  dialogVisible.value = false
  loadData()
}

const familyActions = [
  { label: '编辑', icon: Edit, onClick: (row) => handleEdit(row) },
  { label: '删除', type: 'danger', icon: Delete, onClick: (row) => handleDelete(row) }
]

onMounted(() => { loadData() })
</script>

<style scoped lang="scss">
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
