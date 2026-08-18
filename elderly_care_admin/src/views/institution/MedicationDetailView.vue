<template>
  <div class="medication-detail-page">
    <!-- 老人信息卡片 -->
    <div class="elderly-info-card" v-loading="infoLoading">
      <el-avatar :size="60" :src="elderlyInfo.avatar" v-if="elderlyInfo.avatar" />
      <el-avatar :size="60" v-else>{{ (elderlyInfo.elderlyName || '?').charAt(0) }}</el-avatar>
      <div class="info-items">
        <div class="info-row"><span class="label">老人：</span><span class="value">{{ elderlyInfo.elderlyName }}</span></div>
        <div class="info-row"><span class="label">身份证号：</span><span class="value">{{ elderlyInfo.idCard }}</span></div>
        <div class="info-row"><span class="label">床位：</span><span class="value">{{ elderlyInfo.bedNo }}</span></div>
      </div>
    </div>

    <!-- 新增按钮 -->
    <el-button type="primary" @click="goAdd" style="margin-bottom: 16px">新增</el-button>

    <!-- 登记记录表格 -->
    <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column label="登记日期" min-width="130">
        <template #default="{ row }">{{ $fmt(row.registerDate) || '--' }}</template>
      </el-table-column>
      <el-table-column prop="drugCount" label="登记药品品种数" min-width="120" align="center">
        <template #default="{ row }">{{ row.drugCount || 0 }}</template>
      </el-table-column>
      <el-table-column prop="handlerName" label="经办人" min-width="90" />
      <el-table-column prop="familyName" label="家属" min-width="80" />
      <el-table-column label="操作" width="200" align="center">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="goEdit(row)">编辑</el-button>
          <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          <el-button type="primary" link size="small" @click="goView(row)">查看详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrapper">
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchData"
        @current-change="fetchData"
      />
    </div>

    <!-- 删除确认弹窗 -->
    <el-dialog v-model="deleteDialogVisible" title="删除确认" width="400px">
      <p><strong>是否确认删除该用药登记</strong></p>
      <p style="color: #999; font-size: 13px">删除后将不可恢复</p>
      <template #footer>
        <el-button @click="deleteDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDelete">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()
const elderlyId = ref(parseInt(route.query.elderlyId) || 0)
const loading = ref(false)
const infoLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const elderlyInfo = ref({})
const deleteTarget = ref(null)
const deleteDialogVisible = ref(false)

const queryParams = reactive({
  registerDate: '',
  pageNum: 1,
  pageSize: 10
})

async function fetchElderlyInfo() {
  if (!elderlyId.value) return
  infoLoading.value = true
  try {
    const res = await request.get('/web/institution/medication-register/elderly-info', {
      params: { elderlyId: elderlyId.value }
    })
    elderlyInfo.value = res.data || {}
  } catch (e) {
    console.error(e)
  } finally {
    infoLoading.value = false
  }
}

async function fetchData() {
  if (!elderlyId.value) return
  loading.value = true
  try {
    const params = {
      elderlyId: elderlyId.value,
      registerDate: queryParams.registerDate || undefined,
      pageNum: queryParams.pageNum,
      pageSize: queryParams.pageSize
    }
    const res = await request.get('/web/institution/medication-register/detail-list', { params })
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

function goAdd() {
  router.push({
    path: '/institution/medication-add',
    query: { elderlyId: elderlyId.value, elderlyName: elderlyInfo.value.elderlyName, mode: 'add' }
  })
}

function goEdit(row) {
  router.push({
    path: '/institution/medication-add',
    query: { id: row.id, elderlyId: elderlyId.value, mode: 'edit' }
  })
}

function goView(row) {
  router.push({
    path: '/institution/medication-view',
    query: { id: row.id, elderlyId: elderlyId.value }
  })
}

function handleDelete(row) {
  deleteTarget.value = row
  deleteDialogVisible.value = true
}

async function confirmDelete() {
  if (!deleteTarget.value) return
  try {
    await request.delete(`/web/institution/medication-register/${deleteTarget.value.id}`)
    ElMessage.success('删除成功')
    deleteDialogVisible.value = false
    fetchData()
  } catch (e) {
    ElMessage.error('删除失败')
  }
}

onMounted(() => {
  fetchElderlyInfo()
  fetchData()
})
</script>

<style scoped>
.medication-detail-page { padding: 16px; }
.elderly-info-card {
  display: flex; align-items: center; gap: 16px;
  background: #fff; padding: 16px 24px; border-radius: 4px;
  margin-bottom: 16px; box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}
.info-items { flex: 1; }
.info-row { margin-bottom: 6px; font-size: 14px; }
.info-row .label { color: #909399; margin-right: 8px; }
.info-row .value { color: #303133; font-weight: 500; }
.pagination-wrapper { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
