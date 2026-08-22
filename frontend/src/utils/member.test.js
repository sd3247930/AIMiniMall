import { test } from 'node:test'
import assert from 'node:assert/strict'
import { memberLevelText, discountText, memberTagText, calcDiscountedTotal } from './member.js'

// 用例：等级文案映射
test('会员等级文案映射', () => {
  assert.equal(memberLevelText(0), '普通会员')
  assert.equal(memberLevelText(1), '心悦1级')
  assert.equal(memberLevelText(2), '心悦2级')
  assert.equal(memberLevelText(3), '心悦3级')
})

// 用例：折扣率文案，0.9 应显示 9折 而非 9.0折
test('折扣率文案', () => {
  assert.equal(discountText(0.98), '9.8折')
  assert.equal(discountText(0.95), '9.5折')
  assert.equal(discountText(0.9), '9折')
  assert.equal(discountText(1), '无折扣')
})

// 用例：会员标签
test('会员标签文案', () => {
  assert.equal(memberTagText(2), '心悦2级')
  assert.equal(memberTagText(0), '普通会员')
})

// 用例：折扣后金额计算，四舍五入到分
test('折扣后金额计算', () => {
  assert.equal(calcDiscountedTotal(199, 0.98), 195.02)
  assert.equal(calcDiscountedTotal(100, 0.9), 90)
  assert.equal(calcDiscountedTotal(100, 1), 100)
  assert.equal(calcDiscountedTotal(0, 0.98), 0)
})
