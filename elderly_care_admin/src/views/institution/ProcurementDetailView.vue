<template>
  <div class="procurement-detail-page">
    <!-- 头部信息 -->
    <div class="detail-header">
      <div class="header-info">
        <div class="info-row"><span class="label">创建时间：</span><span>{{ $fmt(detail.createTime) }}</span></div>
        <div class="info-row"><span class="label">申请人：</span><span>{{ detail.applicantName }}</span></div>
        <div class="info-row"><span class="label">品种数：</span><span>{{ detail.itemCount || (detail.items || []).length }}</span></div>
        <div class="info-row"><span class="label">实际采购成本：</span><span>{{ Number(detail.totalCost || 0).toFixed(2) }}</span></div>
      </div>
      <el-tag v-if="detail.status" :type="statusTagType(detail.status)" size="large" class="status-tag">{{ statusLabel(detail.status) }}</el-tag>
    </div>

    <!-- 物料明细表 -->
    <el-table :data="detail.items || []" border stripe style="width: 100%; margin-top: 16px">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="itemName" label="物料名称" min-width="100" align="center" />
      <el-table-column prop="unit" label="单位" min-width="70" align="center" />
      <el-table-column prop="supplierName" label="供应商" min-width="120" align="center" />
      <el-table-column prop="wholesalePrice" label="批发价" min-width="80" align="center">
        <template #default="{ row }">{{ Number(row.wholesalePrice || 0).toFixed(2) }}</template>
      </el-table-column>
      <el-table-column prop="retailPrice" label="零售价" min-width="80" align="center">
        <template #default="{ row }">{{ Number(row.retailPrice || 0).toFixed(2) }}</template>
      </el-table-column>
      <el-table-column prop="purchasePrice" label="采购价" min-width="80" align="center">
        <template #default="{ row }">{{ Number(row.purchasePrice || 0).toFixed(2) }}</template>
      </el-table-column>
      <el-table-column prop="purchaseQuantity" label="采购数量" min-width="90" align="center">
        <template #default="{ row }">{{ row.purchaseQuantity }}</template>
      </el-table-column>
      <el-table-column label="实际到货数量" min-width="120" align="center">
        <template #default="{ row }">
          <template v-if="isReceiveMode">
            <el-input v-model="row.actualQuantityInput" placeholder="" size="small" style="width:100px" />
          </template>
          <template v-else>{{ row.actualQuantity || '-' }}</template>
        </template>
      </el-table-column>
    </el-table>

    <!-- 到货凭证 -->
    <div class="upload-section">
      <div class="section-label">到货凭证</div>
      <el-upload
        action="#"
        list-type="picture-card"
        :auto-upload="false"
        :file-list="receiptFiles"
        :on-change="handleFileChange"
        :on-remove="handleFileRemove"
      >
        <el-icon><Plus /></el-icon>
      </el-upload>
    </div>

    <!-- 底部按钮（仅收货模式显示） -->
    <div v-if="isReceiveMode" class="footer-btns">
      <el-button @click="$router.back()">返回</el-button>
      <el-button type="primary" @click="handleConfirmReceive">确定验收</el-button>
    </div>

    <!-- 查看模式的返回按钮 -->
    <div v-else class="footer-btns">
      <el-button @click="$router.back()">返回</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getProcurementDetail, receiveProcurement } from '@/api/institution'
import { PROCUREMENT_STATUS } from './procurementConfig'

const route = useRoute()
const router = useRouter()
const detailId = route.params.id
const mode = route.query.mode || 'view' // view | receive

const isReceiveMode = computed(() => mode === 'receive')

const detail = reactive({
  createTime: '', applicantName: '', itemCount: 0, totalCost: 0, status: '', items: []
})
const receiptFiles = ref([])

const statusMap = PROCUREMENT_STATUS
function statusLabel(status) {
  return PROCUREMENT_STATUS[status]?.label || status
}
function statusTagType(status) {
  return PROCUREMENT_STATUS[status]?.tag || 'info'
}

function handleFileChange(file) {
  receiptFiles.value.push(file)
}

function handleFileRemove(file) {
  const idx = receiptFiles.value.findIndex(f => f.uid === file.uid)
  if (idx > -1) receiptFiles.value.splice(idx, 1)
}

async function handleConfirmReceive() {
  const items = (detail.items || []).map(item => ({
    itemId: item.id,
    actualQuantity: (item.actualQuantityInput && item.actualQuantityInput.trim() !== '') ? item.actualQuantityInput : (item.purchaseQuantity || 0)
  }))
  try {
    await receiveProcurement(detailId, { items })
    console.log('[采购申请-验收] 验收数据：', JSON.parse(JSON.stringify(items)))
    ElMessage.success('验收成功')
    router.push('/institution/procurement')
  } catch (e) { console.error(e) }
}

onMounted(async () => {
  try {
    const res = await getProcurementDetail(detailId)
    const d = res.data
    Object.assign(detail, d)
    // 初始化实际到货数量输入框值
    if (detail.items) {
      detail.items.forEach(item => {
        item.actualQuantityInput = item.actualQuantity || ''
      })
    }
    console.log(`[采购申请-${mode === 'receive' ? '收货验收' : '详情'}] 数据加载完成：`, JSON.parse(JSON.stringify(d)))
  } catch (e) { console.error(e) }
})
</script>

<style scoped>
.procurement-detail-page { padding: 16px; }
.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}
.header-info .info-row {
  margin-bottom: 8px;
  font-size: 14px;
  color: #303133;
}
.header-info .label {
  color: #909399;
  display: inline-block;
  width: 90px;
}
.status-tag { font-size: 16px; padding: 6px 18px; }
.upload-section {
  margin-top: 24px;
}
.section-label {
  font-size: 14px;
  color: #606266;
  margin-bottom: 12px;
}
.footer-btns {
  margin-top: 30px;
  text-align: center;
}
.footer-btns .el-button { min-width: 90px; }
</style>
