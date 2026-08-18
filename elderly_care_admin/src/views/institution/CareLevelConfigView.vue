<template>
  <CommonPage title="配置护理项目">
    <!-- 标题 -->
    <div class="page-title">
      护理等级：<strong>{{ levelName }}</strong>
    </div>

    <!-- 表单区 -->
    <el-form ref="formRef" :model="form" label-width="90px" class="config-form">
      <!-- 护理服务选择 -->
      <el-form-item label="护理服务" required>
        <el-checkbox v-model="form.enableService" :true-label="1" :false-label="0">护理服务</el-checkbox>
      </el-form-item>

      <!-- 护理项目多选 -->
      <el-form-item label="护理项目" required>
        <div class="item-checkbox-group">
          <el-checkbox-group v-model="form.selectedItems">
            <el-checkbox v-for="item in availableItems" :key="item.value" :label="item.value">
              {{ item.label }}
            </el-checkbox>
          </el-checkbox-group>
        </div>
      </el-form-item>

      <!-- 服务配置预览 -->
      <el-form-item label="服务配置">
        <div class="config-preview" v-if="groupedItems.length > 0">
          <div v-for="group in groupedItems" :key="group.category" class="config-group">
            <div class="config-group-title">{{ group.category }}</div>
            <div class="config-group-items">
              <div v-for="svc in group.services" :key="svc" class="config-tag">{{ svc }}</div>
            </div>
          </div>
        </div>
        <span v-else style="color: #999;">暂无配置</span>
      </el-form-item>
    </el-form>

    <!-- 底部按钮 -->
    <div class="form-actions">
      <el-button @click="$router.back()">取消</el-button>
      <el-button type="primary" @click="handleSubmit">确定</el-button>
    </div>
  </CommonPage>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import CommonPage from '@/components/common/CommonPage.vue'
import {
  listCareServices,
  listCareLevelItems,
  saveCareLevelItem,
  deleteCareLevelItemsByLevel
} from '@/api/institution'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)

// 从路由参数获取等级信息
const levelId = ref(Number(route.query.levelId) || 0)
const levelName = ref(route.query.levelName || '')

// 可选的护理项目（固定选项，与截图一致）
const availableItems = ref([
  { label: '晨起', value: '晨起' },
  { label: '娱乐', value: '娱乐' },
  { label: '就寝', value: '就寝' }
])

// 所有护理服务列表
const allServices = ref([])

// 表单数据
const form = reactive({
  enableService: 1,
  selectedItems: []
})

// 已保存的配置项
const savedItems = ref([])

// 按类别分组的配置展示
const groupedItems = computed(() => {
  const map = {}
  // 遍历已选中的项目，按项目名分组，每组下挂载关联的服务
  for (const item of form.selectedItems) {
    if (!map[item]) {
      map[item] = {
        category: item,
        services: []
      }
    }
    // 如果启用了护理服务，把所有服务都加进去
    if (form.enableService) {
      allServices.value.forEach(svc => {
        if (!map[item].services.includes(svc.service_name)) {
          map[item].services.push(svc.service_name)
        }
      })
    }
  }
  return Object.values(map).filter(g => g.services.length > 0)
})

// 加载护理服务列表
const loadServices = async () => {
  try {
    const res = await listCareServices({ pageNum: 1, pageSize: 100 })
    allServices.value = res.data?.records || []
  } catch (e) {
    console.error('加载护理服务失败', e)
  }
}

// 加载已有配置
const loadConfig = async () => {
  if (!levelId.value) return
  try {
    const res = await listCareLevelItems({ levelId: levelId.value })
    savedItems.value = res.data || []
    // 回填表单
    if (savedItems.value.length > 0) {
      // 检查是否有启用护理服务的记录
      const hasService = savedItems.value.some(item => item.service_name === '护理服务')
      form.enableService = hasService ? 1 : 0
      // 收集所有已选的护理项目类别
      const categories = [...new Set(savedItems.value.map(item => item.item_category).filter(Boolean))]
      form.selectedItems = categories
    }
  } catch (e) {
    console.error('加载配置失败', e)
  }
}

// 提交保存
const handleSubmit = async () => {
  if (!levelId.value) {
    ElMessage.error('缺少等级ID')
    return
  }
  if (form.selectedItems.length === 0 && !form.enableService) {
    ElMessage.warning('请至少选择一项配置')
    return
  }

  try {
    // 先清空该等级旧配置
    await deleteCareLevelItemsByLevel(levelId.value)

    // 如果启用了护理服务，为每个选中的项目类别创建一条记录
    if (form.enableService) {
      await saveCareLevelItem({
        levelId: levelId.value,
        serviceId: 0,
        serviceName: '护理服务',
        itemNames: form.selectedItems.join(','),
        itemCategory: '全部'
      })
    }

    // 为每个选中的护理项目类别创建记录
    for (const category of form.selectedItems) {
      // 每个类别下关联的服务
      const svcNames = allServices.value.map(s => s.service_name).filter(Boolean)
      await saveCareLevelItem({
        levelId: levelId.value,
        serviceId: 0,
        serviceName: svcNames.join(','),
        itemNames: category,
        itemCategory: category
      })
    }

    ElMessage.success('保存成功')
    router.back()
  } catch (e) {
    console.error(e)
    ElMessage.error('保存失败')
  }
}

onMounted(() => {
  if (!levelId.value) {
    ElMessage.error('缺少等级参数')
    router.back()
    return
  }
  loadServices()
  loadConfig()
})
</script>

<style scoped lang="scss">
.page-title {
  font-size: 16px;
  color: #303133;
  margin-bottom: 20px;
  padding: 12px 16px;
  background: #fff;
  border-radius: 4px;

  strong {
    color: #409eff;
  }
}

.config-form {
  background: #fff;
  padding: 24px 20px;
  border-radius: 4px;
}

.item-checkbox-group {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.config-preview {
  width: 100%;
}

.config-group {
  margin-bottom: 16px;

  &:last-child {
    margin-bottom: 0;
  }
}

.config-group-title {
  font-size: 14px;
  font-weight: 500;
  color: #606266;
  margin-bottom: 8px;
}

.config-group-items {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.config-tag {
  display: inline-block;
  padding: 6px 14px;
  background: #f5f7fa;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  font-size: 13px;
  color: #606266;
}

.form-actions {
  text-align: center;
  padding: 20px 0;
}
</style>
