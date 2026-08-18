import { BASE_URL } from './config'

// 拼接 GET 查询参数（忽略 undefined / null / 空字符串）
function buildQuery(params) {
  if (!params) return ''
  const parts = []
  Object.keys(params).forEach(k => {
    const v = params[k]
    if (v !== undefined && v !== null && v !== '') {
      parts.push(encodeURIComponent(k) + '=' + encodeURIComponent(v))
    }
  })
  return parts.length ? '?' + parts.join('&') : ''
}

// 将对象序列化为 form-urlencoded 字符串
function buildFormData(params) {
  if (!params) return ''
  const parts = []
  Object.keys(params).forEach(k => {
    const v = params[k]
    if (v !== undefined && v !== null && v !== '') {
      parts.push(encodeURIComponent(k) + '=' + encodeURIComponent(v))
    }
  })
  return parts.join('&')
}

// uni.request 统一封装：成功且后端 code===200 时 resolve(data)，否则 reject 并 toast 提示
export function request({ url, method = 'GET', data, header }) {
  // 判断是否需要 form-urlencoded 序列化
  const contentType = (header && header['Content-Type']) || ''
  const isFormUrlEncoded = contentType.indexOf('form') !== -1
  const finalData = (method !== 'GET' && isFormUrlEncoded && data)
    ? buildFormData(data)
    : (method === 'GET' ? undefined : data)

  return new Promise((resolve, reject) => {
    uni.request({
      url: BASE_URL + url + (method === 'GET' && data ? buildQuery(data) : ''),
      method,
      data: finalData,
      header: header || { 'Content-Type': 'application/json' },
      success: (res) => {
        const body = res.data
        if (res.statusCode === 200 && body && body.code === 200) {
          resolve(body.data)
        } else {
          const msg = (body && (body.message || body.msg)) || ('请求失败 (' + res.statusCode + ')')
          uni.showToast({ title: msg, icon: 'none' })
          reject(body || { message: msg })
        }
      },
      fail: (err) => {
        uni.showToast({ title: '网络异常，请确认后端已启动', icon: 'none' })
        reject(err)
      }
    })
  })
}

export function get(url, params) {
  return request({ url, method: 'GET', data: params })
}

export function post(url, data) {
  return request({ url, method: 'POST', data })
}
