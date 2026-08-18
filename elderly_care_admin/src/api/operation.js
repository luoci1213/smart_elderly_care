import request from '@/utils/request'

// 租户管理
export const listTenants = (params) => request({ url: '/web/operation/tenant/list', method: 'get', params })
export const saveTenant = (data) => request({ url: '/web/operation/tenant', method: 'post', data })
export const updateTenantStatus = (id, status) => request({ url: `/web/operation/tenant/${id}/status`, method: 'put', params: { status } })

// 机构管理
export const listOrgs = (params) => request({ url: '/web/operation/org/list', method: 'get', params })
export const saveOrg = (data) => request({ url: '/web/operation/org', method: 'post', data })
export const updateOrg = (id, data) => request({ url: `/web/operation/org/${id}`, method: 'put', data })
export const updateOrgStatus = (id, status) => request({ url: `/web/operation/org/${id}/status`, method: 'put', params: { status } })
export const deleteOrg = (id) => request({ url: `/web/operation/org/${id}`, method: 'delete' })

// 区域管理
export const listRegions = (parentId) => request({ url: '/web/operation/region/list', method: 'get', params: parentId ? { parentId } : {} })
export const regionTree = () => request({ url: '/web/operation/region/tree', method: 'get' })

// 平台运营数据
export const getDashboard = () => request({ url: '/web/operation/dashboard', method: 'get' })
export const getOrgRanking = (params) => request({ url: '/web/operation/org-ranking', method: 'get', params })

// 财务管理
export const listOpTransactions = (params) => request({ url: '/web/operation/transaction/list', method: 'get', params })
export const saveOpTransaction = (data) => request({ url: '/web/operation/transaction', method: 'post', data })
export const getReconciliation = () => request({ url: '/web/operation/transaction/reconciliation', method: 'get' })

// 套餐管理
export const listPackages = () => request({ url: '/web/operation/package/list', method: 'get' })

// 系统配置
export const listDicts = (params) => request({ url: '/web/operation/dict/list', method: 'get', params })
export const saveDict = (data) => request({ url: '/web/operation/dict', method: 'post', data })
export const updateDict = (id, data) => request({ url: `/web/operation/dict/${id}`, method: 'put', data })
export const deleteDict = (id) => request({ url: `/web/operation/dict/${id}`, method: 'delete' })

// 公告
export const listNotices = (params) => request({ url: '/web/operation/notice/list', method: 'get', params })
export const saveNotice = (data) => request({ url: '/web/operation/notice', method: 'post', data })
export const updateNotice = (id, data) => request({ url: `/web/operation/notice/${id}`, method: 'put', data })
export const deleteNotice = (id) => request({ url: `/web/operation/notice/${id}`, method: 'delete' })

// 数据监控
export const getPendingApprovalCount = () => request({ url: '/web/operation/monitor/approval-pending', method: 'get' })
export const getTaskStats = () => request({ url: '/web/operation/monitor/task-stats', method: 'get' })

// 账号管理
export const listAccounts = (params) => request({ url: '/web/operation/account/list', method: 'get', params })
export const saveAccount = (data) => request({ url: '/web/operation/account', method: 'post', data })
export const updateAccount = (id, data) => request({ url: `/web/operation/account/${id}`, method: 'put', data })
export const deleteAccount = (id) => request({ url: `/web/operation/account/${id}`, method: 'delete' })

// 角色管理
export const listRoles = (params) => request({ url: '/web/operation/role/list', method: 'get', params })
export const saveRole = (data) => request({ url: '/web/operation/role', method: 'post', data })
export const updateRole = (id, data) => request({ url: `/web/operation/role/${id}`, method: 'put', data })
export const deleteRole = (id) => request({ url: `/web/operation/role/${id}`, method: 'delete' })

// 文件上传
export const uploadFile = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request({ url: '/web/operation/upload', method: 'post', data: formData, headers: { 'Content-Type': undefined } })
}
