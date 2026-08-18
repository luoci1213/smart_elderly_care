import request from '@/utils/request'

// 老人档案
export const listElderly = (params) => request({ url: '/web/institution/elderly/list', method: 'get', params })
export const getElderlyDetail = (id) => request({ url: `/web/institution/elderly/${id}`, method: 'get' })
export const saveElderly = (data) => request({ url: '/web/institution/elderly', method: 'post', data })
export const updateElderly = (id, data) => request({ url: `/web/institution/elderly/${id}`, method: 'put', data })
export const deleteElderly = (id) => request({ url: `/web/institution/elderly/${id}`, method: 'delete' })
export const assignCaregiver = (id, data) => request({ url: `/web/institution/elderly/${id}/caregiver`, method: 'put', data })

// 入住退住
export const listCheckIn = (params) => request({ url: '/web/institution/check-in/list', method: 'get', params })
export const saveCheckIn = (data) => request({ url: '/web/institution/check-in', method: 'post', data })
export const listCheckOut = (params) => request({ url: '/web/institution/check-out/list', method: 'get', params })

// ==================== 入院管理 ====================
export const listAdmissions = (params) => request({ url: '/web/institution/admission/list', method: 'get', params })
export const getAdmissionDetail = (id) => request({ url: '/web/institution/admission/detail', method: 'get', params: { id } })
export const saveAdmission = (data) => request({ url: '/web/institution/admission/save', method: 'post', data })
export const updateAdmission = (data) => request({ url: '/web/institution/admission/update', method: 'post', data })
export const deleteAdmission = (id) => request({ url: '/web/institution/admission/delete', method: 'post', params: { id } })
export const submitAdmission = (id) => request({ url: '/web/institution/admission/submit', method: 'post', params: { id } })
export const assessAdmission = (id) => request({ url: '/web/institution/admission/assess', method: 'post', params: { id } })
export const finishAdmission = (id) => request({ url: '/web/institution/admission/finish', method: 'post', params: { id } })
export const cancelAdmission = (id) => request({ url: '/web/institution/admission/cancel', method: 'post', params: { id } })

// 床位房间
export const listBeds = (params) => request({ url: '/web/institution/bed/list', method: 'get', params })
export const bedStatusStats = (params) => request({ url: '/web/institution/bed/status-stats', method: 'get', params })
export const bedRoomTree = () => request({ url: '/web/institution/bed/room-tree', method: 'get' })
export const saveBed = (data) => request({ url: '/web/institution/bed', method: 'post', data })
export const updateBed = (id, data) => request({ url: `/web/institution/bed/${id}`, method: 'put', data })
export const deleteBed = (id) => request({ url: `/web/institution/bed/${id}`, method: 'delete' })

// 楼层管理
export const listFloors = (params) => request({ url: '/web/institution/floor/list', method: 'get', params })
export const saveFloor = (data) => request({ url: '/web/institution/floor', method: 'post', data })
export const updateFloor = (id, data) => request({ url: `/web/institution/floor/${id}`, method: 'put', data })
export const deleteFloor = (id) => request({ url: `/web/institution/floor/${id}`, method: 'delete' })

// 房间管理
export const listRooms = (params) => request({ url: '/web/institution/room/list', method: 'get', params })
export const saveRoom = (data) => request({ url: '/web/institution/room', method: 'post', data })
export const updateRoom = (id, data) => request({ url: `/web/institution/room/${id}`, method: 'put', data })
export const deleteRoom = (id) => request({ url: `/web/institution/room/${id}`, method: 'delete' })

