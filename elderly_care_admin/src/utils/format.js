// 全局时间格式化工具
// 将后端返回的 ISO 时间（如 2025-06-26T10:15:00）统一格式化为 "2025-06-26 10:15:00"

export function formatDateTime(v) {
  if (v === null || v === undefined || v === '') return ''
  return String(v).replace('T', ' ').slice(0, 19)
}

export default formatDateTime
