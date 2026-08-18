import { get } from '../utils/request'

// 根据家属用户ID获取关联的老人信息（含床位、护理等级）
export function getFamilyElderly(userId) {
  return get('/web/institution/family-elderly', { userId })
}

// 获取健康档案（老人基本信息 + nrs_health_record）
export function getHealthArchive(elderlyId) {
  return get('/web/institution/health-archive', { elderlyId })
}

// 获取入院记录列表
export function getAdmissionRecords(elderlyId) {
  return get('/web/institution/admission-record/list', { elderlyId })
}

// 获取出院记录列表
export function getDischargeRecords(elderlyId) {
  return get('/web/institution/discharge-record/list', { elderlyId })
}

// 获取体检报告列表
export function getExaminationReports(elderlyId, pageNum = 1, pageSize = 50) {
  return get('/web/institution/examination-report/list', { elderlyId, pageNum, pageSize })
}
