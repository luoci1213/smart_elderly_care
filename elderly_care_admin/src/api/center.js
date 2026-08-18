import request from '@/utils/request'

// 集团标准库
export const listStandardCareLevels = (params) => request({ url: '/web/center/standard/care-level/list', method: 'get', params })
export const saveStandardCareLevel = (data) => request({ url: '/web/center/standard/care-level', method: 'post', data })
export const updateStandardCareLevel = (id, data) => request({ url: `/web/center/standard/care-level/${id}`, method: 'put', data })

// 人员资质
export const listCenterStaff = (params) => request({ url: '/web/center/staff/list', method: 'get', params })
export const saveCenterStaff = (data) => request({ url: '/web/center/staff', method: 'post', data })
export const getStaffQualificationStats = () => request({ url: '/web/center/staff/qualification-stats', method: 'get' })

// 统一排班
export const getAttendanceGroupByOrg = (params) => request({ url: '/web/center/attendance/group-by-org', method: 'get', params })

// 供应商管理
export const listSuppliers = (params) => request({ url: '/web/center/supplier/list', method: 'get', params })
export const saveSupplier = (data) => request({ url: '/web/center/supplier', method: 'post', data })
export const updateSupplier = (id, data) => request({ url: `/web/center/supplier/${id}`, method: 'put', data })
export const deleteSupplier = (id) => request({ url: `/web/center/supplier/${id}`, method: 'delete' })

// 集中采购
export const listCenterSuppliers = (params) => request({ url: '/web/center/supplier/list', method: 'get', params })
export const listProcurements = (params) => request({ url: '/web/center/procurement/list', method: 'get', params })
export const saveProcurement = (data) => request({ url: '/web/center/procurement', method: 'post', data })
export const updateProcurementStatus = (id, status) => request({ url: `/web/center/procurement/${id}/status`, method: 'put', params: { status } })
export const getPurchaseDetail = (id) => request({ url: `/web/center/procurement/${id}`, method: 'get' })
export const shipPurchase = (id) => request({ url: `/web/center/procurement/${id}/ship`, method: 'put' })

// 食材管理
export const listIngredients = (params) => request({ url: '/web/center/ingredient/list', method: 'get', params })
export const saveIngredient = (data) => request({ url: '/web/center/ingredient', method: 'post', data })
export const updateIngredient = (id, data) => request({ url: `/web/center/ingredient/${id}`, method: 'put', data })
export const deleteIngredient = (id) => request({ url: `/web/center/ingredient/${id}`, method: 'delete' })
export const updateIngredientPrice = (id, data) => request({ url: `/web/center/ingredient/${id}/price`, method: 'put', data })
export const getIngredientDetail = (id) => request({ url: `/web/center/ingredient/${id}/detail`, method: 'get' })
export const getIngredientPriceHistory = (id) => request({ url: `/web/center/ingredient/${id}/price-history`, method: 'get' })

// 机构列表（下拉用）
export const listOrgs = (params) => request({ url: '/web/operation/org/list', method: 'get', params })

// 集团报表
export const getOrgOccupancyReport = () => request({ url: '/web/center/report/org-occupancy', method: 'get' })
export const getQualityCompare = () => request({ url: '/web/center/report/quality-compare', method: 'get' })

// 质量督导
export const listInspections = (params) => request({ url: '/web/center/inspection/list', method: 'get', params })
export const listRectification = (params) => request({ url: '/web/center/inspection/rectification', method: 'get', params })
