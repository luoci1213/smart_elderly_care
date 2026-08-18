<template>
  <div class="nurse-measure-page">
    <!-- Tab 切换 -->
    <el-tabs v-model="activeTab" class="measure-tabs" @tab-change="handleTabChange">
      <el-tab-pane label="血压记录" name="bloodPressure" />
      <el-tab-pane label="血糖记录" name="bloodSugar" />
      <el-tab-pane label="体温记录" name="bodyTemp" />
    </el-tabs>

    <!-- 搜索区 -->
    <SearchToolbar>
      <template #left>
        <el-form :model="query" inline>
          <el-form-item label="老人">
            <el-input v-model="query.keyword" placeholder="请输入" clearable style="width: 200px" />
          </el-form-item>
          <el-form-item label="床位：">
            <el-select v-model="query.bedNo" placeholder="请选择" clearable style="width: 160px">
              <el-option v-for="b in bedOptions" :key="b" :label="b" :value="b" />
            </el-select>
          </el-form-item>
        </el-form>
      </template>
      <template #right>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </template>
    </SearchToolbar>

    <!-- 表格 -->
    <div class="table-card-box">
      <el-table v-loading="loading" :data="tableData" border stripe style="width: 100%">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column label="统计日期" min-width="120" align="center">
          <template #default="{ row }">{{ $fmt(row.recordDate) }}</template>
        </el-table-column>
        <el-table-column prop="operatorName" label="记录人" min-width="100" align="center" />
        <el-table-column prop="elderlyName" label="老人姓名" min-width="120" align="center">
          <template #default="{ row }">
            <AvatarCell :name="row.elderlyName" :src="getAvatar(row.elderlyName)" :size="30" />
          </template>
        </el-table-column>
        <el-table-column prop="bedNo" label="床位" min-width="120" align="center" />

      <!-- 血压记录特有列 -->
      <el-table-column v-if="activeTab === 'bloodPressure'" label="血压" min-width="100" align="center">
        <template #default="{ row }">{{ row.systolic }}/{{ row.diastolic }}</template>
      </el-table-column>
      <el-table-column v-if="activeTab === 'bloodPressure'" prop="pulseRate" label="脉搏" min-width="80" align="center" />

      <!-- 血糖记录特有列 -->
      <el-table-column v-if="activeTab === 'bloodSugar'" label="血糖(mmol/L)" min-width="120" align="center">
        <template #default="{ row }">{{ row.bloodSugarValue }} <span style="color:#909399;font-size:12px">{{ row.measureType }}</span></template>
      </el-table-column>

      <!-- 体温记录特有列 -->
      <el-table-column v-if="activeTab === 'bodyTemp'" label="体温" min-width="80" align="center">
        <template #default="{ row }">{{ row.bodyTemperature }}</template>
      </el-table-column>
      <template #empty>
        <EmptyState description="暂无测量记录" />
      </template>
    </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        class="pagination"
        @current-change="loadData"
        @size-change="loadData"
        style="margin-top: 16px; justify-content: flex-end"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'
import { listBeds } from '@/api/institution'
import SearchToolbar from '@/components/common/SearchToolbar.vue'
import AvatarCell from '@/components/common/AvatarCell.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { getAvatar } from '@/utils/avatar'

const activeTab = ref('bloodPressure')
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const bedOptions = ref([])

const query = reactive({
  keyword: '',
  bedNo: '',
  pageNum: 1,
  pageSize: 10
})

// ---- 加载床位选项 ----
async function loadBedOptions() {
  try {
    const res = await listBeds({ pageNum: 1, pageSize: 999 })
    const list = res.data?.records || []
    // 提取唯一床位号（格式：五楼 / 501 / 01）
    const beds = [...new Set(list.map(b => {
      if (b.floorName && b.roomNo && b.bedNo) return `${b.floorName} / ${b.roomNo} / ${b.bedNo}`
      if (b.bedCode) return b.bedCode
      return b.bedNo || ''
    }).filter(Boolean))]
    bedOptions.value = beds.sort()
  } catch (e) { /* ignore */ }
}

// ---- 根据当前 Tab 加载数据 ----
function getApiByTab() {
  const map = {
    bloodPressure: '/web/institution/nurse-measure/blood-pressure/list',
    bloodSugar: '/web/institution/nurse-measure/blood-sugar/list',
    bodyTemp: '/web/institution/nurse-measure/body-temperature/list'
  }
  return map[activeTab.value]
}

async function loadData() {
  loading.value = true
  try {
    const params = {
      orgId: 1,
      keyword: query.keyword || undefined,
      bedNo: query.bedNo || undefined,
      pageNum: query.pageNum,
      pageSize: query.pageSize
    }
    const res = await request({ url: getApiByTab(), method: 'get', params })
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
    console.log(`[护士测量-${activeTab.value}] 数据加载完成：`, JSON.parse(JSON.stringify(tableData.value)), `共 ${total.value} 条`)
  } catch (e) {
    tableData.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.pageNum = 1
  loadData()
}

function resetQuery() {
  query.keyword = ''
  query.bedNo = ''
  query.pageNum = 1
  loadData()
}

function handleTabChange() {
  query.pageNum = 1
  loadData()
}

onMounted(() => {
  loadBedOptions()
  loadData()
})
</script>

<style scoped>
.nurse-measure-page {
  padding: 16px;
}
.measure-tabs {
  margin-bottom: 16px;
}
.pagination {
  display: flex;
}
</style>
