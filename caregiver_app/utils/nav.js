import { appStore } from './store'

// 跳转到护工端工作台首页
export function goHome() {
  uni.reLaunch({ url: '/pages/workspace/workbench' })
}
