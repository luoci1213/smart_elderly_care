import { get, post } from '../utils/request'

// 催收列表
export function getCollectionList(params) {
	return get('/web/institution/collection/list', params)
}

// 催收详情
export function getCollectionDetail(id) {
	return get('/web/institution/collection/' + id)
}

// 标记已缴费
export function settleCollection(data) {
	return post('/web/institution/collection/settle', data)
}
