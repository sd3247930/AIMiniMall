package com.minimall.repository;

import com.minimall.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * 购物车数据访问层
 */
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    List<CartItem> findByUserIdOrderByIdAsc(Long userId);

    Optional<CartItem> findByUserIdAndProductId(Long userId, Long productId);

    Optional<CartItem> findByIdAndUserId(Long id, Long userId);

    /** 清空某用户购物车 */
    @Modifying
    @Query("delete from CartItem c where c.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);

    /** 删除某商品相关的购物车记录（删除商品前调用） */
    @Modifying
    @Query("delete from CartItem c where c.product.id = :productId")
    void deleteByProductId(@Param("productId") Long productId);
}
