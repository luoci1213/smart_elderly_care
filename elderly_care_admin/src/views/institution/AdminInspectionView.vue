<template>
  <div class="admin-inspection-page">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :model="query" inline>
        <el-form-item label="查房人">
          <el-input v-model="query.inspector" placeholder="请输入" clearable style="width:200px" />
        </el-form-item>
        <el-form-item label="记录时间">
          <el-date-picker v-model="query.dateRange" type="daterange" range-separator="-"
            start-placeholder="请选择" end-placeholder="请选择" value-format="YYYY-MM-DD"
            style="width:260px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      <el-button type="primary" @click="openAddDialog">+ 新增查房记录</el-button>
    </div>

    <!-- 表格 -->
    <div class="table-wrap">
      <el-table :data="tableData" border v-loading="loading"
        :header-cell-style="{ background:'#f5f7fa', color:'#606266', fontWeight:'normal', fontSize:'14px' }"
        :row-style="{ fontSize:'14px' }" style="width:100%">
        <el-table-column type="index" label="序号" width="80" align="center" />
        <el-table-column prop="inspector" label="查房人" min-width="160" align="left" />
        <el-table-column label="记录时间" min-width="180" align="left">
          <template #default="{ row }">{{ row.inspectDate || row.createdAt || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="120" align="left">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页 -->
    <div class="pagination-wrap">
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize"
        :total="total" layout="total, prev, pager, next, jumper" @change="loadData" />
    </div>

    <!-- 详情/新增弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="720px" destroy-on-close>
      <div class="breadcrumb" v-if="isAdd">
        <span>行政查房</span> / <span>新增行政查房</span>
      </div>

      <div class="inspection-detail" v-if="isAdd">
        <!-- 基本信息（新增时显示） -->
        <section class="inspect-section" v-if="isAdd">
          <h4 class="section-title"><span class="title-dot"></span>基本信息</h4>
          <div class="field-group">
            <div class="field-item half">
              <label>查房人 <em>*</em></label>
              <el-input v-model="formData.inspector" placeholder="请输入查房人姓名" />
            </div>
            <div class="field-item half">
              <label>查房日期</label>
              <el-date-picker v-model="formData.inspectDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width:100%" />
            </div>
            <div class="field-item half">
              <label>所属部门</label>
              <el-input v-model="formData.deptName" placeholder="请输入部门" />
            </div>
          </div>
        </section>

        <!-- 生活护理 -->
        <section class="inspect-section">
          <h4 class="section-title"><span class="title-dot"></span>生活护理</h4>
          <div class="field-group">
            <div class="field-item">
              <label>情况概览</label>
              <p v-if="isView">{{ formData.livingCareOverview || '无' }}</p>
              <el-input v-else type="textarea" :rows="3" v-model="formData.livingCareOverview" placeholder="请输入生活护理情况概览" />
            </div>
            <div class="field-item">
              <label>处置意见</label>
              <p v-if="isView">{{ formData.livingCareHandling || '无' }}</p>
              <el-input v-else type="textarea" :rows="3" v-model="formData.livingCareHandling" placeholder="请输入处置意见" />
            </div>
          </div>
        </section>

        <!-- 医疗护理 -->
        <section class="inspect-section">
          <h4 class="section-title"><span class="title-dot"></span>医疗护理</h4>
          <div class="field-group">
            <div class="field-item">
              <label>情况概览</label>
              <p v-if="isView">{{ formData.medicalCareOverview || '无' }}</p>
              <el-input v-else type="textarea" :rows="3" v-model="formData.medicalCareOverview" placeholder="请输入医疗护理情况概览" />
            </div>
            <div class="field-item">
              <label>处置意见</label>
              <p v-if="isView">{{ formData.medicalCareHandling || '无' }}</p>
              <el-input v-else type="textarea" :rows="3" v-model="formData.medicalCareHandling" placeholder="请输入处置意见" />
            </div>
          </div>
        </section>

        <!-- 后勤保障 -->
        <section class="inspect-section">
          <h4 class="section-title"><span class="title-dot"></span>后勤保障</h4>
          <div class="field-group">
            <div class="field-item">
              <label>情况概览</label>
              <p v-if="isView">{{ formData.logisticsOverview || '无' }}</p>
              <el-input v-else type="textarea" :rows="3" v-model="formData.logisticsOverview" placeholder="请输入后勤保障情况概览" />
            </div>
            <div class="field-item">
              <label>处置意见</label>
              <p v-if="isView">{{ formData.logisticsHandling || '无' }}</p>
              <el-input v-else type="textarea" :rows="3" v-model="formData.logisticsHandling" placeholder="请输入处置意见" />
            </div>
          </div>
        </section>

        <!-- 安全隐患 -->
        <section class="inspect-section">
          <h4 class="section-title"><span class="title-dot"></span>安全隐患</h4>
          <div class="field-group">
            <div class="field-item">
              <label>情况概览</label>
              <p v-if="isView">{{ formData.safetyOverview || '无' }}</p>
              <el-input v-else type="textarea" :rows="3" v-model="formData.safetyOverview" placeholder="请输入安全隐患情况概览" />
            </div>
            <div class="field-item">
              <label>处置意见</label>
              <p v-if="isView">{{ formData.safetyHandling || '无' }}</p>
              <el-input v-else type="textarea" :rows="3" v-model="formData.safetyHandling" placeholder="请输入处置意见" />
            </div>
          </div>
        </section>

        <!-- 意见或建议 -->
        <section class="inspect-section">
          <h4 class="section-title"><span class="title-dot"></span>意见或建议</h4>
          <div class="field-group">
            <div class="field-item full">
              <label>查房建议</label>
              <p v-if="isView">{{ formData.suggestion || '无' }}</p>
              <el-input v-else type="textarea" :rows="4" v-model="formData.suggestion" placeholder="请输入查房建议" />
            </div>
          </div>
        </section>
      </div>

      <template #footer v-if="!isView">
        <el-button @click="dialogVisible = false">返回</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
      <template #footer v-else>
        <el-button @click="dialogVisible = false">返回</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { listAdminInspections, saveAdminInspection, updateAdminInspection } from '@/api/institution'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = reactive({
  inspector: '',
  dateRange: null,
  pageNum: 1,
  pageSize: 10
})

