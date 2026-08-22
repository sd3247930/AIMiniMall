package com.minimall.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 订单明细实体，对应 order_items 表
 * 冗余保存商品名称/价格快照，避免商品变动影响历史订单
 */
@Entity
@Table(name = "order_items")
@Getter
@Setter
@NoArgsConstructor
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 所属订单 */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    /** 商品 ID（快照，不建立外键） */
    @Column(name = "product_id")
    private Long productId;

    /** 下单时的商品名称 */
    @Column(name = "product_name", nullable = false, length = 100)
    private String productName;

    /** 下单时的商品图片 */
    @Column(name = "product_image", length = 255)
    private String productImage;

    /** 下单时的商品单价 */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    /** 购买数量 */
    @Column(nullable = false)
    private Integer quantity;

    /** 小计 = 单价 * 数量 */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;
}
