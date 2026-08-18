<template>
  <div class="dept-page">
    <!-- 部门树 -->
    <div class="tree-panel">
      <el-tree
        ref="treeRef"
        :data="treeData"
        :props="{ label: 'label', children: 'children' }"
        node-key="id"
        default-expand-all
        highlight-current
        :expand-on-click-node="false"
        @node-click="handleNodeClick"
      >
        <template #default="{ node, data }">
          <span class="tree-node">
            <span>{{ data.label }}</span>
            <span class="tree-ops" v-if="data.parentId !== 0" @click.stop>
              <el-button link type="primary" size="small" @click="handleEdit(data)">编辑</el-button>
              <el-button link type="danger" size="small" @click="handleDelete(data)">删除</el-button>
            </span>
          </span>
        </template>
      </el-tree>
    </div>

    <!-- 编辑部门弹窗 -->
    <el-dialog v-model="editVisible" title="编辑部门" width="420px" :close-on-click-modal="false">
      <el-form :model="editForm" label-width="90px">
        <el-form-item label="部门名称" required>
          <el-input v-model="editForm.deptName" placeholder="人事部" maxlength="30" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 删除确认弹窗 -->
    <el-dialog v-model="delVisible" title="删除确认" width="400px">
      <p>{{ delMsg }}</p>
      <p class="del-hint" v-if="delHint">{{ delHint }}</p>
      <template #footer>
        <el-button @click="delVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDelete">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const treeData = ref([])
const treeRef = ref(null)
const editVisible = ref(false)
const delVisible = ref(false)
const delMsg = ref('')
const delHint = ref('')
const delId = ref(null)
const editForm = ref({ id: null, deptName: '', parentId: 0 })

const loadTree = async () => {
  try {
    const res = await request.get('/web/institution/department/tree')
    treeData.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const handleNodeClick = (data) => {
  // 点击节点可扩展逻辑
}

const handleEdit = (data) => {
  editForm.value = { id: data.id, deptName: data.label, parentId: data.parentId }
  editVisible.value = true
}

const handleDelete = (data) => {
  delId.value = data.id
  delMsg.value = `是否确认删除该部门`
  delHint.value = '删除后将不可恢复'
  delVisible.value = true
}

const submitEdit = async () => {
  if (!editForm.value.deptName || !editForm.value.deptName.trim()) {
    ElMessage.warning('请输入部门名称')
    return
  }
  try {
    await request.post('/web/institution/department', editForm.value)
    ElMessage.success('保存成功')
    editVisible.value = false
    loadTree()
  } catch (e) {
    // error handled by interceptor
  }
}

const confirmDelete = async () => {
  try {
    await request.delete(`/web/institution/department/${delId.value}`)
    ElMessage.success('删除成功')
    delVisible.value = false
    loadTree()
  } catch (e) {
    // error handled by interceptor
  }
}

onMounted(() => {
  loadTree()
})
</script>

<style scoped lang="scss">
.dept-page {
  padding: 20px;
}
.tree-panel {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  min-height: 300px;
}
.tree-node {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 14px;
  padding-right: 8px;
}
.tree-ops {
  display: flex;
  gap: 4px;
  opacity: 0;
  transition: opacity 0.2s;
}
.el-tree-node__content:hover .tree-ops {
  opacity: 1;
}
.del-hint {
  color: #999;
  font-size: 13px;
  margin-top: 4px;
}
</style>
