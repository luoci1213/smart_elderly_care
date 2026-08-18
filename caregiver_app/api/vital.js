import { get, post } from '../utils/request'

// 护士测量联合列表
export function getVitalList(params) {
  return get('/web/institution/nurse-measure/list', params)
}

// 血压测量保存
export function saveBloodPressure(data) {
  return post('/web/institution/nurse-measure/blood-pressure', data)
}

// 血糖测量保存
export function saveBloodSugar(data) {
  return post('/web/institution/nurse-measure/blood-sugar', data)
}

// 体温测量保存
export function saveBodyTemperature(data) {
  return post('/web/institution/nurse-measure/body-temperature', data)
}
