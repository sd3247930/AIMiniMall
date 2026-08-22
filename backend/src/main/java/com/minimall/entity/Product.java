package com.minimall.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品实体，对应 products 表
 */
@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 所属分类 */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    /** 商品名称 */
    @Column(nullable = false, length = 100)
    private String name;

    /** 商品描述 */
    @Column(columnDefinition = "TEXT")
    private String description;

    /** 价格（元） */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    /** 库存 */
    @Column(nullable = false)
    private Integer stock = 0;

    /** 图片地址 */
    @Column(length = 255)
    private String image;

    /** 是否上架：true 上架 */
    @Column(nullable = false)
    private Boolean status = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
