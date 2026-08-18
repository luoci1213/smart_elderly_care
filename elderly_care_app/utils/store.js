import { reactive } from 'vue'

// 从本地存储恢复消息查看时间（刷新/重启后不丢失）
let _saved = {}
try { _saved = uni.getStorageSync('msgLastViewMap') || {} } catch(e) {}

// 跨页面共享的轻量状态
export const appStore = reactive({
  selectedTask: null,
  // 当前登录用户信息（刷新后从本地存储恢复，避免 HMR/刷新丢失）
  currentUser: (function(){ try { return uni.getStorageSync('currentUser') || { name: '张明华', role: '机构管理员' } } catch(e){ return { name: '张明华', role: '机构管理员' } } })(),
  // 登录态：记录选中的端（institution/caregiver/family）、账号、是否已登录
  loginRole: (function(){ try { return uni.getStorageSync('loginRole') } catch(e){ return '' } })(),
  loginAccount: (function(){ try { return uni.getStorageSync('loginAccount') } catch(e){ return '' } })(),
  loggedIn: false,
  // 任务详情页待办勾选状态：{ [taskId]: boolean[] }，离开再回来能恢复
  todoCheckedMap: {},
  // 消息分类最后查看时间戳：{ approval/alert/task: Date.now() }
  // 点进某分类时记录时间，回到消息中心只显示该时间之后的新消息角标
  // 已持久化到 uni.setStorageSync，刷新不丢失
  msgLastViewMap: { ..._saved }
})

/**
 * 标记某消息分类为"已查看"，同时持久化到本地存储
 * @param {'approval'|'alert'|'task'} type
 */
export function markMsgRead(type) {
  if (!appStore.msgLastViewMap) appStore.msgLastViewMap = {}
  appStore.msgLastViewMap[type] = Date.now()
  try { uni.setStorageSync('msgLastViewMap', { ...appStore.msgLastViewMap }) } catch(e) {}
}
