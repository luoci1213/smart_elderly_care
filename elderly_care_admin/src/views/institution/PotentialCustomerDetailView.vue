<template>
  <div class="potential-customer-page" v-loading="loading">
    <!-- 状态标签 -->
    <div class="status-header">
      <span class="status-tag" :class="statusClass">{{ statusMap[detail.status] || detail.status }}</span>
    </div>

    <!-- 老人信息 -->
    <div class="section-card">
      <div class="section-title"><span class="title-bar"></span>老人信息</div>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="老人姓名">{{ detail.elderlyName }}</el-descriptions-item>
        <el-descriptions-item label="老人性别">{{ detail.gender }}</el-descriptions-item>
        <el-descriptions-item label="身份证号">{{ detail.idCardNo }}</el-descriptions-item>
        <el-descriptions-item label="来源渠道">{{ detail.sourceChannel }}</el-descriptions-item>
        <el-descriptions-item label="创建日期">{{ $fmt(detail.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ statusMap[detail.status] || detail.status }}</el-descriptions-item>
        <el-descriptions-item label="老人状况" :span="2">{{ detail.elderlyCondition || '-' }}</el-descriptions-item>
      </el-descriptions>
    </div>

    <!-- 家属信息 -->
    <div class="section-card">
      <div class="section-title"><span class="title-bar"></span>家属信息</div>
      <el-table :data="detail.family || []" border stripe style="width:100%">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="name" label="姓名" min-width="90" align="center" />
        <el-table-column prop="gender" label="性别" width="70" align="center" />
        <el-table-column prop="idCardNo" label="身份证号码" min-width="160" align="center" />
        <el-table-column prop="phone" label="联系电话" min-width="120" align="center" />
        <el-table-column prop="address" label="联系地址" min-width="150" align="center" />
        <el-table-column prop="relationship" label="与老人关系" min-width="100" align="center" />
      </el-table>
    </div>

    <!-- 需求信息 -->
    <div class="section-card">
      <div class="section-title"><span class="title-bar"></span>需求信息</div>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="房间需求">{{ detail.roomRequirement || '无要求' }}</el-descriptions-item>
        <el-descriptions-item label="意向需求">{{ detail.intentionRequirement || '无要求' }}</el-descriptions-item>
      </el-descriptions>
    </div>

    <!-- 底部按钮 -->
    <div class="footer-btns">
      <el-button @click="router.back()">返回</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getPotentialCustomer } from '@/api/institution'

const router = useRouter()
const route = useRoute()
const loading = ref(true)
const detail = ref({})

const statusMap = {
  POTENTIAL: '未签约',
  RESERVED: '预定中',
  ADMITTED: '已入院'
}

const statusClass = computed(() => {
  const s = detail.value.status
  if (s === 'POTENTIAL') return 'tag-potential'
  if (s === 'RESERVED') return 'tag-reserved'
  return 'tag-admitted'
})

onMounted(async () => {
  try {
    const res = await getPotentialCustomer(route.params.id)
    detail.value = res.data
    console.log('[潜在客户-详情] 数据加载完成：', JSON.stringify(detail.value))
  } catch (e) {
    console.error('[潜在客户-详情] 加载失败', e)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.potential-customer-page { padding: 0; }
.status-header { text-align: right; padding: 10px 0; }
.status-tag {
  display: inline-block; padding: 6px 20px; font-size: 18px; font-weight: bold;
  border-radius: 4px;
}
.tag-potential { color: #e6a23c; background: #fdf6ec; }
.tag-reserved { color: #409eff; background: #ecf5ff; }
.tag-admitted { color: #67c23a; background: #f0f9eb; }

.section-card {
  background: #fff; padding: 20px; margin-bottom: 16px; border-radius: 4px;
}
.section-title {
  font-size: 15px; font-weight: 600; color: #303133; margin-bottom: 18px;
  display: flex; align-items: center;
}
.title-bar {
  display: inline-block; width: 4px; height: 16px; background: #409eff;
  border-radius: 2px; margin-right: 8px;
}
.footer-btns { text-align: center; padding: 24px 0; }
</style>
