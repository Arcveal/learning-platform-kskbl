import api from './index'

/** 创建订单 */
export function createOrder(productId) {
  return api.post('/orders', null, { params: { productId } })
}

/** 支付 */
export function payOrder(id) {
  return api.put(`/orders/${id}/pay`)
}

/** 发货 */
export function shipOrder(id) {
  return api.put(`/orders/${id}/ship`)
}

/** 确认收货 */
export function completeOrder(id) {
  return api.put(`/orders/${id}/complete`)
}

/** 取消订单 */
export function cancelOrder(id) {
  return api.put(`/orders/${id}/cancel`)
}

/** 订单详情 */
export function getOrder(id) {
  return api.get(`/orders/${id}`)
}

/** 我买的 */
export function getBuyOrders(params) {
  return api.get('/orders/buy', { params })
}

/** 我卖的 */
export function getSellOrders(params) {
  return api.get('/orders/sell', { params })
}
