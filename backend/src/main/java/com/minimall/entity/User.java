package com.minimall.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.minimall.util.MemberTier;

/**
 * 用户实体，对应 users 表
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 用户名（唯一） */
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /** 密码（BCrypt 加密存储） */
    @Column(nullable = false, length = 100)
    private String password;

    /** 昵称 */
    @Column(length = 50)
    private String nickname;

    /** 手机号 */
    @Column(length = 20)
    private String phone;

    /** 默认收货地址 */
    @Column(length = 255)
    private String address;

    /** 角色：USER 普通用户 / ADMIN 管理员 */
    @Column(nullable = false, length = 20)
    private String role = "USER";

    /** 会员等级：0 普通 / 1 心悦1 / 2 心悦2 / 3 心悦3 */
    @Column(name = "member_level", nullable = false)
    private Integer memberLevel = MemberTier.LEVEL_NORMAL;

    /** 累计消费金额（已支付订单合计，会员升级依据） */
    @Column(name = "total_spent", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalSpent = BigDecimal.ZERO;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** 插入前自动填充创建时间 */
    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
