import { get, post } from '../utils/request'

// 评估列表
export function getAssessmentList(params) {
	return get('/web/institution/assessment/list', params)
}

// 评估详情
export function getAssessmentDetail(elderlyId) {
	return get('/web/institution/assessment/detail', { elderlyId })
}

// 保存护理等级
export function saveAssessmentLevel(data) {
	return post('/web/institution/assessment/save-level', data)
}
