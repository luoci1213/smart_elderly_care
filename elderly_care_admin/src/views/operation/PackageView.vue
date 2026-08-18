<template>
  <CommonPage title="套餐/服务包管理">
    <el-table :data="packageList" border stripe v-loading="loading">
      <el-table-column prop="tenantPackage" label="套餐名称" />
      <el-table-column prop="orgCount" label="机构数量" />
      <el-table-column label="操作" fixed="right" width="150">
        <template #default>
          <el-button link type="primary">查看</el-button>
        </template>
      </el-table-column>
    </el-table>
  </CommonPage>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import CommonPage from '@/components/common/CommonPage.vue'
import { listPackages } from '@/api/operation'

const loading = ref(false)
const packageList = ref([])

const loadData = async () => {
  loading.value = true
  try {
    const res = await listPackages()
    packageList.value = res.data || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>
