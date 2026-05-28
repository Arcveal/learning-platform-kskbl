import api from './index'

/** 商品列表 */
export function getProducts(params) {
  return api.get('/products', { params })
}

/** 商品详情 */
export function getProduct(id) {
  return api.get(`/products/${id}`)
}

/** 发布商品 */
export function publishProduct(data) {
  return api.post('/products', data)
}

/** 编辑商品 */
export function updateProduct(id, data) {
  return api.put(`/products/${id}`, data)
}

/** 删除商品 */
export function deleteProduct(id) {
  return api.delete(`/products/${id}`)
}

/** 下架商品 */
export function offShelf(id) {
  return api.put(`/products/${id}/off-shelf`)
}

/** 上架商品 */
export function onShelf(id) {
  return api.put(`/products/${id}/on-shelf`)
}

/** 我发布的商品 */
export function getMyProducts(params) {
  return api.get('/products/my', { params })
}
