import http from './http'

/** 会员等级规则列表（公开） */
export const getMemberLevels = () => http.get('/member/levels')

/** 我的会员信息 */
export const getMyMember = () => http.get('/member/me')
