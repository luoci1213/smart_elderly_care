import { post } from '../utils/request'

// 统一登录：机构端 / 护工端 / 家属端
// role: institution | caregiver | family
export function login(data) {
  return post('/auth/login', data)
}

// 修改密码
export function changePassword(data) {
  return post('/web/institution/change-password', data)
}
