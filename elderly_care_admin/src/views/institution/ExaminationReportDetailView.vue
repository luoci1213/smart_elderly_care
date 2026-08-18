<template>
  <div class="exam-detail-page">
    <!-- 头部信息卡片 -->
    <div class="info-card">
      <el-row :gutter="24" align="middle">
        <el-col :span="3">
          <el-avatar :size="64" :src="detailData.avatar">{{ detailData.elderlyName?.charAt(0) }}</el-avatar>
        </el-col>
        <el-col :span="9">
          <div class="info-row"><span class="label">老人：</span>{{ detailData.elderlyName || '--' }}</div>
          <div class="info-row"><span class="label">身份证/户口号码：</span>{{ detailData.idCard || '--' }}</div>
          <div class="info-row"><span class="label">床位：</span>{{ detailData.bedNo || '--' }}</div>
        </el-col>
        <el-col :span="12">
          <div class="info-row"><span class="label">上传人：</span>{{ detailData.uploaderName || '--' }}</div>
          <div class="info-row"><span class="label">上传时间：</span>{{ formatDateTime(detailData.uploadTime) }}</div>
        </el-col>
      </el-row>
    </div>

    <!-- 体检报告资料 -->
    <div class="section-title">体检报告资料</div>

    <el-table :data="displayItems" border stripe style="width: 100%">
      <el-table-column prop="itemName" label="体检项目" min-width="200" align="center" />
      <el-table-column label="资料" min-width="500" align="center">
        <template #default="{ row }">
          <div class="image-grid">
            <el-image
              v-for="(img, iidx) in (row.images || [])"
              :key="iidx"
              :src="img"
              :preview-src-list="row.images"
              fit="cover"
              class="thumb-img"
              :initial-index="iidx"
            >
              <template #error>
                <div class="img-error">加载失败</div>
              </template>
            </el-image>
            <span v-if="!row.images || row.images.length === 0" class="no-data">暂无图片</span>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <!-- 返回按钮 -->
    <div class="back-bar">
      <el-button @click="$router.back()">返回</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import request from '@/utils/request'

const route = useRoute()
const detailData = ref({})

// 固定10项体检项目（与截图一致）
const DEFAULT_ITEMS = [
  { itemName: '肝功能+HbsAg', images: [] },
  { itemName: '血脂全套', images: [] },
  { itemName: '血、尿、粪常规', images: [] },
  { itemName: '血糖', images: [] },
  { itemName: '心电图', images: [] },
  { itemName: '胸透', images: [] },
  { itemName: '脑CT', images: [] },
  { itemName: '骨密度', images: [] },
  { itemName: 'B超', images: [] },
  { itemName: '体检表', images: [] }
]

// 用数据库数据合并默认项目（按 itemName 匹配填充 images）
const displayItems = computed(() => {
  const dbItems = []
  if (detailData.value.reportItems) {
    try {
      dbItems.push(...JSON.parse(detailData.value.reportItems))
    } catch (e) { /* ignore */ }
  }
  if (dbItems.length === 0) return DEFAULT_ITEMS

  // 以默认10项为基准，用数据库数据按名称匹配补充图片
  return DEFAULT_ITEMS.map(defItem => {
    const found = dbItems.find(db =>
      db.itemName && db.itemName.replace(/\s/g, '') === defItem.itemName.replace(/\s/g, '')
    )
    return found || defItem
  })
})

async function fetchData() {
  const id = route.query.id
  if (!id) return
  try {
    const res = await request.get('/web/institution/examination-report/detail', { params: { id } })
    detailData.value = res.data || {}
  } catch (e) {
    console.error(e)
  }
}

function formatDateTime(dt) {
  if (!dt) return '--'
  return dt.replace('T', ' ').substring(0, 16)
}

onMounted(fetchData)
</script>

<style scoped>
.exam-detail-page { padding: 20px 24px; }

/* 头部信息卡片 */
.info-card {
  background: #fff;
  padding: 20px 28px;
  margin-bottom: 20px;
}
.info-row {
  line-height: 2.2;
  font-size: 14px;
  color: #303133;
}
.info-row .label {
  color: #606266;
  display: inline-block;
  width: 120px;
  text-align: right;
  margin-right: 8px;
}

/* 段落标题 */
.section-title {
  font-size: 15px;
  font-weight: bold;
  color: #409eff;
  padding-left: 10px;
  border-left: 3px solid #409eff;
  margin-bottom: 16px;
}

/* 图片网格 */
.image-grid {
  display: flex;
  gap: 8px;
  justify-content: center;
  flex-wrap: wrap;
}
.thumb-img {
  width: 64px;
  height: 64px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  cursor: pointer;
}
.img-error {
  width: 64px;
  height: 64px;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  color: #c0c4cc;
  border-radius: 4px;
}
.no-data {
  color: #c0c4cc;
  font-size: 13px;
}

/* 返回 */
.back-bar {
  text-align: center;
  padding: 30px 0 10px;
}
</style>
