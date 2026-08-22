package com.minimall;

import com.minimall.entity.Order;
import com.minimall.entity.User;
import com.minimall.repository.OrderRepository;
import com.minimall.repository.OrderSpecs;
import com.minimall.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 订单搜索条件单元测试（@DataJpaTest + H2 内存库）
 */
@DataJpaTest
@ActiveProfiles("test")
class OrderSpecsTest {

    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private UserRepository userRepository;

    @Test
    // 用例：按订单号模糊搜索只返回匹配订单
    void 按订单号模糊搜索() {
        User user = newUser("search_user");
        orderRepository.save(order("202608220001", "PAID", user));
        orderRepository.save(order("202608220002", "PENDING_PAYMENT", user));

        var page = orderRepository.findAll(OrderSpecs.build(null, "0001"), PageRequest.of(0, 10));

        assertEquals(1, page.getTotalElements());
        assertEquals("202608220001", page.getContent().get(0).getOrderNo());
    }

    @Test
    // 用例：状态 + 订单号组合过滤
    void 状态与订单号组合过滤() {
        User user = newUser("search_user2");
        orderRepository.save(order("202608220003", "PAID", user));
        orderRepository.save(order("202608220004", "PENDING_PAYMENT", user));

        var page = orderRepository.findAll(OrderSpecs.build("PAID", "0003"), PageRequest.of(0, 10));

        assertEquals(1, page.getTotalElements());
    }

    @Test
    // 用例：条件为空时返回全部订单
    void 空条件返回全部() {
        User user = newUser("search_user3");
        orderRepository.save(order("202608220005", "PAID", user));
        orderRepository.save(order("202608220006", "PENDING_PAYMENT", user));

        var page = orderRepository.findAll(OrderSpecs.build(null, null), PageRequest.of(0, 10));

        assertEquals(2, page.getTotalElements());
    }

    private User newUser(String username) {
        User user = new User();
        user.setUsername(username);
        user.setPassword("x");
        user.setRole("USER");
        return userRepository.save(user);
    }

    private Order order(String orderNo, String status, User user) {
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setStatus(status);
        order.setUser(user);
        order.setTotalAmount(BigDecimal.ONE);
        return order;
    }
}
