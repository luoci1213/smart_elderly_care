import { get, post } from '../utils/request'

// 外出申请列表
export function getOutingList(params) {
	return get('/web/institution/outing/list', params)
}

// 外出申请详情
export function getOutingDetail(id) {
	return get('/web/institution/outing/' + id)
}

// 审批通过
export function approveOuting(id) {
	return post('/web/institution/outing/approve', null, { params: { id } })
}

// 审批拒绝
export function rejectOuting(id) {
	return post('/web/institution/outing/reject', null, { params: { id } })
}