// 房型管理
export const listRoomTypes = (params) => request({ url: '/web/institution/room-type/list', method: 'get', params })
export const saveRoomType = (data) => request({ url: '/web/institution/room-type', method: 'post', data })
export const updateRoomType = (data) => request({ url: '/web/institution/room-type', method: 'put', data })
export const deleteRoomType = (id) => request({ url: `/web/institution/room-type/${id}`, method: 'delete' })
export const listCareLevels = (params) => request({ url: '/web/institution/sys-care-level/list', method: 'get', params })
export const saveCareLevel = (data) => request({ url: '/web/institution/sys-care-level', method: 'post', data })
export const updateCareLevel = (id, data) => request({ url: `/web/institution/sys-care-level/${id}`, method: 'put', data })
export const deleteCareLevel = (id) => request({ url: `/web/institution/sys-care-level/${id}`, method: 'delete' })

// 护理服务管理
export const listCareServices = (params) => request({ url: '/web/institution/care-service/list', method: 'get', params })
export const saveCareService = (data) => request({ url: '/web/institution/care-service', method: 'post', data })
export const updateCareService = (id, data) => request({ url: `/web/institution/care-service/${id}`, method: 'put', data })
export const deleteCareService = (id) => request({ url: `/web/institution/care-service/${id}`, method: 'delete' })

// 护理等级-配置护理项目
export const listCareLevelItems = (params) => request({ url: '/web/institution/sys-care-level-item/list', method: 'get', params })
export const saveCareLevelItem = (data) => request({ url: '/web/institution/sys-care-level-item', method: 'post', data })
export const updateCareLevelItem = (id, data) => request({ url: `/web/institution/sys-care-level-item/${id}`, method: 'put', data })
export const deleteCareLevelItem = (id) => request({ url: `/web/institution/sys-care-level-item/${id}`, method: 'delete' })
export const deleteCareLevelItemsByLevel = (levelId) => request({ url: `/web/institution/sys-care-level-item/by-level/${levelId}`, method: 'delete' })

// 护理项目管理
export const listCareItems = (params) => request({ url: '/web/institution/care-item/list', method: 'get', params })
export const saveCareItem = (data) => request({ url: '/web/institution/care-item', method: 'post', data })
export const updateCareItem = (id, data) => request({ url: `/web/institution/care-item/${id}`, method: 'put', data })
export const deleteCareItem = (id) => request({ url: `/web/institution/care-item/${id}`, method: 'delete' })

// 护理项目-配置服务
export const listCareItemServices = (params) => request({ url: '/web/institution/care-item-service/list', method: 'get', params })
export const saveCareItemService = (data) => request({ url: '/web/institution/care-item-service', method: 'post', data })
export const deleteCareItemService = (id) => request({ url: `/web/institution/care-item-service/${id}`, method: 'delete' })
export const deleteCareItemServiceByItemLevel = (params) => request({ url: '/web/institution/care-item-service/by-item-level', method: 'delete', params })

// 护工管理
export const listCaregivers = (params) => request({ url: '/web/institution/caregiver/list', method: 'get', params })
export const saveCaregiver = (data) => request({ url: '/web/institution/caregiver', method: 'post', data })
export const deleteCaregiver = (id) => request({ url: `/web/institution/caregiver/${id}`, method: 'delete' })

// 护理管理
export const listCareTasks = (params) => request({ url: '/web/institution/care-task/list', method: 'get', params })
export const saveCareTask = (data) => request({ url: '/web/institution/care-task', method: 'post', data })
export const updateCareTaskStatus = (id, status) => request({ url: `/web/institution/care-task/${id}/status`, method: 'put', params: { taskStatus: status } })
export const listBedTransfers = (params) => request({ url: '/web/institution/bed-transfer/list', method: 'get', params })

// 用药管理
export const listMedications = (params) => request({ url: '/web/institution/medication/list', method: 'get', params })
export const saveMedication = (data) => request({ url: '/web/institution/medication', method: 'post', data })
export const updateMedication = (id, data) => request({ url: `/web/institution/medication/${id}`, method: 'put', data })

// 外出管理
export const listOutings = (params) => request({ url: '/web/institution/outing/list', method: 'get', params })
export const saveOuting = (data) => request({ url: '/web/institution/outing', method: 'post', data })
export const updateOutingStatus = (id, status) => request({ url: `/web/institution/outing/${id}/status`, method: 'put', params: { status } })

