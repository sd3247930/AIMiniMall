import http from './http'

/** 登录 */
export const login = (data) => http.post('/auth/login', data)

/** 注册 */
export const register = (data) => http.post('/auth/register', data)

/** 获取当前用户信息 */
export const getMe = () => http.get('/auth/me')
