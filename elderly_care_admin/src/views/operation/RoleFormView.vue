<template>
  <div class="role-form-page">
    <div class="form-card">
      <el-form ref="formRef" :model="form" :rules="formRules" label-position="top">
        <!-- 角色名称 -->
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" placeholder="请输入" style="max-width: 400px" />
        </el-form-item>

        <!-- 权限配置 -->
        <el-form-item label="权限配置" required>
          <el-tree
            ref="treeRef"
            :data="menuTree"
            show-checkbox
            node-key="id"
            :default-checked-keys="checkedKeys"
            :props="{ label: 'title', children: 'children' }"
            class="perm-tree"
          />
        </el-form-item>
      </el-form>
    </div>

    <!-- 底部操作栏 -->
    <div class="form-footer">
      <el-button @click="goBack">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { listRoles, saveRole, updateRole } from '@/api/operation'

const route = useRoute()
const router = useRouter()
const isEdit = !!route.query.id
const submitting = ref(false)
const formRef = ref(null)
const treeRef = ref(null)
const checkedKeys = ref([])

const form = reactive({
  roleId: null,
  roleName: ''
})

const formRules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }]
}

// 运营端菜单树（与实际路由对应）
const menuTree = ref([
  {
    id: 'dashboard',
    title: '首页',
    children: []
  },
  {
    id: 'org',
    title: '机构管理',
    children: []
  },
  {
    id: 'account-setting-group',
    title: '账号设置',
    children: [
      { id: 'account-manage', title: '账号管理' },
      { id: 'role-manage', title: '角色管理' },
      { id: 'account-setting', title: '账号设置' }
    ]
  }
])

function goBack() {
  router.push('/operation/role-manage')
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
  } catch { return }

  // 获取选中的权限节点（含半选）
  const checkedNodes = treeRef.value.getCheckedKeys(false)
  const halfChecked = treeRef.value.getHalfCheckedKeys()
  const allPerms = [...checkedNodes, ...halfChecked]

  submitting.value = true
  try {
    if (isEdit) {
      await updateRole(form.roleId, { roleName: form.roleName, permissions: allPerms })
      ElMessage.success('编辑成功')
    } else {
      await saveRole({ roleName: form.roleName, permissions: allPerms })
      ElMessage.success('新增成功')
    }
    router.push('/operation/role-manage')
  } catch (e) {
    // 错误已在拦截器中提示
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  // 编辑模式回填数据
  if (isEdit) {
    route.meta.breadcrumb = [
      { title: '角色管理', link: '/operation/role-manage' },
      { title: '编辑角色' }
    ]
    const id = Number(route.query.id)
    try {
      const res = await listRoles({ pageNum: 1, pageSize: 100 })
      const row = (res.data?.records || []).find(r => r.roleId === id)
      if (row) {
        form.roleId = row.roleId
        form.roleName = row.roleName || ''
        // 回填已选权限（roleDescription 存的是逗号拼接的权限 id）
        const perms = row.roleDescription || row.permissions
        checkedKeys.value = perms ? perms.split(',').filter(Boolean) : []
      }
    } catch (e) { console.error(e) }
  }
})
</script>

<style scoped lang="scss">
.role-form-page {
  padding: 0;
  height: 100%;
  box-sizing: border-box;
  background: #f0f2f5;
  display: flex;
  flex-direction: column;
}

.form-card {
  background: #fff;
  border-radius: 4px;
  padding: 24px 28px;
  margin: 16px;
  flex: 1;
  overflow-y: auto;
}

.perm-tree {
  max-width: 600px;
}

.form-footer {
  display: flex;
  justify-content: center;
  gap: 12px;
  padding: 16px 0 24px;
  background: #f0f2f5;
  flex-shrink: 0;
}
</style>
