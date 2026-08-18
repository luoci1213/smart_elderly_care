<template>
  <div class="care-plan-page">
    <!-- 页面标题栏 -->
    <div class="page-header">
      <span class="page-title">计划任务</span>
      <span class="elderly-name" v-if="elderlyName">{{ elderlyName }}</span>
    </div>

    <!-- 计划类型切换 -->
    <div class="plan-type-bar">
      <span class="label">* 计划类型</span>
      <el-radio-group v-model="planType" @change="onPlanTypeChange">
        <el-radio value="daily">日循环</el-radio>
        <el-radio value="weekly">周循环</el-radio>
        <el-radio value="monthly">月循环</el-radio>
      </el-radio-group>
    </div>

    <!-- 时间轴主体 -->
    <div class="timeline-container" v-loading="loading">
      <!-- 表头 -->
      <div class="timeline-header">
        <div class="time-col-header"></div>
        <div class="task-col-header"></div>
      </div>

      <!-- 时间行 + 任务区 -->
      <div class="timeline-body">
        <div
          v-for="(slot, idx) in timeSlots"
          :key="slot.key"
          class="timeline-row"
          :class="{ 'has-task': getTasksForSlot(slot).length > 0 }"
        >
          <!-- 左侧时间标签 -->
          <div class="time-label">{{ slot.label }}</div>
          <!-- 右侧任务区域 -->
          <div class="task-area" @click="openAddDialog(slot)" @dragover.prevent @drop="onDrop($event, slot)">
            <!-- 已有任务卡片 -->
            <div
              v-for="task in getTasksForSlot(slot)"
              :key="task.id || task._localId"
              class="task-card"
              draggable="true"
              @dragstart="onDragStart($event, task)"
              @click.stop="openEditDialog(task, slot)"
            >
              <div class="task-time">{{ formatTaskTime(task) }}</div>
              <div class="task-name">{{ task.taskName }}</div>
              <!-- 删除按钮 -->
              <el-icon class="task-delete" @click.stop="removeTask(task)"><Close /></el-icon>
            </div>
            <!-- 空白提示 -->
            <span v-if="getTasksForSlot(slot).length === 0" class="empty-hint">点击添加任务</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部操作栏 -->
    <div class="footer-bar">
      <el-button @click="handleCancel">取消</el-button>
      <el-button type="primary" @click="handleSave">保存</el-button>
    </div>

    <!-- 添加/编辑任务弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="editingTask ? '编辑任务' : '添加任务'"
      width="440px"
      :close-on-click-modal="false"
    >
      <el-form :model="taskForm" label-width="90px" size="default">
        <el-form-item label="任务名称" required>
          <el-input v-model="taskForm.taskName" placeholder="如：健康洗澡、服药、测量血压..." />
        </el-form-item>
        <el-form-item label="开始时间" required>
          <el-time-select
            v-model="taskForm.startTime"
            start="06:00"
            step="00:30"
            end="22:00"
            placeholder="选择开始时间"
          />
        </el-form-item>
        <el-form-item label="结束时间" required>
          <el-time-select
            v-model="taskForm.endTime"
            start="06:00"
            step="00:30"
            end="22:00"
            placeholder="选择结束时间"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="taskForm.remark" type="textarea" :rows="2" placeholder="可选填写备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmTask">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Close } from '@element-plus/icons-vue'
import { listCarePlan, saveCarePlan } from '@/api/institution'

const route = useRoute()
const router = useRouter()

// ---- 数据 ----
const loading = ref(false)
const planType = ref('daily') // daily | weekly | monthly
const elderlyId = ref(route.query.elderlyId || '')
const elderlyName = ref(route.query.elderlyName || '')

// 任务列表（从接口加载 / 本地编辑）
const tasks = ref([])       // 已保存的原始数据，用于比对变更
const localTasks = ref([])  // 当前编辑中的数据

let _localIdCounter = 0
function nextLocalId() {
  return '__local_' + (++_localIdCounter)
}

// ---- 时间槽定义（7:00 ~ 18:00，每小时一行）----
const timeSlots = computed(() => {
  const slots = []
  for (let h = 7; h <= 18; h++) {
    const hour12 = h <= 12 ? h : h - 12
    const period = h < 12 ? '上午' : (h === 12 ? '中午' : '下午')
    slots.push({
      key: `${h}`,
      label: `${period}${hour12}时`,
      hour: h,
      startMin: 0,
      endMin: 59
    })
  }
  return slots
})

