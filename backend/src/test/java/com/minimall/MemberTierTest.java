package com.minimall;

import com.minimall.util.MemberTier;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * 心悦会员等级规则单元测试：升级门槛、折扣率、金额计算
 */
class MemberTierTest {

    @Test
    // 用例：累计消费 0 元 → 普通会员（等级 0）
    void 零消费为普通会员() {
        assertEquals(MemberTier.LEVEL_NORMAL, MemberTier.resolveLevel(BigDecimal.ZERO));
    }

    @Test
    // 用例：累计消费未达 8000 → 普通会员（边界值 7999.99）
    void 未达门槛为普通会员() {
        assertEquals(MemberTier.LEVEL_NORMAL, MemberTier.resolveLevel(new BigDecimal("7999.99")));
    }

    @Test
    // 用例：累计消费恰好 8000 → 心悦1级（边界值）
    void 消费八千升心悦1() {
        assertEquals(MemberTier.LEVEL_XINYUE_1, MemberTier.resolveLevel(new BigDecimal("8000")));
    }

    @Test
    // 用例：累计消费 79999.99 → 心悦1级；80000 → 心悦2级（边界值）
    void 消费八万升心悦2() {
        assertEquals(MemberTier.LEVEL_XINYUE_1, MemberTier.resolveLevel(new BigDecimal("79999.99")));
        assertEquals(MemberTier.LEVEL_XINYUE_2, MemberTier.resolveLevel(new BigDecimal("80000")));
    }

    @Test
    // 用例：累计消费 800000 → 心悦3级（最高等级）
    void 消费八十万升心悦3() {
        assertEquals(MemberTier.LEVEL_XINYUE_3, MemberTier.resolveLevel(new BigDecimal("800000")));
        assertEquals(MemberTier.LEVEL_XINYUE_3, MemberTier.resolveLevel(new BigDecimal("99999999")));
    }

    @Test
    // 用例：各等级折扣率 1.00 / 0.98 / 0.95 / 0.90
    void 各等级折扣率正确() {
        assertEquals(new BigDecimal("1.00"), MemberTier.discountRate(0));
        assertEquals(new BigDecimal("0.98"), MemberTier.discountRate(1));
        assertEquals(new BigDecimal("0.95"), MemberTier.discountRate(2));
        assertEquals(new BigDecimal("0.90"), MemberTier.discountRate(3));
    }

    @Test
    // 用例：折扣计算 199 元 × 9.8 折 = 195.02，四舍五入保留 2 位
    void 折扣金额计算正确() {
        assertEquals(new BigDecimal("195.02"), MemberTier.applyDiscount(new BigDecimal("199"), 1));
        assertEquals(new BigDecimal("90.00"), MemberTier.applyDiscount(new BigDecimal("100"), 3));
        assertEquals(new BigDecimal("100.00"), MemberTier.applyDiscount(new BigDecimal("100"), 0));
    }

    @Test
    // 用例：下一等级门槛与所需金额
    void 下一等级门槛正确() {
        assertEquals(new BigDecimal("8000"), MemberTier.nextThreshold(0));
        assertEquals(new BigDecimal("80000"), MemberTier.nextThreshold(1));
        assertEquals(new BigDecimal("800000"), MemberTier.nextThreshold(2));
        assertNull(MemberTier.nextThreshold(3));
        assertEquals(new BigDecimal("200.00"), MemberTier.needAmount(0, new BigDecimal("7800")));
    }

    @Test
    // 用例：等级文案与折扣文案
    void 文案正确() {
        assertEquals("普通会员", MemberTier.levelText(0));
        assertEquals("心悦1级", MemberTier.levelText(1));
        assertEquals("9.8折", MemberTier.discountText(new BigDecimal("0.98")));
        assertEquals("9折", MemberTier.discountText(new BigDecimal("0.90")));
        assertEquals("无折扣", MemberTier.discountText(new BigDecimal("1.00")));
    }
}
