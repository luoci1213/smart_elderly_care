<template>
  <CommonPage title="统一排班">
    <template #search>
      <el-form inline>
        <el-form-item label="月份">
          <el-date-picker v-model="month" type="month" value-format="YYYY-MM" placeholder="选择月份" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
        </el-form-item>
      </el-form>
    </template>

    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="org_id" label="机构ID" />
      <el-table-column prop="orgName" label="机构名称" />
      <el-table-column prop="cnt" label="考勤人次" />
    </el-table>
  </CommonPage>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import CommonPage from '@/components/common/CommonPage.vue'
import { getAttendanceGroupByOrg } from '@/api/center'

const loading = ref(false)
const tableData = ref([])
const month = ref('')

const loadData = async () => {
  loading.value = true
  try {
    const res = await getAttendanceGroupByOrg({ workMonth: month.value })
    tableData.value = res.data || []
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
