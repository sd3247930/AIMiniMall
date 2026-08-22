package com.minimall.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

/**
 * 心悦会员等级规则（纯静态工具，便于单元测试）：
 * - 累计消费达到门槛即升级，升级后从下一笔订单开始享受折扣
 * - 心悦1级：累计消费 ≥ 8000 元 → 9.8 折
 * - 心悦2级：累计消费 ≥ 80000 元 → 9.5 折
 * - 心悦3级：累计消费 ≥ 800000 元 → 9 折
 */
public final class MemberTier {

    /** 普通会员 */
    public static final int LEVEL_NORMAL = 0;
    /** 心悦1级 */
    public static final int LEVEL_XINYUE_1 = 1;
    /** 心悦2级 */
    public static final int LEVEL_XINYUE_2 = 2;
    /** 心悦3级 */
    public static final int LEVEL_XINYUE_3 = 3;

    /** 各等级升级门槛（累计消费金额） */
    private static final Map<Integer, BigDecimal> THRESHOLDS = Map.of(
            LEVEL_XINYUE_1, new BigDecimal("8000"),
            LEVEL_XINYUE_2, new BigDecimal("80000"),
            LEVEL_XINYUE_3, new BigDecimal("800000"));

    /** 各等级折扣率（1.00 表示无折扣） */
    private static final Map<Integer, BigDecimal> DISCOUNTS = Map.of(
            LEVEL_NORMAL, new BigDecimal("1.00"),
            LEVEL_XINYUE_1, new BigDecimal("0.98"),
            LEVEL_XINYUE_2, new BigDecimal("0.95"),
            LEVEL_XINYUE_3, new BigDecimal("0.90"));

    private MemberTier() {
    }

    /** 根据累计消费金额计算会员等级 */
    public static int resolveLevel(BigDecimal totalSpent) {
        BigDecimal spent = totalSpent == null ? BigDecimal.ZERO : totalSpent;
        if (spent.compareTo(THRESHOLDS.get(LEVEL_XINYUE_3)) >= 0) {
            return LEVEL_XINYUE_3;
        }
        if (spent.compareTo(THRESHOLDS.get(LEVEL_XINYUE_2)) >= 0) {
            return LEVEL_XINYUE_2;
        }
        if (spent.compareTo(THRESHOLDS.get(LEVEL_XINYUE_1)) >= 0) {
            return LEVEL_XINYUE_1;
        }
        return LEVEL_NORMAL;
    }

    /** 某会员等级的折扣率 */
    public static BigDecimal discountRate(int level) {
        return DISCOUNTS.getOrDefault(level, BigDecimal.ONE);
    }

    /** 某会员等级的文案 */
    public static String levelText(int level) {
        return switch (level) {
            case LEVEL_XINYUE_1 -> "心悦1级";
            case LEVEL_XINYUE_2 -> "心悦2级";
            case LEVEL_XINYUE_3 -> "心悦3级";
            default -> "普通会员";
        };
    }

    /** 折扣率文案：0.98 → “9.8折”，1.00 → “无折扣” */
    public static String discountText(BigDecimal rate) {
        if (rate == null || rate.compareTo(BigDecimal.ONE) >= 0) {
            return "无折扣";
        }
        return rate.multiply(new BigDecimal("10")).setScale(1, RoundingMode.HALF_UP)
                .stripTrailingZeros().toPlainString() + "折";
    }

    /** 下一等级门槛；已达最高级返回 null */
    public static BigDecimal nextThreshold(int level) {
        if (level >= LEVEL_XINYUE_3) {
            return null;
        }
        return THRESHOLDS.get(level + 1);
    }

    /** 距离下一等级还差多少消费额；已达最高级返回 0 */
    public static BigDecimal needAmount(int level, BigDecimal totalSpent) {
        BigDecimal next = nextThreshold(level);
        if (next == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal spent = totalSpent == null ? BigDecimal.ZERO : totalSpent;
        return next.subtract(spent).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }

    /** 应用会员折扣：金额 × 折扣率，四舍五入保留 2 位小数 */
    public static BigDecimal applyDiscount(BigDecimal amount, int level) {
        BigDecimal base = amount == null ? BigDecimal.ZERO : amount;
        return base.multiply(discountRate(level)).setScale(2, RoundingMode.HALF_UP);
    }

    /** 全部等级（1~3）的规则列表，供前端会员页展示 */
    public static List<Integer> allLevels() {
        return List.of(LEVEL_XINYUE_1, LEVEL_XINYUE_2, LEVEL_XINYUE_3);
    }
}
