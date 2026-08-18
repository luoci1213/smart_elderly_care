// APP 全局配置
// 后端基址：开发阶段后端与 APP 运行在同一台机器，使用 localhost。
// 若用真机 / 模拟器调试，请把 BASE_URL 改为开发机的局域网 IP（如 http://192.168.x.x:8080/api）
export const BASE_URL = 'http://localhost:8080/api'

// 演示机构：阳光养老集团（orgId=1）。任务看板数据归属此机构。
export const ORG_ID = 1

// 演示库中审批数据落在分院 orgId=2，单独指定以取到真实审批数据。
// （seed 数据将不同业务分散到不同机构，这里按实际有数据的机构取数）
export const APPROVAL_ORG_ID = 2

// 消息中心演示接收人：sys_message 表中带有 receiverId 的账号
export const DEMO_RECEIVER_ID = 8        // 任务提醒（TASK 类消息）
export const DEMO_ALERT_RECEIVER_ID = 5  // 告警消息（WARNING 类消息）
