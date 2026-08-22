import http from './http'

/** 买家端分类列表 */
export const listCategories = () => http.get('/categories')
