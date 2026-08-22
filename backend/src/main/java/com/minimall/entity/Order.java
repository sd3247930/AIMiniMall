package com.minimall.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单实体，对应 orders 表
 * 状态流转：PENDING_PAYMENT(待支付) -> PAID(已支付) -> SHIPPED(已发货) -> COMPLETED(已完成)
 *          PENDING_PAYMENT/PAID -> CANCELLED(已取消)
 */
@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 订单号（唯一） */
    @Column(name = "order_no", nullable = false, unique = true, length = 32)
    private String orderNo;

    /** 下单用户 */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** 订单总金额 */
    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    /** 订单原价合计（会员折扣前） */
    @Column(name = "original_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal originalAmount = BigDecimal.ZERO;

    /** 下单时会员折扣率（1.00 = 无折扣），订单快照 */
    @Column(name = "discount_rate", nullable = false, precision = 4, scale = 2)
    private BigDecimal discountRate = BigDecimal.ONE;

    /** 下单时会员等级快照 */
    @Column(name = "member_level", nullable = false)
    private Integer memberLevel = 0;

    /** 订单状态（英文常量，见类注释） */
    @Column(nullable = false, length = 20)
    private String status;

    /** 收货人姓名 */
    @Column(name = "receiver_name", length = 50)
    private String receiverName;

    /** 收货人电话 */
    @Column(name = "receiver_phone", length = 20)
    private String receiverPhone;

    /** 收货地址 */
    @Column(name = "receiver_address", length = 255)
    private String receiverAddress;

    /** 支付方式：ALIPAY/WECHAT/CARD/BALANCE */
    @Column(name = "pay_method", length = 20)
    private String payMethod;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** 支付时间 */
    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    /** 订单明细 */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    /** 订单状态中文文案 */
    public String getStatusText() {
        return switch (status == null ? "" : status) {
            case "PENDING_PAYMENT" -> "待支付";
            case "PAID" -> "已支付";
            case "SHIPPED" -> "已发货";
            case "COMPLETED" -> "已完成";
            case "CANCELLED" -> "已取消";
            default -> status;
        };
    }

    /** 支付方式中文文案 */
    public String getPayMethodText() {
        return switch (payMethod == null ? "" : payMethod) {
            case "ALIPAY" -> "支付宝";
            case "WECHAT" -> "微信支付";
            case "CARD" -> "银行卡";
            case "BALANCE" -> "余额支付";
            default -> payMethod == null ? "未支付" : payMethod;
        };
    }
}