// Dialog
const dialogVisible = ref(false)
const dialogMode = ref('view') // view | add
const formData = reactive({
  id: null,
  inspector: '',
  inspectDate: '',
  deptName: '',
  elderlyName: '',
  livingCareOverview: '',
  livingCareHandling: '',
  medicalCareOverview: '',
  medicalCareHandling: '',
  logisticsOverview: '',
  logisticsHandling: '',
  safetyOverview: '',
  safetyHandling: '',
  suggestion: ''
})

const isView = computed(() => dialogMode.value === 'view')
const isAdd = computed(() => dialogMode.value === 'add')
const dialogTitle = computed(() => isAdd.value ? '新增行政查房' : '查看行政查房')

const loadData = async () => {
  loading.value = true
  try {
    const params = {
      inspector: query.inspector || undefined,
      pageNum: query.pageNum,
      pageSize: query.pageSize
    }
    if (query.dateRange && query.dateRange.length === 2) {
      params.startDate = query.dateRange[0]
      params.endDate = query.dateRange[1]
    }
    const res = await listAdminInspections(params)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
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
  query.inspector = ''
  query.dateRange = null
  query.pageNum = 1
  loadData()
}

const resetForm = () => {
  formData.id = null
  formData.inspector = ''
  formData.inspectDate = ''
  formData.deptName = ''
  formData.elderlyName = ''
  formData.livingCareOverview = ''
  formData.livingCareHandling = ''
  formData.medicalCareOverview = ''
  formData.medicalCareHandling = ''
  formData.logisticsOverview = ''
  formData.logisticsHandling = ''
  formData.safetyOverview = ''
  formData.safetyHandling = ''
  formData.suggestion = ''
}

const openAddDialog = () => {
  resetForm()
  dialogMode.value = 'add'
  dialogVisible.value = true
}

const viewDetail = (row) => {
  router.push({ path: '/institution/admin-inspection/detail', query: { id: row.id } })
}

const handleSubmit = async () => {
  if (!formData.inspector) {
    ElMessage.warning('请填写查房人')
    return
  }
  try {
    const data = { ...formData }
    data.inspectDate = data.inspectDate || new Date().toISOString().slice(0, 10)
    data.creatorName = '管理员'
    if (isAdd.value) {
      await saveAdminInspection(data)
      ElMessage.success('添加成功')
    } else {
      await updateAdminInspection(data)
      ElMessage.success('更新成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    console.error(e)
  }
}

loadData()
</script>

<style scoped lang="scss">
.admin-inspection-page {
  padding: 0;
}

.search-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  flex-wrap: wrap;
  gap: 12px;

  .el-form-item {
    margin-bottom: 0;
  }
}

.table-wrap {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  overflow: hidden;
}

.pagination-wrap {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

.breadcrumb {
  font-size: 13px;
  color: #909399;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid #ebeef5;
}

.inspection-detail {
  max-height: 55vh;
  overflow-y: auto;
  padding-right: 8px;

  &::-webkit-scrollbar {
    width: 4px;
  }
  &::-webkit-scrollbar-thumb {
    background: #c0c4cc;
    border-radius: 2px;
  }
}

.inspect-section {
  margin-bottom: 22px;
  padding: 18px;
  background: #fafbfc;
  border-radius: 8px;
  border: 1px solid #f0f0f0;

  .section-title {
    font-size: 15px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 14px;
    display: flex;
    align-items: center;

    .title-dot {
      width: 4px;
      height: 16px;
      background: #409eff;
      border-radius: 2px;
      margin-right: 8px;
      display: inline-block;
      flex-shrink: 0;
    }
  }

  .field-group {
    display: flex;
    flex-wrap: wrap;
    gap: 0 16px;

    .field-item {
      flex: 1 1 100%;
      margin-bottom: 14px;
      min-width: 0;

      &:last-child {
        margin-bottom: 0;
      }

      &.half {
        flex: 1 1 calc(50% - 8px);
        min-width: 220px;
      }

      &.full {
        flex: 1 1 100%;
      }

      > label {
        display: block;
        font-size: 13px;
        color: #606266;
        font-weight: 500;
        margin-bottom: 6px;

        em {
          color: #f56c6c;
          font-style: normal;
          margin-left: 2px;
        }
      }

      > p {
        font-size: 13px;
        color: #303133;
        line-height: 1.7;
        background: #fff;
        padding: 12px 14px;
        border-radius: 6px;
        white-space: pre-wrap;
        word-break: break-all;
        border: 1px solid #ebeef5;
      }
    }
  }
}
</style>
