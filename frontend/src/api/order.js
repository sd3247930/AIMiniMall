import http from './http'

export const createOrder = (data) => http.post('/orders', data)
export const getOrders = () => http.get('/orders')
export const getOrder = (id) => http.get(`/orders/${id}`)
export const payOrder = (id, payMethod) => http.post(`/orders/${id}/pay`, { payMethod })
export const cancelOrder = (id) => http.post(`/orders/${id}/cancel`)
