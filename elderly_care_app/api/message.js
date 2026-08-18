import { get } from '../utils/request'
import { DEMO_RECEIVER_ID, DEMO_ALERT_RECEIVER_ID } from '../utils/config'

// 消息列表（caregiver 端）：按接收人 + 可选是否已读分页查询
export function getMessages(params = {}) {
  return get('/caregiver/messages', {
    pageNum: 1,
    pageSize: 100,
    ...params
  })
}

// 任务提醒：演示接收人 DEMO_RECEIVER_ID 的 TASK 类消息
export function getTaskReminders(params = {}) {
  return getMessages({ receiverId: DEMO_RECEIVER_ID, ...params })
}

// 告警消息：演示接收人 DEMO_ALERT_RECEIVER_ID 的消息（前端再筛选 WARNING）
export function getAlertMessages(params = {}) {
  return getMessages({ receiverId: DEMO_ALERT_RECEIVER_ID, ...params })
}

// 护工消息中心 - 各分类汇总（未读数+最新预览）
export function getCaregiverMessageSummary(params = {}) {
  return get('/web/institution/caregiver-messages/summary', params)
}

// 护工消息中心 - 洗衣通知列表
export function getLaundryMessages() {
  return get('/web/institution/caregiver-messages/laundry')
}

// 护工消息中心 - 交接通知列表
export function getHandoverMessages() {
  return get('/web/institution/caregiver-messages/handover')
}
