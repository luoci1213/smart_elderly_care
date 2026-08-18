<template>
  <CommonPage title="推荐人管理">
    <template #action>
      <el-button type="primary" @click="handleAdd">新增推荐人</el-button>
      <el-button @click="showRewardSettings = true">积分奖励设置</el-button>
    </template>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input v-model="query.name" placeholder="姓名" clearable style="width: 180px" @keyup.enter="handleSearch" />
      <el-input v-model="query.phone" placeholder="手机号" clearable style="width: 180px" @keyup.enter="handleSearch" />
      <el-select v-model="query.organization" placeholder="所属组织" clearable style="width: 200px">
        <el-option v-for="o in orgOptions" :key="o.partnerOrgId" :label="o.orgName" :value="o.orgName" />
      </el-select>
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>

    <!-- 数据表格 -->
    <el-table v-loading="loading" :data="tableData" border stripe>
      <el-table-column type="index" label="序号" width="60" :index="(index) => (query.pageNum - 1) * query.pageSize + index + 1" />
      <el-table-column prop="name" label="姓名" min-width="90" />
      <el-table-column prop="gender" label="性别" min-width="60" align="center" />
      <el-table-column prop="phone" label="联系方式" min-width="130" />
      <el-table-column label="所属组织" min-width="160">
        <template #default="{ row }">
          <span class="link-num">{{ row.orgName || row.organization || '--' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="referralCount" label="推荐人次" min-width="90" align="center">
        <template #default="{ row }"><span class="link-num">{{ row.referralCount || 0 }}</span></template>
      </el-table-column>
      <el-table-column prop="points" label="推荐积分" min-width="90" align="center">
        <template #default="{ row }"><span class="link-num">{{ row.points || 0 }}</span></template>
      </el-table-column>
      <el-table-column label="操作" fixed="right" min-width="120" align="center">
        <template #default="{ row }">
          <OpButtons :row="row" :actions="recommenderActions" />
        </template>
      </el-table-column>
      <template #empty>
        <EmptyState description="暂无推荐人数据" />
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
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑推荐人' : '新增推荐人'" width="500px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="姓名：" prop="name">
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="性别：" prop="gender">
          <el-select v-model="form.gender" placeholder="请选择" style="width: 100%">
            <el-option label="男" value="男" />
            <el-option label="女" value="女" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系方式：" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入联系方式" />
        </el-form-item>
        <el-form-item label="所属组织：" prop="orgId">
          <el-select v-model="form.orgId" placeholder="请选择合作组织" clearable filterable style="width: 100%">
            <el-option v-for="o in orgOptions" :key="o.partnerOrgId" :label="o.orgName" :value="o.partnerOrgId" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 积分奖励设置弹窗（占位） -->
    <el-dialog v-model="showRewardSettings" title="积分奖励设置" width="480px" :close-on-click-modal="false">
      <div style="padding: 20px 0; text-align: center; color: #909399;">
        <p>积分奖励规则配置功能开发中...</p>
        <p style="margin-top: 8px; font-size: 13px;">可设置：每成功推荐一人获得积分数、积分兑换规则等</p>
      </div>
      <template #footer>
        <el-button @click="showRewardSettings = false">关闭</el-button>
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
import { listRecommenders, saveRecommender, updateRecommender, deleteRecommender, listAllPartnerOrgs } from '@/api/institution'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const showRewardSettings = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const currentId = ref(null)
const orgOptions = ref([])

const form = reactive({ name: '', gender: '男', phone: '', orgId: null })
const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  phone: [{ required: true, message: '请输入联系方式', trigger: 'blur' }]
}

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  name: '',
  phone: '',
  organization: ''
})

// 加载合作组织下拉选项
const loadOrgOptions = async () => {
  try {
    const res = await listAllPartnerOrgs()
    orgOptions.value = res.data?.records || []
  } catch (e) {
    console.error('加载合作组织失败', e)
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await listRecommenders(query)
    const data = res.data || {}
    tableData.value = data.records || []
    total.value = data.total || 0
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
  query.name = ''
  query.phone = ''
  query.organization = ''
  query.pageNum = 1
  loadData()
}

const handleAdd = () => {
  isEdit.value = false
  currentId.value = null
  Object.assign(form, { name: '', gender: '男', phone: '', orgId: null })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  currentId.value = row.referrerId
  Object.assign(form, {
    name: row.name || '',
    gender: row.gender || '男',
    phone: row.phone || '',
    orgId: row.orgId || null
  })
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await deleteRecommender(row.referrerId)
    ElMessage.success('删除成功')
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
        await updateRecommender(currentId.value, form)
        ElMessage.success('更新成功')
      } else {
        await saveRecommender({ ...form, creatorName: '管理员' })
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      loadData()
    } catch (e) {
      console.error(e)
    }
  })
}

const recommenderActions = [
  { label: '编辑', icon: Edit, onClick: (row) => handleEdit(row) },
  { label: '删除', icon: Delete, onClick: (row) => handleDelete(row) }
]

onMounted(() => {
  loadData()
  loadOrgOptions()
})
</script>

<style scoped lang="scss">
.search-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}
.pagination {
  margin-top: 16px;
  justify-content: flex-end;
}
.link-num {
  color: #409eff;
  font-weight: 500;
}
</style>
