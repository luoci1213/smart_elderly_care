// 采购申请 —— 状态与操作的单一数据源
// 所有页面统一引用本文件，避免状态文案/操作按钮在各处不一致

// 状态定义：label=显示名，tag=el-tag 颜色类型
export const PROCUREMENT_STATUS = {
  DRAFT:    { label: '待提交', tag: 'warning' },   // 草稿，可编辑/提交
  PENDING:  { label: '待收货', tag: 'primary' },   // 已提交，待供应商发货
  SHIPPED:  { label: '待收货', tag: 'primary' },   // 已发货，待机构收货验收
  RECEIVED: { label: '已收货', tag: 'success' }    // 已完成验收
}

// 每个状态对应的操作按钮（按展示顺序排列）
// type: el-button 的 type；mode: 跳转详情页的模式(view/receive/edit)
export const PROCUREMENT_ACTIONS = {
  DRAFT: [
    { key: 'edit',    label: '编辑',     type: 'primary' },
    { key: 'delete',  label: '删除',     type: 'danger' },
    { key: 'submit',  label: '提交',     type: 'primary' },
    { key: 'view',    label: '查看详情', type: 'primary', mode: 'view' }
  ],
  PENDING: [
    { key: 'withdraw', label: '撤回',     type: 'primary' },
    { key: 'ship',     label: '确认发货', type: 'primary' },
    { key: 'view',     label: '查看详情', type: 'primary', mode: 'view' }
  ],
  SHIPPED: [
    { key: 'receive', label: '收货验收', type: 'primary', mode: 'receive' },
    { key: 'view',    label: '查看详情', type: 'primary', mode: 'view' }
  ],
  RECEIVED: [
    { key: 'view', label: '查看详情', type: 'primary', mode: 'view' }
  ]
}

// 状态流转（用于理解/校验，不在代码中强制）
// DRAFT --提交--> PENDING --确认发货--> SHIPPED --收货验收--> RECEIVED
// PENDING --撤回--> DRAFT