// ---- 弹窗相关 ----
const dialogVisible = ref(false)
const editingTask = ref(null)     // 正在编辑的任务（null=新增）
const currentSlot = ref(null)     // 点击的时间槽

const taskForm = reactive({
  taskName: '',
  startTime: '',
  endTime: '',
  remark: ''
})

function resetForm() {
  taskForm.taskName = ''
  taskForm.startTime = ''
  taskForm.endTime = ''
  taskForm.remark = ''
}

// ---- 任务匹配：根据时间槽获取该时段的任务 ----
function getTasksForSlot(slot) {
  return localTasks.value.filter(t => {
    const startH = parseInt((t.startTime || '08:00').split(':')[0], 10)
    return startH === slot.hour
  })
}

function formatTaskTime(task) {
  const s = task.startTime || '--:--'
  const e = task.endTime || '--:--'
  // 截取 HH:MM
  return `${s}-${e}`
}

// ---- 打开弹窗 ----
function openAddDialog(slot) {
  editingTask.value = null
  currentSlot.value = slot
  resetForm()
  // 默认填充当前时段
  const h = String(slot.hour).padStart(2, '0')
  taskForm.startTime = `${h}:00`
  taskForm.endTime = `${h}:30`
  dialogVisible.value = true
}

function openEditDialog(task, slot) {
  editingTask.value = task
  currentSlot.value = slot
  taskForm.taskName = task.taskName || ''
  taskForm.startTime = task.startTime || ''
  taskForm.endTime = task.endTime || ''
  taskForm.remark = task.remark || ''
  dialogVisible.value = true
}

// ---- 确认新增/编辑 ----
function confirmTask() {
  if (!taskForm.taskName.trim()) {
    ElMessage.warning('请输入任务名称')
    return
  }
  if (!taskForm.startTime || !taskForm.endTime) {
    ElMessage.warning('请选择完整的时间范围')
    return
  }

  if (editingTask.value) {
    // 编辑已有任务
    Object.assign(editingTask.value, {
      taskName: taskForm.taskName.trim(),
      startTime: taskForm.startTime,
      endTime: taskForm.endTime,
      remark: taskForm.remark
    })
  } else {
    // 新增
    localTasks.value.push({
      _localId: nextLocalId(),
      elderlyId: elderlyId.value,
      planType: planType.value,
      taskName: taskForm.taskName.trim(),
      startTime: taskForm.startTime,
      endTime: taskForm.endTime,
      remark: taskForm.remark
    })
  }
  dialogVisible.value = false
}

// ---- 删除任务 ----
function removeTask(task) {
  const idx = localTasks.value.indexOf(task)
  if (idx !== -1) {
    localTasks.value.splice(idx, 1)
  }
}

// ---- 拖拽（同页面内移动任务到不同时段）----
function onDragStart(e, task) {
  e.dataTransfer.setData('taskJSON', JSON.stringify(task))
}

function onDrop(e, slot) {
  e.preventDefault()
  try {
    const raw = e.dataTransfer.getData('taskJSON')
    if (!raw) return
    const taskData = JSON.parse(raw)
    // 找到原任务并修改其 startTime 使其落入新时段
    const target = localTasks.value.find(t =>
      (t.id && t.id === taskData.id) || (t._localId && t._localId === taskData._localId)
    )
    if (target) {
      const h = String(slot.hour).padStart(2, '0')
      const oldStart = target.startTime
      target.startTime = `${h}:${oldStart ? oldStart.split(':')[1] : '00'}`
      // 保持时长不变则自动算 endTime
      if (target.endTime) {
        const oldDuration = calcDuration(oldStart, target.endTime)
        target.endTime = addMinutes(target.startTime, oldDuration)
      }
    }
  } catch (_) {
    /* ignore */
  }
}

function calcDuration(start, end) {
  if (!start || !end) return 30
  const [sh, sm] = start.split(':').map(Number)
  const [eh, em] = end.split(':').map(Number)
  return (eh * 60 + em) - (sh * 60 + sm)
}

function addMinutes(time, mins) {
  if (!time) return '00:00'
  const [h, m] = time.split(':').map(Number)
  const total = h * 60 + m + (mins || 0)
  const nh = Math.floor(total / 60)
  const nm = total % 60
  return `${String(nh).padStart(2, '0')}:${String(nm).padStart(2, '0')}`
}

// ---- 计划类型切换 ----
async function onPlanTypeChange(val) {
  await loadPlanData()
}