// 外出申请审批
export const listOutingApprovals = (params) => request({ url: '/web/institution/outing/list', method: 'get', params })
export const getOutingDetail = (id) => request({ url: `/web/institution/outing/${id}`, method: 'get' })
export const approveOuting = (id) => request({ url: '/web/institution/outing/approve', method: 'post', params: { id } })
export const rejectOuting = (id) => request({ url: '/web/institution/outing/reject', method: 'post', params: { id } })

// 健康监测
export const listVitalSigns = (params) => request({ url: '/web/institution/vital-sign/list', method: 'get', params })
export const saveVitalSign = (data) => request({ url: '/web/institution/vital-sign', method: 'post', data })

// 膳食管理
export const listMeals = (params) => request({ url: '/web/institution/meal/list', method: 'get', params })
export const saveMeal = (data) => request({ url: '/web/institution/meal', method: 'post', data })
export const listIngredients = (params) => request({ url: '/web/institution/ingredient/list', method: 'get', params })
export const listSuppliers = (params) => request({ url: '/web/institution/supplier/list', method: 'get', params })

// 费用管理
export const listTransactions = (params) => request({ url: '/web/institution/transaction/list', method: 'get', params })
export const transactionStats = (params) => request({ url: '/web/institution/transaction/stats', method: 'get', params })
export const saveTransaction = (data) => request({ url: '/web/institution/transaction', method: 'post', data })

// 员工排班
export const listStaff = (params) => request({ url: '/web/institution/staff/list', method: 'get', params })
export const saveStaff = (data) => request({ url: '/web/institution/staff', method: 'post', data })
export const listAttendance = (params) => request({ url: '/web/institution/attendance/list', method: 'get', params })
export const listSalary = (params) => request({ url: '/web/institution/salary/list', method: 'get', params })

// 巡检查房
export const listWardRounds = (params) => request({ url: '/web/institution/ward-round/list', method: 'get', params })
export const saveWardRound = (data) => request({ url: '/web/institution/ward-round', method: 'post', data })
export const listNightPatrols = (params) => request({ url: '/web/institution/night-patrol/list', method: 'get', params })
export const exportNightPatrolExcel = (params) => request({ url: '/web/institution/night-patrol/export', method: 'get', params, responseType: 'blob' })

// 床位更换
export const listBedChanges = (params) => request({ url: '/web/institution/bed-change/list', method: 'get', params })
export const saveBedChange = (data) => request({ url: '/web/institution/bed-change', method: 'post', data })

// 事件审批
export const listApprovals = (params) => request({ url: '/web/institution/approval/list', method: 'get', params })
export const saveApproval = (data) => request({ url: '/web/institution/approval', method: 'post', data })
export const updateApprovalStatus = (id, status, finalOpinion) => request({ url: `/web/institution/approval/${id}/status`, method: 'put', params: { status, finalOpinion } })
export const listActivities = (params) => request({ url: '/web/institution/activity/list', method: 'get', params })
export const listEvaluations = (params) => request({ url: '/web/institution/evaluation/list', method: 'get', params })

// 审批设置
export const listApprovalFlows = (params) => request({ url: '/web/institution/approval-flow/list', method: 'get', params })
export const listApprovalNodes = (params) => request({ url: '/web/institution/approval-node/list', method: 'get', params })
export const saveApprovalNode = (data) => request({ url: '/web/institution/approval-node', method: 'post', data })
export const deleteApprovalNode = (id) => request({ url: `/web/institution/approval-node/${id}`, method: 'delete' })
export const moveApprovalNode = (data) => request({ url: '/web/institution/approval-node/move', method: 'put', data })
export const listStaffForSelect = (params) => request({ url: '/web/institution/staff/select-list', method: 'get', params })

