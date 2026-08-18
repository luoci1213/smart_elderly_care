import { get, post } from '../utils/request'

// 护理等级变更列表
export function getCareLevelList(params) {
	return get('/web/institution/care-level-change/list', params)
}

// 护理等级变更详情
export function getCareLevelDetail(id) {
	return get('/web/institution/care-level-change/' + id)
}

// 审批通过
export function approveCareLevel(id) {
	return post('/web/institution/care-level-change/approve?id=' + id)
}

// 审批拒绝
export function rejectCareLevel(id) {
	return post('/web/institution/care-level-change/reject?id=' + id)
}
