import request from '@/utils/request'

export const getOrgList = (params) => request({ url: '/web/operation/org/list', method: 'get', params })
