package com.minimall.dto;

import com.minimall.util.MemberTier;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 会员等级规则响应（会员页展示）
 */
@Data
@AllArgsConstructor
public class MemberLevelDto {

    /** 等级：1 心悦1 / 2 心悦2 / 3 心悦3 */
    private Integer level;

    /** 等级文案 */
    private String levelText;

    /** 升级门槛（累计消费金额） */
    private BigDecimal threshold;

    /** 折扣率，如 0.98 */
    private BigDecimal discountRate;

    /** 折扣文案，如 9.8折 */
    private String discountText;

    /** 由等级构建规则 DTO */
    public static MemberLevelDto of(int level) {
        BigDecimal threshold = MemberTier.nextThreshold(level - 1);
        return new MemberLevelDto(
                level,
                MemberTier.levelText(level),
                threshold,
                MemberTier.discountRate(level),
                MemberTier.discountText(MemberTier.discountRate(level)));
    }
}