// 任务管理（任务看板）
export const getTaskBoard = (params) => request({ url: '/web/institution/task/board', method: 'get', params })

// 老人排班管理
export const listElderSchedule = (elderlyId) => request({ url: '/web/institution/elder-schedule/list', method: 'get', params: { elderlyId } })
export const saveElderSchedule = (elderlyId, schedules) => request({ url: `/web/institution/elder-schedule/save?elderlyId=${elderlyId}`, method: 'post', data: schedules })
export const autoElderSchedule = (elderlyId) => request({ url: `/web/institution/elder-schedule/auto?elderlyId=${elderlyId}`, method: 'post' })

// 护理计划（计划任务）
export const listCarePlan = (params) => request({ url: '/web/institution/care-plan/list', method: 'get', params })
export const saveCarePlan = (data) => request({ url: '/web/institution/care-plan/save', method: 'post', data })

// 交接记录
export const listHandovers = (params) => request({ url: '/web/institution/handover/list', method: 'get', params })
export const getHandoverItems = (handoverId, params) => request({ url: `/web/institution/handover/${handoverId}/items`, method: 'get', params })

// 表单组件
export const listForms = (params) => request({ url: '/web/institution/form/list', method: 'get', params })
export const saveForm = (data) => request({ url: '/web/institution/form', method: 'post', data })
export const updateForm = (id, data) => request({ url: `/web/institution/form/${id}`, method: 'put', data })
export const deleteForm = (id) => request({ url: `/web/institution/form/${id}`, method: 'delete' })

// 表单题目
export const listQuestions = (params) => request({ url: '/web/institution/form-question/list', method: 'get', params })
export const saveQuestion = (data) => request({ url: '/web/institution/form-question', method: 'post', data })
export const updateQuestion = (id, data) => request({ url: `/web/institution/form-question/${id}`, method: 'put', data })
export const deleteQuestion = (id) => request({ url: `/web/institution/form-question/${id}`, method: 'delete' })

// 表单选项
export const listOptions = (params) => request({ url: '/web/institution/form-option/list', method: 'get', params })
export const saveOptionsBatch = (data) => request({ url: '/web/institution/form-option/batch', method: 'post', data })
export const deleteOption = (id) => request({ url: `/web/institution/form-option/${id}`, method: 'delete' })

// 护士测量记录
export const listBloodPressure = (params) => request({ url: '/web/institution/nurse-measure/blood-pressure/list', method: 'get', params })
export const listBloodSugar = (params) => request({ url: '/web/institution/nurse-measure/blood-sugar/list', method: 'get', params })
export const listBodyTemperature = (params) => request({ url: '/web/institution/nurse-measure/body-temperature/list', method: 'get', params })
export const saveBloodPressure = (data) => request({ url: '/web/institution/nurse-measure/blood-pressure', method: 'post', data })
export const saveBloodSugar = (data) => request({ url: '/web/institution/nurse-measure/blood-sugar', method: 'post', data })
export const saveBodyTemperature = (data) => request({ url: '/web/institution/nurse-measure/body-temperature', method: 'post', data })

// 采购申请
export const listProcurement = (params) => request({ url: '/web/institution/procurement/list', method: 'get', params })
export const getProcurementDetail = (id) => request({ url: `/web/institution/procurement/${id}`, method: 'get' })
export const createProcurement = (data) => request({ url: '/web/institution/procurement', method: 'post', data })
export const updateProcurement = (id, data) => request({ url: `/web/institution/procurement/${id}`, method: 'put', data })
export const deleteProcurement = (id) => request({ url: `/web/institution/procurement/${id}`, method: 'delete' })
export const submitProcurement = (id) => request({ url: `/web/institution/procurement/${id}/submit`, method: 'put' })
export const withdrawProcurement = (id) => request({ url: `/web/institution/procurement/${id}/withdraw`, method: 'put' })
export const shipProcurement = (id) => request({ url: `/web/institution/procurement/${id}/ship`, method: 'put' })
export const receiveProcurement = (id, data) => request({ url: `/web/institution/procurement/${id}/receive`, method: 'put', data })
export const ingredientOptions = (params) => request({ url: '/web/institution/ingredient/options', method: 'get', params })

