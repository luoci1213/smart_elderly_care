<template>
  <div class="discharge-settlement-view">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <span class="search-label">老人姓名：</span>
      <el-input v-model="searchForm.elderlyName" placeholder="请输入" clearable style="width: 180px" />
      <span class="search-label">状态：</span>
      <el-select v-model="searchForm.status" placeholder="请选择" clearable style="width: 120px">
        <el-option label="待结算" value="PENDING" />
        <el-option label="已结算" value="SETTLED" />
      </el-select>
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>

    <!-- 表格 -->
    <div class="table-wrap">
      <el-table :data="tableData" v-loading="loading" border style="width: 100%">
        <el-table-column type="index" label="序号" width="55" align="center" />
        <el-table-column prop="bedNo" label="床位" min-width="60" align="center" />
        <el-table-column prop="roomNo" label="房间" min-width="60" align="center" />
        <el-table-column prop="elderlyName" label="老人姓名" min-width="80" align="center" />
        <el-table-column prop="gender" label="性别" width="55" align="center" />
        <el-table-column prop="idCard" label="身份证号" min-width="140" align="center" />
        <el-table-column prop="expectedDischargeDate" label="预计出院时间" min-width="110" align="center" />
        <el-table-column prop="dischargeReason" label="出院原因" min-width="90" align="center" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            {{ row.status === 'SETTLED' ? '已结算' : '待结算' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" fixed="right" min-width="150">
          <template #default="{ row }">
            <div class="op-btns">
              <el-button v-if="row.status === 'PENDING'" link type="primary" @click="handleSettle(row)">出院结算</el-button>
              <el-button link type="primary" @click="handleDetail(row)">查看明细</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页 -->
    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>

    <!-- 出院结算弹窗 -->
    <el-dialog v-model="settleVisible" title="出院结算" width="480px" destroy-on-close>
      <div class="settle-body" v-if="settleRow.id">
        <div class="settle-row"><span class="set-lbl">应退费用：</span><span class="set-val">{{ fmtMoney(settleRow.refundAmount) }}</span></div>
        <div class="settle-row"><span class="set-lbl">出院日期：</span><span class="set-val">{{ settleRow.dischargeDate || settleRow.expectedDischargeDate || '-' }}</span></div>
        <div class="settle-row">
          <span class="set-lbl">实退费用：</span>
          <el-input v-model="actualRefund" placeholder="" style="width: 160px" />
        </div>
      </div>
      <template #footer>
        <el-button @click="settleVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmSettle">确定</el-button>
      </template>
    </el-dialog>

    <!-- 查看明细弹窗 -->
    <el-dialog v-model="detailVisible" title="查看明细" width="480px" destroy-on-close>
      <div class="detail-body" v-if="detailRow.id">
        <div class="info-row"><span class="d-lbl">老人姓名：</span><span>{{ detailRow.elderlyName }}</span></div>
        <div class="info-row"><span class="d-lbl">床位号：</span><span>{{ detailRow.bedNo }}</span></div>
        <div class="info-row"><span class="d-lbl">房间：</span><span>{{ detailRow.roomNo }}</span></div>
        <div class="info-row"><span class="d-lbl">性别：</span><span>{{ detailRow.gender }}</span></div>
        <div class="info-row"><span class="d-lbl">身份证号：</span><span>{{ detailRow.idCard }}</span></div>
        <div class="info-row"><span class="d-lbl">预计出院时间：</span><span>{{ detailRow.expectedDischargeDate }}</span></div>
        <div class="info-row"><span class="d-lbl">出院原因：</span><span>{{ detailRow.dischargeReason }}</span></div>
        <div class="info-row"><span class="d-lbl">应退费用：</span><span>{{ fmtMoney(detailRow.refundAmount) }}</span></div>
        <div class="info-row"><span class="d-lbl">实退费用：</span><span>{{ fmtMoney(detailRow.actualRefund) }}</span></div>
        <div class="info-row"><span class="d-lbl">状态：</span><span>{{ detailRow.status === 'SETTLED' ? '已结算' : '待结算' }}</span></div>
        <div class="info-row"><span class="d-lbl">收款人：</span><span>{{ detailRow.settledBy || '-' }}</span></div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listDischargeSettlements, settleDischargeSettlement, getDischargeSettlementDetail } from '@/api/institution'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const searchForm = reactive({ elderlyName: '', status: '' })

// 出院结算弹窗
const settleVisible = ref(false)
const settleRow = ref({})
const actualRefund = ref('')

// 查看明细弹窗
const detailVisible = ref(false)
const detailRow = ref({})

function fmtMoney(val) {
  if (val == null) return '0.00'
  return Number(val).toFixed(2)
}

function handleSearch() { pageNum.value = 1; loadData() }
function handleReset() {
  searchForm.elderlyName = ''; searchForm.status = ''; pageNum.value = 1; loadData()
}

async function loadData() {
  loading.value = true
  try {
    const res = await listDischargeSettlements({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      ...searchForm
    })
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}

function handleSettle(row) {
  settleRow.value = { ...row }
  actualRefund.value = ''
  settleVisible.value = true
}

async function confirmSettle() {
  if (!actualRefund.value.trim()) { ElMessage.warning('请输入实退费用'); return }
  try {
    await settleDischargeSettlement({
      id: settleRow.value.id,
      actualRefund: parseFloat(actualRefund.value)
    })
    ElMessage.success('结算成功')
    settleVisible.value = false
    loadData()
  } catch (e) { /* handled */ }
}

async function handleDetail(row) {
  try {
    const res = await getDischargeSettlementDetail(row.id)
    detailRow.value = res.data || {}
  } catch (e) {
    detailRow.value = { ...row }
  }
  detailVisible.value = true
}

onMounted(loadData)
</script>

<style scoped>
.discharge-settlement-view { padding: 16px; background: #fff; border-radius: 4px; }

.search-bar {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}
.search-label { font-size: 14px; color: #606266; white-space: nowrap; }
.table-wrap { border-radius: 8px; overflow: hidden; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }

.op-btns { display: flex; flex-direction: row; align-items: center; justify-content: center; gap: 16px; }

/* 结算弹窗 */
.settle-body { padding: 8px 0; }
.settle-row {
  display: flex; align-items: center; padding: 12px 0;
  font-size: 14px;
}
.set-lbl { color: #606266; white-space: nowrap; margin-right: 8px; }
.set-val { color: #303133; }

/* 明细弹窗 */
.detail-body { padding: 8px 0; }
.info-row {
  display: flex; align-items: center; padding: 7px 0;
  font-size: 13px;
}
.d-lbl { color: #909399; white-space: nowrap; width: 100px; flex-shrink: 0; }
</style>
