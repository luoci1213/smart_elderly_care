<template>
  <CommonPage title="排班管理">
    <!-- 老人信息 -->
    <div class="elderly-info-bar">
      <div class="info-row"><span class="label">老人姓名：</span><span class="value">{{ elderlyName }}</span></div>
      <div class="info-row"><span class="label">身份证/护照号：</span><span class="value">{{ idCard }}</span></div>
      <div class="info-row"><span class="label">床位号：</span><span class="value">{{ bedNo }}</span></div>
    </div>

    <!-- 排班设置表格 -->
    <div class="schedule-section">
      <div class="section-header">
        <h3 class="section-title">排班设置</h3>
        <div class="section-actions">
          <el-button type="primary" :loading="autoLoading" @click="handleAuto">自动分配</el-button>
          <el-button type="success" :loading="saveLoading" @click="handleSave">保存排班</el-button>
        </div>
      </div>
      <el-table :data="scheduleRows" border class="schedule-table" header-cell-class-name="schedule-th">
        <el-table-column label="" width="100" align="center">
          <template #default="{ row }">{{ row.shift }}</template>
        </el-table-column>
        <el-table-column v-for="day in weekDays" :key="day" :label="day" align="center" min-width="120">
          <template #default="{ row }">
            <div class="cell-staff">
              <template v-for="(staff, idx) in (row.staffMap[day] || [])" :key="idx">
                <el-avatar :size="32" :src="staff.avatar" class="staff-avatar">
                  {{ (staff.name || '?').charAt(0) }}
                </el-avatar>
                <span class="staff-name">{{ staff.name }}</span>
              </template>
              <el-button link type="primary" size="small" @click="openSelectStaff(row.shift, day)">+ 请选择</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="action-bar">
      <el-button @click="goBack">返回</el-button>
    </div>

    <!-- 选择护工弹窗 -->
    <el-dialog v-model="selectDialogVisible" title="选择护工" width="480px" destroy-on-close append-to-body>
      <el-table :data="staffList" border size="small" max-height="360" @selection-change="onSelectionChange">
        <el-table-column type="selection" width="45" />
        <el-table-column label="头像" width="60" align="center">
          <template #default="{ row }">
            <el-avatar :size="28" :src="row.avatar">{{ (row.name || '?').charAt(0) }}</el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="姓名" />
        <el-table-column prop="role" label="角色" width="90" align="center" />
      </el-table>
      <template #footer>
        <el-button @click="selectDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmSelectStaff">确定</el-button>
      </template>
    </el-dialog>
  </CommonPage>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter, useRoute } from 'vue-router'
import CommonPage from '@/components/common/CommonPage.vue'
import { listCaregivers, listElderSchedule, saveElderSchedule, autoElderSchedule } from '@/api/institution'
import { getAvatar } from '@/utils/avatar'

const router = useRouter()
const route = useRoute()

// 从路由参数获取老人信息
const elderlyId = ref(route.query.elderlyId || '')
const elderlyName = ref(route.query.elderlyName || '')
const idCard = ref(route.query.idCard || '')
const bedNo = ref(route.query.bedNo || '')

const weekDays = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']

// 排班数据：白班 / 夜班 × 每天的护工列表
const scheduleRows = reactive([
  {
    shift: '白班',
    staffMap: {
      '周一': [], '周二': [], '周三': [], '周四': [],
      '周五': [], '周六': [], '周日': []
    }
  },
  {
    shift: '夜班',
    staffMap: {
      '周一': [], '周二': [], '周三': [], '周四': [],
      '周五': [], '周六': [], '周日': []
    }
  }
])

// 选择护工弹窗
const selectDialogVisible = ref(false)
const staffList = ref([])
const selectedStaff = ref([])
const currentShift = ref('')
const currentDay = ref('')

// 加载已有排班（从后端拉取并填充表格）
const loadScheduleData = async () => {
  if (!elderlyId.value) return
  try {
    const res = await listElderSchedule(elderlyId.value)
    const list = res.data || []
    // 清空
    scheduleRows.forEach(row => {
      weekDays.forEach(d => { row.staffMap[d] = [] })
    })
    list.forEach(s => {
      const row = scheduleRows.find(r => r.shift === s.shiftName)
      if (row && s.weekDay) {
        row.staffMap[s.weekDay] = [{
          id: s.caregiverId,
          name: s.caregiverName,
          avatar: getAvatar(s.caregiverName)
        }]
      }
    })
  } catch (e) {
    console.error('[ElderlySchedule] 加载排班失败:', e)
  }
}

