package com.minimall.dto;

import com.minimall.entity.User;
import com.minimall.util.MemberTier;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户信息响应（不包含密码）
 */
@Data
public class UserDto {

    private Long id;
    private String username;
    private String nickname;
    private String phone;
    private String address;
    private String role;
    private Integer memberLevel;
    private String memberLevelText;
    private BigDecimal memberDiscountRate;
    private BigDecimal totalSpent;
    private BigDecimal nextThreshold;
    private BigDecimal needAmount;
    private LocalDateTime createdAt;

    public static UserDto from(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setNickname(user.getNickname());
        dto.setPhone(user.getPhone());
        dto.setAddress(user.getAddress());
        dto.setRole(user.getRole());
        dto.setMemberLevel(user.getMemberLevel());
        dto.setMemberLevelText(MemberTier.levelText(user.getMemberLevel() == null ? 0 : user.getMemberLevel()));
        dto.setMemberDiscountRate(MemberTier.discountRate(user.getMemberLevel() == null ? 0 : user.getMemberLevel()));
        dto.setTotalSpent(user.getTotalSpent());
        dto.setNextThreshold(MemberTier.nextThreshold(user.getMemberLevel() == null ? 0 : user.getMemberLevel()));
        dto.setNeedAmount(MemberTier.needAmount(
                user.getMemberLevel() == null ? 0 : user.getMemberLevel(),
                user.getTotalSpent()));
        dto.setCreatedAt(user.getCreatedAt());
        return dto;
    }
}