// ==================== 潜在客户 ====================
export const listPotentialCustomer = (params) => request({ url: '/web/institution/potential-customer/list', method: 'get', params })
export const getPotentialCustomer = (id) => request({ url: `/web/institution/potential-customer/${id}`, method: 'get' })
export const createPotentialCustomer = (data) => request({ url: '/web/institution/potential-customer', method: 'post', data })
export const updatePotentialCustomer = (id, data) => request({ url: `/web/institution/potential-customer/${id}`, method: 'put', data })
export const deletePotentialCustomer = (id) => request({ url: `/web/institution/potential-customer/${id}`, method: 'delete' })
export const listConsults = (customerId) => request({ url: `/web/institution/potential-customer/${customerId}/consults`, method: 'get' })
export const createConsult = (customerId, data) => request({ url: `/web/institution/potential-customer/${customerId}/consult`, method: 'post', data })
export const updateConsult = (id, data) => request({ url: `/web/institution/potential-customer/consult/${id}`, method: 'put', data })
export const deleteConsult = (id) => request({ url: `/web/institution/potential-customer/consult/${id}`, method: 'delete' })
export const getConsultDetail = (id) => request({ url: `/web/institution/potential-customer/consult/${id}`, method: 'get' })
export const listReturnVisits = (consultId) => request({ url: `/web/institution/potential-customer/consult/${consultId}/return-visits`, method: 'get' })
export const createReturnVisit = (consultId, data) => request({ url: `/web/institution/potential-customer/consult/${consultId}/return-visit`, method: 'post', data })
export const updateReturnVisit = (id, data) => request({ url: `/web/institution/potential-customer/return-visit/${id}`, method: 'put', data })


// ===== 老人档案文件（res_elder_file 表）=====
export const listElderArchive = (elderlyId) =>
  request.get('/web/institution/elder-archive/list', { params: { elderlyId } })

export const uploadElderArchive = (file, elderlyId, docKey) => {
  const fd = new FormData()
  fd.append('file', file)
  fd.append('elderlyId', elderlyId)
  fd.append('docKey', docKey)
  // 必须清除实例默认的 application/json，否则浏览器不会加 multipart boundary，后端报 400
  return request.post('/web/institution/elder-archive/upload', fd, {
    headers: { 'Content-Type': undefined }
  })
}

// ==================== 预定登记 ====================
export const listBookings = (params) => request({ url: '/web/institution/booking/list', method: 'get', params })
export const getBookingDetail = (id) => request({ url: '/web/institution/booking/detail', method: 'get', params: { id } })
export const saveBooking = (data) => request({ url: '/web/institution/booking/save', method: 'post', data })
export const updateBooking = (data) => request({ url: '/web/institution/booking/update', method: 'post', data })
export const deleteBooking = (id) => request({ url: '/web/institution/booking/delete', method: 'post', params: { id } })
export const submitBooking = (id) => request({ url: '/web/institution/booking/submit', method: 'post', params: { id } })
export const cancelBooking = (id) => request({ url: '/web/institution/booking/cancel', method: 'post', params: { id } })

// ==================== 通用 CRUD（11 个新功能复用）====================
export const crudList = (prefix, params) => request({ url: `/web/institution/${prefix}/list`, method: 'get', params })
export const crudSave = (prefix, data) => request({ url: `/web/institution/${prefix}/save`, method: 'post', data })
export const crudUpdate = (prefix, data) => request({ url: `/web/institution/${prefix}/update`, method: 'post', data })
export const crudDelete = (prefix, id) => request({ url: `/web/institution/${prefix}/delete`, method: 'post', params: { id } })
export const crudApprove = (prefix, id, reviewer) => request({ url: `/web/institution/${prefix}/approve`, method: 'post', params: { id, reviewer } })
export const crudReject = (prefix, id, reviewer) => request({ url: `/web/institution/${prefix}/reject`, method: 'post', params: { id, reviewer } })