// 加载可选护工列表
const loadStaffList = async () => {
  try {
    const res = await listCaregivers({ pageSize: 200 })
    const data = res.data || {}
    const arr = Array.isArray(data) ? data : (data.list || data.records || [])
    staffList.value = arr.map(s => ({
      id: s.caregiverId || s.caregiver_id,
      name: s.staff_name || s.name || s.caregiverName,
      avatar: getAvatar(s.staff_name || s.name || s.caregiverName),
      role: s.position || s.role || '护工'
    }))
  } catch (e) {
    console.error('[ElderlySchedule] 加载护工列表失败:', e)
  }
}

// 自动分配
const autoLoading = ref(false)
const handleAuto = async () => {
  if (!elderlyId.value) { ElMessage.warning('缺少老人ID'); return }
  autoLoading.value = true
  try {
    const res = await autoElderSchedule(elderlyId.value)
    const list = res.data || []
    // 先清空
    scheduleRows.forEach(row => { weekDays.forEach(d => { row.staffMap[d] = [] }) })
    list.forEach(s => {
      const row = scheduleRows.find(r => r.shift === s.shiftName)
      if (row && s.weekDay) {
        row.staffMap[s.weekDay] = [{
          id: s.caregiverId,
          name: s.caregiverName,
          avatar: getAvatar(s.caregiverName)
        }]
      }
    })
    ElMessage.success('已自动分配，记得点"保存排班"')
  } catch (e) {
    ElMessage.error('自动分配失败: ' + (e.message || e))
  } finally {
    autoLoading.value = false
  }
}

// 保存排班
const saveLoading = ref(false)
const handleSave = async () => {
  if (!elderlyId.value) { ElMessage.warning('缺少老人ID'); return }
  // 收集表格数据
  const schedules = []
  scheduleRows.forEach(row => {
    weekDays.forEach(day => {
      const staffs = row.staffMap[day] || []
      staffs.forEach(st => {
        schedules.push({
          shiftName: row.shift,
          weekDay: day,
          caregiverId: st.id || null,
          caregiverName: st.name || ''
        })
      })
    })
  })
  saveLoading.value = true
  try {
    await saveElderSchedule(elderlyId.value, schedules)
    ElMessage.success('排班已保存')
  } catch (e) {
    ElMessage.error('保存失败: ' + (e.message || e))
  } finally {
    saveLoading.value = false
  }
}

// 打开选择护工弹窗
const openSelectStaff = (shift, day) => {
  currentShift.value = shift
  currentDay.value = day
  selectedStaff.value = []
  selectDialogVisible.value = true
  if (!staffList.value.length) loadStaffList()
}

const onSelectionChange = (rows) => {
  selectedStaff.value = rows
}

// 确认选择
const confirmSelectStaff = () => {
  if (!currentShift.value || !currentDay.value) return
  const targetRow = scheduleRows.find(r => r.shift === currentShift.value)
  if (targetRow) {
    targetRow.staffMap[currentDay.value] = selectedStaff.value.map(s => ({
      id: s.id, name: s.name, avatar: s.avatar
    }))
  }
  selectDialogVisible.value = false
}

const goBack = () => router.back()

onMounted(() => {
  loadScheduleData()
  loadStaffList()
})
</script>

<style scoped lang="scss">
.elderly-info-bar {
  display: flex;
  gap: 40px;
  padding: 16px 20px;
  background: #fafafa;
  border-radius: 8px;
  margin-bottom: 16px;
  .info-row {
    font-size: 14px;
    .label { color: #606266; font-weight: 500; }
    .value { color: #303133; margin-left: 4px; }
  }
}

.schedule-section {
  .section-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 12px;
  }
  .section-title {
    font-size: 15px;
    font-weight: 600;
    color: #303133;
    margin: 0;
  }
}
.schedule-table {
  border-radius: 8px;
  overflow: hidden;
}
.schedule-th {
  background: #f5f7fa !important;
  color: #303133;
  font-weight: 600;
}
.cell-staff {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 4px 10px;
  min-height: 40px;
  padding: 4px 0;
}
.staff-avatar {
  cursor: default;
}
.staff-name {
  font-size: 12px;
  color: #606266;
}
.action-bar {
  margin-top: 24px;
  text-align: center;
}
</style>
