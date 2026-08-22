/**
 * 会员等级展示工具（纯函数，便于单元测试）
 */

/** 会员等级文案：0 普通会员 / 1-3 心悦1-3级 */
export function memberLevelText(level) {
  return { 1: '心悦1级', 2: '心悦2级', 3: '心悦3级' }[level] || '普通会员'
}

/** 折扣率文案：0.98 → “9.8折”，1 → “无折扣” */
export function discountText(rate) {
  if (!rate || rate >= 1) return '无折扣'
  return String(Math.round(rate * 100) / 10).replace(/\.0$/, '') + '折'
}

/** 会员标签文案（导航角标用） */
export function memberTagText(level) {
  return level > 0 ? memberLevelText(level) : '普通会员'
}

/** 计算会员折扣后的应付金额（四舍五入到分） */
export function calcDiscountedTotal(amount, rate) {
  return Math.round((amount || 0) * (rate || 1) * 100) / 100
}
