import { reactive } from 'vue'

// 从本地存储恢复（刷新/重启后不丢失）
let _saved = {}
try { _saved = uni.getStorageSync('msgLastViewMap') || {} } catch(e) {}

export const appStore = reactive({
  currentUser: (function(){ try { return uni.getStorageSync('currentUser') || { name: '家属用户', role: '家属' } } catch(e){ return { name: '家属用户', role: '家属' } } })(),
  loginRole: (function(){ try { return uni.getStorageSync('loginRole') } catch(e){ return '' } })(),
  loginAccount: (function(){ try { return uni.getStorageSync('loginAccount') } catch(e){ return '' } })(),
  loggedIn: false,
  msgLastViewMap: { ..._saved }
})

export function markMsgRead(type) {
  if (!appStore.msgLastViewMap) appStore.msgLastViewMap = {}
  appStore.msgLastViewMap[type] = Date.now()
  try { uni.setStorageSync('msgLastViewMap', { ...appStore.msgLastViewMap }) } catch(e) {}
}
