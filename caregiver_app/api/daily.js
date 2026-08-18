import { get, post } from '../utils/request'

// 日常记录列表
export function getDailyRecordList(params) {
	return get('/web/institution/daily-record/list', params)
}

// 日常记录详情
export function getDailyRecordDetail(id) {
	return get('/web/institution/daily-record/' + id)
}

// 新增日常记录
export function saveDailyRecord(data) {
	return post('/web/institution/daily-record/save', data, { headers: { 'Content-Type': undefined } })
}

// 删除日常记录
export function deleteDailyRecord(id) {
	return post('/web/institution/daily-record/delete?id=' + id)
}
