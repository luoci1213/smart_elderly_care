import { get, post } from '../utils/request'

// 行政查房列表
export function getInspectList(params) {
	return get('/web/institution/admin-inspection/list', params)
}

// 行政查房详情
export function getInspectDetail(id) {
	return get('/web/institution/admin-inspection/' + id)
}

// 新增行政查房
export function saveInspect(data) {
	return post('/web/institution/admin-inspection/save', data)
}

// 更新行政查房（POST 兼容）
export function updateInspect(id, data) {
	return post('/web/institution/admin-inspection/update?id=' + id, data)
}

// 删除行政查房
export function deleteInspect(id) {
	return post('/web/institution/admin-inspection/delete?id=' + id)
}