// 床位更换审批
export const listBedChangeApprovals = (params) => request({ url: '/web/institution/bed-change/list', method: 'get', params })
export const getBedChangeDetail = (id) => request({ url: '/web/institution/bed-change/' + id, method: 'get' })
export const approveBedChangeApi = (id) => request({ url: '/web/institution/bed-change/approve', method: 'post', params: { id } })
export const rejectBedChangeApi = (id) => request({ url: '/web/institution/bed-change/reject', method: 'post', params: { id } })

// 护理等级变更申请审批
export const listCareLevelChangeApprovals = (params) => request({ url: '/web/institution/care-level-change/list', method: 'get', params })
export const getCareLevelChangeDetail = (id) => request({ url: `/web/institution/care-level-change/${id}`, method: 'get' })
export const approveCareLevelChangeApi = (id) => request({ url: '/web/institution/care-level-change/approve', method: 'post', params: { id } })
export const rejectCareLevelChangeApi = (id) => request({ url: '/web/institution/care-level-change/reject', method: 'post', params: { id } })

// 出院管理
export const listDischarges = (params) => request({ url: '/web/institution/discharge/list', method: 'get', params })
export const getDischargeDetail = (id) => request({ url: '/web/institution/discharge/detail', method: 'get', params: { id } })
export const saveDischarge = (data) => request({ url: '/web/institution/discharge/save', method: 'post', data, headers: { 'Content-Type': undefined } })
export const updateDischarge = (data) => request({ url: '/web/institution/discharge/update', method: 'post', data, headers: { 'Content-Type': undefined } })
export const deleteDischarge = (id) => request({ url: '/web/institution/discharge/delete', method: 'post', params: { id } })
export const confirmDischarge = (id) => request({ url: '/web/institution/discharge/confirm', method: 'post', params: { id } })
export const cancelDischarge = (id) => request({ url: '/web/institution/discharge/cancel', method: 'post', params: { id } })

// ==================== 推荐人管理 ====================
export const listRecommenders = (params) => request({ url: '/web/institution/recommender/list', method: 'get', params })
export const saveRecommender = (data) => request({ url: '/web/institution/recommender', method: 'post', data })
export const updateRecommender = (id, data) => request({ url: `/web/institution/recommender/${id}`, method: 'put', data })
export const deleteRecommender = (id) => request({ url: `/web/institution/recommender/${id}`, method: 'delete' })

// ==================== 合作组织管理 ====================
export const listPartnerOrgs = (params) => request({ url: '/web/institution/partner-org/list', method: 'get', params })
export const savePartnerOrg = (data) => request({ url: '/web/institution/partner-org', method: 'post', data })
export const updatePartnerOrg = (id, data) => request({ url: `/web/institution/partner-org/${id}`, method: 'put', data })
export const deletePartnerOrg = (id) => request({ url: `/web/institution/partner-org/${id}`, method: 'delete' })
export const setPointsPerReferral = (data) => request({ url: '/web/institution/partner-org/points', method: 'put', data })
// 获取所有合作组织（用于下拉选择）
export const listAllPartnerOrgs = () => request({ url: '/web/institution/partner-org/list', method: 'get', params: { pageNum: 1, pageSize: 999 } })

// ==================== 投诉建议管理 ====================
export const listComplaintSuggestions = (params) => request({ url: '/web/institution/complaint-suggestion/list', method: 'get', params })
export const saveComplaintSuggestion = (data) => request({ url: '/web/institution/complaint-suggestion', method: 'post', data })
export const updateComplaintSuggestion = (id, data) => request({ url: `/web/institution/complaint-suggestion/${id}`, method: 'put', data })
export const deleteComplaintSuggestion = (id) => request({ url: `/web/institution/complaint-suggestion/${id}`, method: 'delete' })

