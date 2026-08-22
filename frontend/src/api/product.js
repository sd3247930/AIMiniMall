import http from './http'

/** 商品分页列表（支持 keyword / categoryId） */
export const listProducts = (params) => http.get('/products', { params })

/** 商品详情 */
export const getProduct = (id) => http.get(`/products/${id}`)
