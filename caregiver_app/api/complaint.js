import { get, post } from '../utils/request'

// 投诉建议列表
export function getComplaintList(params) {
	return get('/web/institution/complaint-suggestion/list', params)
}

// 新增投诉建议
export function createComplaint(data) {
	return post('/web/institution/complaint-suggestion', data)
}

// 更新状态（标记已处理，POST 兼容）
export function updateComplaint(id, data) {
	return post('/web/institution/complaint-suggestion/update?id=' + id, data)
}

// 删除投诉建议
export function deleteComplaint(id) {
	return post('/web/institution/complaint-suggestion/delete?id=' + id)
}
