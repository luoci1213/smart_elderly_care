import { get } from '../utils/request'

// 用药计划 - 按护工分组列表
export function getMedicationCaregiverList() {
  return get('/web/institution/medication-plan/caregiver-list')
}

// 用药计划 - 某护工所管老人药品明细
export function getMedicationCaregiverElderly(caregiverName) {
  return get('/web/institution/medication-plan/caregiver-elderly', { caregiverName })
}
