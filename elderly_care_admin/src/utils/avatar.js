// 根据姓名确定性地生成 randomuser 占位头像，避免每个页面重复实现。
// gender 可显式传入 'men' | 'women'，不传则按姓名首字符奇偶推断。
export function getAvatar(name, gender) {
  if (!name) return ''
  const code = name.charCodeAt(0) || 65
  const g = gender || (code % 2 === 0 ? 'men' : 'women')
  const num = (code % 70) + 1
  return `https://randomuser.me/api/portraits/${g}/${num}.jpg`
}
