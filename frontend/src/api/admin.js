import http from './http'

/** 商品管理 */
export const adminProducts = (params) => http.get('/admin/products', { params })
export const createProduct = (data) => http.post('/admin/products', data)
export const updateProduct = (id, data) => http.put(`/admin/products/${id}`, data)
export const deleteProduct = (id) => http.delete(`/admin/products/${id}`)
export const updateProductStatus = (id, status) => http.put(`/admin/products/${id}/status`, { status })

/** 分类管理 */
export const adminCategories = () => http.get('/admin/categories')
export const createCategory = (data) => http.post('/admin/categories', data)
export const updateCategory = (id, data) => http.put(`/admin/categories/${id}`, data)
export const deleteCategory = (id) => http.delete(`/admin/categories/${id}`)

/** 订单管理 */
export const adminOrders = (params) => http.get('/admin/orders', { params })
export const updateOrderStatus = (id, status) => http.put(`/admin/orders/${id}/status`, { status })

/** 控制台统计 */
export const getDashboard = () => http.get('/admin/dashboard')
