// 日期格式化：后端返回形如 2026-02-02T16:00:00 或 2026-06-28
export function formatDateTime(v) {
  if (!v) return ''
  const s = String(v).replace('T', ' ')
  return s.slice(0, 16)
}

export function formatDate(v) {
  if (!v) return ''
  return String(v).slice(0, 10)
}