// ---- 加载后端数据 ----
async function loadPlanData() {
  if (!elderlyId.value) return
  loading.value = true
  try {
    const res = await listCarePlan({ elderlyId: elderlyId.value, planType: planType.value })
    if (res.code === 200) {
      const list = res.data || []
      tasks.value = [...list]
      localTasks.value = list.map(t => ({ ...t }))
    }
  } catch (e) {
    console.error('[CarePlan] 加载失败', e)
  } finally {
    loading.value = false
  }
}

// ---- 保存 ----
async function handleSave() {
  if (!elderlyId.value) {
    ElMessage.warning('缺少老人 ID')
    return
  }
  loading.value = true
  try {
    const payload = localTasks.value.map(t => ({
      id: t.id || null,
      elderlyId: elderlyId.value,
      planType: planType.value,
      taskName: t.taskName,
      startTime: t.startTime,
      endTime: t.endTime,
      remark: t.remark || ''
    }))
    const res = await saveCarePlan(payload)
    if (res.code === 200) {
      ElMessage.success('保存成功')
      router.back()
    } else {
      ElMessage.error(res.msg || '保存失败')
    }
  } catch (e) {
    console.error('[CarePlan] 保存失败', e)
    ElMessage.error('保存异常')
  } finally {
    loading.value = false
  }
}

// ---- 取消 ----
function handleCancel() {
  router.back()
}

// ---- 初始化 ----
onMounted(() => {
  if (!elderlyId.value) {
    ElMessage.warning('缺少老人参数')
  } else {
    loadPlanData()
  }
})
</script>

<style scoped>
.care-plan-page {
  padding: 20px;
  width: 100%;
  background: #fff;
  border-radius: 4px;
  min-height: calc(100vh - 120px);
  display: flex;
  flex-direction: column;
}

/* 标题 */
.page-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}
.page-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}
.elderly-name {
  font-size: 14px;
  color: #606266;
  background: #f0f2f5;
  padding: 2px 10px;
  border-radius: 3px;
}

/* 计划类型 */
.plan-type-bar {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
}
.plan-type-bar .label {
  font-size: 14px;
  color: #303133;
  white-space: nowrap;
}

/* 时间轴容器 */
.timeline-container {
  flex: 1;
  border: 1px solid #EBEEF5;
  border-radius: 4px;
  overflow: hidden;
}

.timeline-header {
  display: flex;
  border-bottom: 1px solid #EBEEF5;
  background: #FAFAFA;
}
.time-col-header {
  width: 100px;
  min-width: 100px;
  padding: 10px 0;
  text-align: center;
  font-size: 13px;
  color: #909399;
  border-right: 1px solid #EBEEF5;
}
.task-col-header {
  flex: 1;
  padding: 10px 16px;
  font-size: 13px;
  color: #909399;
}

/* 主体 */
.timeline-body {
  overflow-y: auto;
  max-height: calc(100vh - 300px);
}

.timeline-row {
  display: flex;
  border-bottom: 1px solid #F0F0F0;
  min-height: 56px;
  transition: background 0.15s;
}
.timeline-row:hover {
  background: #FAFCFF;
}

/* 左侧时间 */
.time-label {
  width: 100px;
  min-width: 100px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  color: #606266;
  border-right: 1px solid #EBEEF5;
  background: #FAFAFA;
  user-select: none;
}

/* 右侧任务区 */
.task-area {
  flex: 1;
  padding: 6px 12px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
  cursor: pointer;
  min-height: 44px;
}
.empty-hint {
  font-size: 12px;
  color: #C0C4CC;
  user-select: none;
}

/* 任务卡片 */
.task-card {
  background: #E8F4FD;
  border: 1px solid #B3D8FF;
  border-radius: 4px;
  padding: 6px 10px;
  font-size: 12px;
  color: #1E90FF;
  position: relative;
  cursor: grab;
  max-width: 280px;
  transition: box-shadow 0.15s, transform 0.1s;
}
.task-card:hover {
  box-shadow: 0 2px 8px rgba(30, 144, 255, 0.18);
  transform: translateY(-1px);
}
.task-card:active {
  cursor: grabbing;
}
.task-time {
  font-size: 11px;
  color: #409EFF;
  margin-bottom: 2px;
}
.task-name {
  font-size: 13px;
  font-weight: 500;
  color: #0070CC;
  word-break: break-all;
}
.task-delete {
  position: absolute;
  top: 2px;
  right: 4px;
  font-size: 12px;
  color: #F56C6C;
  cursor: pointer;
  opacity: 0;
  transition: opacity 0.15s;
  padding: 2px;
}
.task-card:hover .task-delete {
  opacity: 1;
}

/* 底部操作 */
.footer-bar {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #EBEEF5;
}
</style>
