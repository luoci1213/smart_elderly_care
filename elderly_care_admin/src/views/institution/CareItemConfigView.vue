<template>
  <div class="care-item-config">
    <!-- 项目信息 -->
    <div class="item-info">
      <div class="info-row"><span class="label">项目名称：</span><span class="value">{{ itemName }}</span></div>
      <div class="info-row"><span class="label">项目描述：</span><span class="value">{{ itemDescription }}</span></div>
      <div class="info-row"><span class="label">配置服务：</span></div>
      <div class="debug-info">调试：已选 {{ selectedKeys.length }} 项 | 点击次数 {{ clickCount }}</div>
    </div>

    <!-- 按护理等级分组 -->
    <div v-for="(level, li) in levelList" :key="'lv' + li" class="level-section">
      <div class="level-header">
        <span class="level-title">护理等级：{{ level.level_name }}</span>
      </div>
      <div class="tag-list">
        <div
          v-for="(svc, si) in allServiceList"
          :key="'s' + si"
          class="tag-box"
          :style="isSelected(level.level_id, svc.service_id)
            ? { background: '#409eff', borderColor: '#409eff', color: '#fff' }
            : { background: '#ffffff', borderColor: '#dcdfe6', color: '#606266' }"
          @click="doToggle(level.level_id, svc.service_id)"
        >
          {{ svc.service_name }}
        </div>
      </div>
    </div>

    <!-- 底部按钮 -->
    <div class="footer-btns">
      <el-button @click="goBack">取消</el-button>
      <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  listCareItemServices, saveCareItemService,
  deleteCareItemServiceByItemLevel, listCareServices, listCareLevels
} from '@/api/institution'

const route = useRoute()
const router = useRouter()

const itemId = ref(Number(route.query.itemId) || 0)
const itemName = ref(route.query.itemName || '')
const itemDescription = ref(route.query.description || '')
const saving = ref(false)
const clickCount = ref(0)

const levelList = ref([])
const allServiceList = ref([])
// 已选中的 key 列表："levelId_serviceId"
const selectedKeys = ref([])

const isSelected = (levelId, serviceId) => {
  return selectedKeys.value.includes(`${levelId}_${serviceId}`)
}

// 点击切换：整数组替换，绝对触发响应式
const doToggle = (levelId, serviceId) => {
  clickCount.value++
  const key = `${levelId}_${serviceId}`
  const next = selectedKeys.value.filter(k => k !== key)
  if (next.length === selectedKeys.value.length) {
    next.push(key) // 原来是未选中，现在选中
  }
  selectedKeys.value = next
}

const loadLevels = async () => {
  try {
    const res = await listCareLevels({ pageNum: 1, pageSize: 50 })
    levelList.value = res.data?.records || []
  } catch (e) { console.error(e) }
}

const loadAllServices = async () => {
  try {
    const res = await listCareServices({ pageNum: 1, pageSize: 100 })
    allServiceList.value = res.data?.records || []
  } catch (e) { console.error(e) }
}

const loadItemServices = async () => {
  try {
    const res = await listCareItemServices({ itemId: itemId.value })
    const records = res.data?.records || []
    selectedKeys.value = records.map(r => `${r.level_id}_${r.service_id}`)
  } catch (e) { console.error(e) }
}

const handleSave = async () => {
  saving.value = true
  try {
    const originalRes = await listCareItemServices({ itemId: itemId.value })
    const originalRecords = originalRes.data?.records || []
    const originalKeys = originalRecords.map(r => `${r.level_id}_${r.service_id}`)
    const currentKeys = selectedKeys.value

    let deletedCount = 0
    for (const r of originalRecords) {
      const key = `${r.level_id}_${r.service_id}`
      if (!currentKeys.includes(key)) {
        try {
          await deleteCareItemServiceByItemLevel({ itemId: itemId.value, levelId: r.level_id })
          deletedCount++
        } catch (e2) { console.error('删除失败', e2) }
      }
    }

    let addedCount = 0
    for (const key of currentKeys) {
      if (!originalKeys.includes(key)) {
        const [lid, sid] = key.split('_')
        const svc = allServiceList.value.find(s => s.service_id === Number(sid))
        try {
          await saveCareItemService({
            itemId: itemId.value,
            levelId: Number(lid),
            serviceId: Number(sid),
            serviceName: svc?.service_name || ''
          })
          addedCount++
        } catch (e2) { console.error('添加失败', e2) }
      }
    }

    const parts = []
    if (addedCount > 0) parts.push(`新增 ${addedCount} 个`)
    if (deletedCount > 0) parts.push(`移除 ${deletedCount} 个`)
    ElMessage.success(parts.length ? `保存成功（${parts.join('、')}）` : '保存成功')
    goBack()
  } catch (e) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

const goBack = () => router.back()

onMounted(async () => {
  await Promise.all([loadLevels(), loadAllServices(), loadItemServices()])
})
</script>

<style scoped>
.care-item-config { padding: 16px; }
.item-info {
  background: #fafafa; padding: 16px 20px;
  border-radius: 6px; margin-bottom: 20px;
}
.info-row { margin-bottom: 8px; font-size: 14px; }
.info-row:last-child { margin-bottom: 0; }
.label { color: #666; font-weight: 500; }
.value { color: #333; }
.debug-info {
  font-size: 12px; color: #e6a23c;
  background: #fdf6ec; padding: 6px 12px;
  border-radius: 4px; margin-top: 6px;
}
.level-section { margin-bottom: 28px; }
.level-header { margin-bottom: 12px; }
.level-title { font-size: 15px; font-weight: 600; color: #333; }
.tag-list { display: flex; flex-wrap: wrap; gap: 10px; }

/* 基础样式只管布局，颜色由内联 :style 控制 */
.tag-box {
  display: inline-block;
  padding: 7px 20px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 14px;
  cursor: pointer;
  user-select: none;
  transition: opacity 0.15s ease;
}
.tag-box:hover {
  opacity: 0.8;
}
.footer-btns {
  display: flex; justify-content: flex-end; gap: 10px;
  margin-top: 30px; padding-top: 20px; border-top: 1px solid #eee;
}
</style>
