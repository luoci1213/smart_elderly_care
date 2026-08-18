import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { dictMap } from '@/utils/dict'

const request = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

request.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers.Authorization = `Bearer ${userStore.token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 枚举字段名 → 字典名
const FIELD_DICT_MAP = {
  status: 'careTaskStatus',
  task_status: 'careTaskStatus',
  taskStatus: 'careTaskStatus',
  approvalStatus: 'approvalStatus',
  approval_status: 'approvalStatus',
  outingStatus: 'outingStatus',
  outing_status: 'outingStatus',
  medicationStatus: 'medicationStatus',
  medication_status: 'medicationStatus',
  procurementStatus: 'procurementStatus',
  procurement_status: 'procurementStatus',
  bedStatus: 'bedStatus',
  bed_status: 'bedStatus',
  transactionType: 'transactionTypeInst',
  transaction_type: 'transactionTypeInst',
  paymentMethod: 'paymentMethod',
  payment_method: 'paymentMethod',
  bedType: 'bedType',
  bed_type: 'bedType',
  gender: 'gender',
  userType: 'userType',
  user_type: 'userType',
  checkInType: 'checkInType',
  check_in_type: 'checkInType',
  taskType: 'careTaskType',
  task_type: 'careTaskType',
  recordType: 'vitalSignType',
  record_type: 'vitalSignType',
  mealType: 'mealType',
  meal_type: 'mealType',
  approvalType: 'approvalType',
  approval_type: 'approvalType',
  orgType: 'orgType',
  org_type: 'orgType',
  msgType: 'noticeType',
  msg_type: 'noticeType',
  roundType: 'wardRoundType',
  round_type: 'wardRoundType',
  dictType: 'dictType',
  dict_type: 'dictType',
  dictCode: 'dictCode',
  dict_code: 'dictCode',
  priority: 'taskPriority',
  careLevel: 'dictCode',
  care_level: 'dictCode',
  relationship: 'relationship',
  relation: 'relationship'
}

// 通用状态字段通用字典（status 默认用通用状态映射）
const COMMON_STATUS_DICT = 'careTaskStatus'

const translateValue = (key, value, url) => {
  if (typeof value !== 'string' && typeof value !== 'number') return value
  // 采购/预定/入院/出院/护理等级变更/投诉建议/催收管理模块的 status 字段由前端组件自行映射，豁免全局 careTaskStatus 翻译
  if (url && (url.includes('/procurement') || url.includes('/booking') || url.includes('/admission') || url.includes('/discharge') || url.includes('/care-level-change') || url.includes('/complaint-suggestion') || url.includes('/collection') || url.includes('/salary') || url.includes('/employee') || url.includes('/department') || url.includes('/position') || url.includes('/outing') || url.includes('/bed-change')) && key === 'status') return value
  let dictName = FIELD_DICT_MAP[key]
  if (!dictName && /status$/i.test(key)) dictName = COMMON_STATUS_DICT
  if (!dictName) return value
  const dict = dictMap[dictName]
  if (!dict) return value
  return Object.prototype.hasOwnProperty.call(dict, value) ? dict[value] : value
}

// 判断是否为图表数据 {name: 'xxx', value: N} 结构
const isChartLike = (item) =>
  item && typeof item === 'object' && !Array.isArray(item) &&
  ('name' in item) && ('value' in item)

// 图表数据：按值全局搜索字典翻译（仅用于 {name,value} 结构）
const translateChartItem = (item) => {
  const newItem = { ...item }
  for (const k in item) {
    if (typeof item[k] === 'string') {
      for (const dn in dictMap) {
        const dict = dictMap[dn]
        if (Object.prototype.hasOwnProperty.call(dict, item[k])) {
          newItem[k] = dict[item[k]]
          break
        }
      }
    }
  }
  return newItem
}

const translateEnums = (data, url) => {
  if (data === null || data === undefined) return data
  if (Array.isArray(data)) {
    return data.map(item => {
      if (isChartLike(item)) return translateChartItem(item)
      return translateEnums(item, url)
    })
  }
  if (typeof data !== 'object') return data

  const result = {}
  for (const key in data) {
    if (!Object.prototype.hasOwnProperty.call(data, key)) continue
    const value = data[key]
    if (value === null || value === undefined) {
      result[key] = value
      continue
    }
    if (typeof value === 'string' || typeof value === 'number') {
      // 普通字段：只翻译明确映射或 status 结尾的字段，不全局搜索字典
      result[key] = translateValue(key, value, url)
    } else if (Array.isArray(value)) {
      result[key] = value.map(item => {
        if (isChartLike(item)) return translateChartItem(item)
        return translateEnums(item, url)
      })
    } else if (typeof value === 'object') {
      result[key] = translateEnums(value, url)
    } else {
      result[key] = value
    }
  }
  return result
}

request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== 200 && res.code !== undefined) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    // 全局翻译：只翻译明确映射的枚举字段或图表数据，避免误翻普通业务字段
    if (res.data !== undefined) {
      res.data = translateEnums(res.data, response.config?.url)
    }
    return res
  },
  (error) => {
    const msg = error.response?.data?.message || error.message || '网络错误'
    ElMessage.error(msg)
    return Promise.reject(error)
  }
)

export default request