// ==================== 行政查房管理 ====================
export const listAdminInspections = (params) => request({ url: '/web/institution/admin-inspection/list', method: 'get', params })
export const getAdminInspection = (id) => request({ url: `/web/institution/admin-inspection/${id}`, method: 'get' })
export const saveAdminInspection = (data) => request({ url: '/web/institution/admin-inspection/save', method: 'post', data })
export const updateAdminInspection = (data) => request({ url: '/web/institution/admin-inspection/update', method: 'put', data })
export const deleteAdminInspection = (id) => request({ url: `/web/institution/admin-inspection/${id}`, method: 'delete' })

// ==================== 催收管理 ====================
export const listCollections = (params) => request({ url: '/web/institution/collection/list', method: 'get', params })
export const getCollectionDetail = (id) => request({ url: `/web/institution/collection/${id}`, method: 'get' })
export const settleCollection = (data) => request({ url: '/web/institution/collection/settle', method: 'put', data })

// 入院费用核定管理
export const listAdmissionFees = (params) => request({ url: '/web/institution/admission-fee/list', method: 'get', params })
export const getAdmissionFeeDetail = (id) => request({ url: `/web/institution/admission-fee/${id}`, method: 'get' })
export const settleAdmissionFee = (data) => request({ url: '/web/institution/admission-fee/settle', method: 'put', data })

// 出院结算管理
export const listDischargeSettlements = (params) => request({ url: '/web/institution/discharge-settlement/list', method: 'get', params })
export const getDischargeSettlementDetail = (id) => request({ url: `/web/institution/discharge-settlement/${id}`, method: 'get' })
export const settleDischargeSettlement = (data) => request({ url: '/web/institution/discharge-settlement/settle', method: 'put', data })

// 薪资福利结算
export const listSalarySettlements = (params) => request({ url: '/web/institution/salary-settlement/list', method: 'get', params })
export const getSalarySettlementDetail = (id) => request({ url: `/web/institution/salary-settlement/${id}`, method: 'get' })
export const batchSettleSalary = (data) => request({ url: '/web/institution/salary-settlement/settle', method: 'put', data })

// 任务奖励设置
export const getTaskRewardConfig = () => request({ url: '/web/institution/task-reward-config/list', method: 'get' })
export const saveTaskRewardConfig = (data) => request({ url: '/web/institution/task-reward-config/save', method: 'post', data })
export const getPointsRate = () => request({ url: '/web/institution/points-rate/get', method: 'get' })
export const savePointsRate = (data) => request({ url: '/web/institution/points-rate/save', method: 'post', data })

// ==================== 人事管理 ====================
// 部门管理
export const getDepartmentTree = () => request({ url: '/web/institution/department/tree', method: 'get' })
export const saveDepartment = (data) => request({ url: '/web/institution/department', method: 'post', data })
export const deleteDepartment = (id) => request({ url: `/web/institution/department/${id}`, method: 'delete' })

// 岗位管理
export const listPositions = () => request({ url: '/web/institution/position/list', method: 'get' })
export const getPositionDetail = (id) => request({ url: `/web/institution/position/${id}`, method: 'get' })
export const savePosition = (data) => request({ url: '/web/institution/position', method: 'post', data })
export const deletePosition = (id) => request({ url: `/web/institution/position/${id}`, method: 'delete' })

// 员工管理
export const listEmployees = (params) => request({ url: '/web/institution/employee/list', method: 'get', params })
export const saveEmployee = (data) => request({ url: '/web/institution/employee', method: 'post', data })
export const toggleEmployeeStatus = (data) => request({ url: '/web/institution/employee/toggle-status', method: 'put', data })
export const deleteEmployee = (id) => request({ url: `/web/institution/employee/${id}`, method: 'delete' })
export const getEmployeeOptions = () => request({ url: '/web/institution/employee/options', method: 'get' })
