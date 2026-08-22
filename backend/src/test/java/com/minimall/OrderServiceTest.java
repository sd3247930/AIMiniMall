package com.minimall;

import com.minimall.common.BusinessException;
import com.minimall.dto.OrderCreateRequest;
import com.minimall.entity.*;
import com.minimall.repository.CartItemRepository;
import com.minimall.repository.OrderRepository;
import com.minimall.repository.ProductRepository;
import com.minimall.repository.UserRepository;
import com.minimall.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 订单服务单元测试：下单折扣、库存扣减、支付累计消费、取消回补库存
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private CartItemRepository cartItemRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderService orderService;

    private User user;
    private Product product;
    private CartItem cartItem;
    private OrderCreateRequest request;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("test_user");
        user.setMemberLevel(0);
        user.setTotalSpent(BigDecimal.ZERO);

        product = new Product();
        product.setId(1L);
        product.setName("测试商品");
        product.setPrice(new BigDecimal("199.00"));
        product.setStock(120);
        product.setStatus(true);

        cartItem = new CartItem();
        cartItem.setId(1L);
        cartItem.setUser(user);
        cartItem.setProduct(product);
        cartItem.setQuantity(2);

        request = new OrderCreateRequest();
        request.setReceiverName("张三");
        request.setReceiverPhone("13800138000");
        request.setReceiverAddress("测试地址 1 号");
    }

    @Test
    // 用例：普通会员下单，原价=应付，折扣率 1.00，库存扣减，购物车清空
    void 普通会员下单无折扣() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartItemRepository.findByUserIdOrderByIdAsc(1L)).thenReturn(List.of(cartItem));

        orderService.create(1L, request);

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(captor.capture());
        Order saved = captor.getValue();
        assertEquals(new BigDecimal("398.00"), saved.getOriginalAmount());
        assertEquals(new BigDecimal("398.00"), saved.getTotalAmount());
        assertEquals(new BigDecimal("1.00"), saved.getDiscountRate());
        assertEquals(0, saved.getMemberLevel());
        assertEquals(118, product.getStock()); // 库存 120 - 2
        verify(cartItemRepository).deleteByUserId(1L);
    }

    @Test
    // 用例：心悦1级下单自动打 9.8 折，金额快照正确
    void 心悦1级下单打九八折() {
        user.setMemberLevel(1);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartItemRepository.findByUserIdOrderByIdAsc(1L)).thenReturn(List.of(cartItem));

        orderService.create(1L, request);

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(captor.capture());
        Order saved = captor.getValue();
        assertEquals(new BigDecimal("398.00"), saved.getOriginalAmount());
        assertEquals(new BigDecimal("390.04"), saved.getTotalAmount()); // 398 * 0.98
        assertEquals(new BigDecimal("0.98"), saved.getDiscountRate());
        assertEquals(1, saved.getMemberLevel());
    }

    @Test
    // 用例：购物车为空时下单抛业务异常
    void 空购物车下单被拒绝() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartItemRepository.findByUserIdOrderByIdAsc(1L)).thenReturn(List.of());

        assertThrows(BusinessException.class, () -> orderService.create(1L, request));
    }

    @Test
    // 用例：库存不足时下单抛业务异常且不扣库存
    void 库存不足下单被拒绝() {
        cartItem.setQuantity(200);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartItemRepository.findByUserIdOrderByIdAsc(1L)).thenReturn(List.of(cartItem));

        assertThrows(BusinessException.class, () -> orderService.create(1L, request));
        assertEquals(120, product.getStock());
    }

    @Test
    // 用例：支付成功后累计消费并即时升级（8000 元 → 心悦1级）
    void 支付后累计消费并升级() {
        Order order = new Order();
        order.setId(10L);
        order.setUser(user);
        order.setStatus("PENDING_PAYMENT");
        order.setTotalAmount(new BigDecimal("8000.00"));

        when(orderRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(order));

        orderService.pay(1L, 10L, "ALIPAY");

        assertEquals("PAID", order.getStatus());
        assertEquals("ALIPAY", order.getPayMethod());
        assertNotNull(order.getPaidAt());
        assertEquals(new BigDecimal("8000.00"), user.getTotalSpent());
        assertEquals(1, user.getMemberLevel());
    }

    @Test
    // 用例：取消待支付订单回补库存
    void 取消订单回补库存() {
        OrderItem item = new OrderItem();
        item.setId(1L);
        item.setProductId(1L);
        item.setQuantity(2);
        Order order = new Order();
        order.setId(10L);
        order.setUser(user);
        order.setStatus("PENDING_PAYMENT");
        order.setItems(List.of(item));

        when(orderRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(order));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        orderService.cancel(1L, 10L);

        assertEquals("CANCELLED", order.getStatus());
        assertEquals(122, product.getStock()); // 120 + 2
    }
}
