package com.minimall;

import com.minimall.common.BusinessException;
import com.minimall.dto.CartItemDto;
import com.minimall.entity.CartItem;
import com.minimall.entity.Product;
import com.minimall.entity.User;
import com.minimall.repository.CartItemRepository;
import com.minimall.repository.UserRepository;
import com.minimall.service.CartService;
import com.minimall.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 购物车服务单元测试：加入、累加、库存上限、归属校验
 */
@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartItemRepository cartItemRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ProductService productService;

    @InjectMocks
    private CartService cartService;

    private User user;
    private Product product;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);

        product = new Product();
        product.setId(1L);
        product.setName("测试商品");
        product.setPrice(new BigDecimal("100.00"));
        product.setStock(10);
        product.setStatus(true);
    }

    @Test
    // 用例：首次加入购物车，数量=传入数量
    void 首次加入购物车() {
        when(productService.findOrThrow(1L)).thenReturn(product);
        when(cartItemRepository.findByUserIdAndProductId(1L, 1L)).thenReturn(Optional.empty());

        CartItemDto dto = cartService.add(1L, 1L, 2);

        assertEquals(2, dto.getQuantity());
        assertEquals(new BigDecimal("200.00"), dto.getSubtotal());
        verify(cartItemRepository).save(any(CartItem.class));
    }

    @Test
    // 用例：已存在条目再次加入则累加数量
    void 重复加入累加数量() {
        CartItem existing = new CartItem();
        existing.setId(9L);
        existing.setUser(user);
        existing.setProduct(product);
        existing.setQuantity(3);

        when(productService.findOrThrow(1L)).thenReturn(product);
        when(cartItemRepository.findByUserIdAndProductId(1L, 1L)).thenReturn(Optional.of(existing));

        cartService.add(1L, 1L, 4);

        assertEquals(7, existing.getQuantity());
    }

    @Test
    // 用例：累加后超过库存上限抛异常
    void 超过库存上限被拒绝() {
        CartItem existing = new CartItem();
        existing.setUser(user);
        existing.setProduct(product);
        existing.setQuantity(8);

        when(productService.findOrThrow(1L)).thenReturn(product);
        when(cartItemRepository.findByUserIdAndProductId(1L, 1L)).thenReturn(Optional.of(existing));

        assertThrows(BusinessException.class, () -> cartService.add(1L, 1L, 5));
        assertEquals(8, existing.getQuantity());
    }

    @Test
    // 用例：下架商品不能加入购物车
    void 下架商品不能加入() {
        product.setStatus(false);
        when(productService.findOrThrow(1L)).thenReturn(product);

        assertThrows(BusinessException.class, () -> cartService.add(1L, 1L, 1));
    }

    @Test
    // 用例：修改数量超过库存上限抛异常
    void 修改数量超库存被拒绝() {
        CartItem owned = new CartItem();
        owned.setId(9L);
        owned.setUser(user);
        owned.setProduct(product);
        owned.setQuantity(2);

        when(cartItemRepository.findByIdAndUserId(9L, 1L)).thenReturn(Optional.of(owned));

        assertThrows(BusinessException.class, () -> cartService.updateQuantity(1L, 9L, 99));
    }

    @Test
    // 用例：操作不属于当前用户的购物车条目抛异常（防越权）
    void 他人购物车条目不可操作() {
        when(cartItemRepository.findByIdAndUserId(9L, 1L)).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> cartService.updateQuantity(1L, 9L, 2));
        assertThrows(BusinessException.class, () -> cartService.remove(1L, 9L));
    }

    @Test
    // 用例：修改数量成功并保存
    void 修改数量成功() {
        CartItem owned = new CartItem();
        owned.setId(9L);
        owned.setUser(user);
        owned.setProduct(product);
        owned.setQuantity(2);

        when(cartItemRepository.findByIdAndUserId(9L, 1L)).thenReturn(Optional.of(owned));

        CartItemDto dto = cartService.updateQuantity(1L, 9L, 5);

        assertEquals(5, dto.getQuantity());
        // 说明：真实环境中实体由 JPA 脏检查自动落库，无需显式 save
        verify(cartItemRepository).findByIdAndUserId(9L, 1L);
    }
}
