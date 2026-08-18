<template>
  <div class="task-reward-settings">
    <!-- 任务奖励积分设置 -->
    <div class="section">
      <div class="section-title"><span class="title-bar"></span>任务奖励积分设置</div>
      <div class="table-wrap">
        <el-table :data="taskList" stripe>
          <el-table-column type="index" label="序号" width="60" align="center" />
          <el-table-column prop="taskName" label="任务名称" min-width="140" />
          <el-table-column label="奖励积分" min-width="200">
            <template #default="{ row }">
              <el-input v-model.number="row.rewardPoints" placeholder="请输入" />
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <!-- 积分与人民币比率设置 -->
    <div class="section">
      <div class="section-title"><span class="title-bar"></span>积分与人民币比率设置</div>
      <div class="rate-row">
        <span class="rate-label">1积分 =</span>
        <el-input v-model.number="pointsToRmb" style="width:120px" />
        <span class="rate-unit">人民币</span>
      </div>
    </div>

    <!-- 保存按钮 -->
    <div class="btn-wrap">
      <el-button type="primary" @click="handleSave">保存设置</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getTaskRewardConfig, saveTaskRewardConfig, getPointsRate, savePointsRate } from '@/api/institution'

const taskList = ref([])
const pointsToRmb = ref(1)

async function loadConfig() {
  try {
    const res = await getTaskRewardConfig()
    taskList.value = res.data || []
  } catch (e) { console.error(e) }
  try {
    const res = await getPointsRate()
    pointsToRmb.value = res.data?.pointsToRmb || 1
  } catch (e) { console.error(e) }
}

async function handleSave() {
  try {
    await saveTaskRewardConfig(taskList.value)
    await savePointsRate({ pointsToRmb: pointsToRmb.value })
    ElMessage.success('保存成功')
  } catch (e) {
    ElMessage.error('保存失败')
  }
}

onMounted(loadConfig)
</script>

<style scoped>
.task-reward-settings { padding: 20px; background: #fff; border-radius: 4px; }

.section { margin-bottom: 28px; }
.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 8px;
}
.title-bar {
  display: inline-block;
  width: 4px;
  height: 16px;
  background: #409eff;
  border-radius: 2px;
}

.table-wrap {
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #ebeef5;
}
.table-wrap :deep(.el-table) { --el-table-border-color: #ebeef5; }
.table-wrap :deep(.el-table th.el-table__cell),
.table-wrap :deep(.el-table td.el-table__cell) {
  border-right: 1px solid #ebeef5;
}
.table-wrap :deep(.el-table .el-table__cell:last-child) {
  border-right: none;
}

.rate-row {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: #606266;
}
.rate-label { white-space: nowrap; }
.rate-unit { white-space: nowrap; }

.btn-wrap { display: flex; justify-content: center; margin-top: 30px; padding-bottom: 20px; }
</style>
