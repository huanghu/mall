import request from '@/utils/request'

/**
 * 订单回滚记录列表
 * @param params
 */
export function listOrderRollback(params: any) {
  return request({
    url: '/order/rollback/list',
    method: 'get',
    params
  })
}

/**
 * 获取订单回滚记录详情
 * @param id
 */
export function getOrderRollback(id: number) {
  return request({
    url: `/order/rollback/${id}`,
    method: 'get'
  })
}

/**
 * 创建订单回滚记录（手动触发）
 * @param data
 */
export function createOrderRollback(data: any) {
  return request({
    url: '/order/rollback/create',
    method: 'post',
    data
  })
}

/**
 * 重试订单回滚
 * @param recordIds
 */
export function retryOrderRollback(recordIds: number[]) {
  return request({
    url: '/order/rollback/retry',
    method: 'post',
    data: { recordIds }
  })
}

/**
 * 取消订单回滚
 * @param recordIds
 */
export function cancelOrderRollback(recordIds: number[]) {
  return request({
    url: '/order/rollback/cancel',
    method: 'post',
    data: { recordIds }
  })
}
