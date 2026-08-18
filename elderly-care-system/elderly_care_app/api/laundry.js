import { get, post } from '../utils/request'

// 洗衣通知列表（支持 type/status 筛选）
export function getLaundryList(params = {}) {
  return get('/web/institution/laundry-missing/list', {
    pageNum: 1,
    pageSize: 50,
    ...params
  })
}

// 洗衣通知详情（编辑回填，复用 list 接口 + id 参数）
export function getLaundryDetail(id) {
  return get('/web/institution/laundry-missing/list', { detailId: id })
}

// 创建洗衣通知
export function createLaundry(data) {
  return post('/web/institution/laundry-missing', data)
}

// 更新洗衣通知
export function updateLaundry(id, data) {
  return post('/web/institution/laundry-missing/' + id, data)
}

// 发送洗衣通知（状态改为已发送）
export function sendLaundry(id) {
  return post('/web/institution/laundry-missing/' + id + '/send')
}

// 撤回洗衣通知
export function recallLaundry(id) {
  return post('/web/institution/laundry-missing/' + id + '/recall')
}

// 删除洗衣通知
export function deleteLaundry(id) {
  return post('/web/institution/laundry-missing/' + id + '/delete')
}
