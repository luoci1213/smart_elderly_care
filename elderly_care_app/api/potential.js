import { get, post } from '../utils/request'

// 潜在客户列表
export function getPotentialList(params) {
	return get('/web/institution/potential-customer/list', params)
}

// 潜在客户详情
export function getPotentialDetail(id) {
	return get('/web/institution/potential-customer/' + id)
}

// 新增潜在客户
export function createPotential(data) {
	return post('/web/institution/potential-customer', data)
}

// 更新潜在客户（PUT /potential-customer/{id}）
export function updatePotential(id, data) {
	return post('/web/institution/potential-customer/update?id=' + id, data)
}

// 删除潜在客户
export function deletePotential(id) {
	return post('/web/institution/potential-customer/delete?id=' + id)
}
