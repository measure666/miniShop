// 后端返回 LocalDateTime，直接按服务器给出的本地时间展示。
export function formatTime(value) {
  return value ? value.replace('T', ' ').slice(0, 16) : '—'
}
