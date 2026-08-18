import { appStore } from './store'

// 按登录角色跳转到机构端首页
export function goHome() {
  uni.reLaunch({ url: '/pages/index/index' })
}
