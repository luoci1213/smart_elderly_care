// 后端任务状态：0 待办 / 1 进行中 / 2 已完成
// 说明：演示库任务 deadline 均为历史日期（2026-02-02），不宜按绝对日期
// 判定「逾期」（否则所有未完成任务都会被误判为逾期，导致待办/进行中 tab 为空）。
// 因此按后端 status 字段分类，逾期以业务状态为准。
export function mapTaskStatus(status) {
  switch (status) {
    case 0:
      return { key: 'todo', text: '待办', cls: 'todo' }
    case 1:
      return { key: 'doing', text: '进行中', cls: 'doing' }
    case 2:
      return { key: 'done', text: '已完成', cls: 'done' }
    default:
      return { key: 'todo', text: '待办', cls: 'todo' }
  }
}
