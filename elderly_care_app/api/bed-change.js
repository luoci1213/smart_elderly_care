import { get, post } from '../utils/request'

// 床位更换列表
export function getBedChangeList(params) {
	return get('/web/institution/bed-change/list', params)
}

// 床位更换详情
export function getBedChangeDetail(id) {
	return get('/web/institution/bed-change/' + id)
}

// 审批通过
export function approveBedChange(id) {
	return post('/web/institution/bed-change/approve?id=' + id)
}

// 审批拒绝
export function rejectBedChange(id) {
	return post('/web/institution/bed-change/reject?id=' + id)
}
