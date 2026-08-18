import App from './App'
import { goHome } from './utils/nav'

// #ifndef VUE3
import Vue from 'vue'
import './uni.promisify.adaptor'
Vue.config.productionTip = false
Vue.prototype.$goHome = goHome
App.mpType = 'app'
const app = new Vue({
  ...App
})
app.$mount()
// #endif

// #ifdef VUE3
import { createSSRApp } from 'vue'
export function createApp() {
  const app = createSSRApp(App)
  if (typeof uni !== 'undefined') uni.$goHome = goHome
  app.config.globalProperties.$goHome = goHome
  return {
    app
  }
}
// #endif
