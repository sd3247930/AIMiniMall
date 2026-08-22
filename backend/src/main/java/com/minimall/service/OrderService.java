package com.minimall.service;

import com.minimall.common.BusinessException;
import com.minimall.dto.OrderCreateRequest;
import com.minimall.dto.OrderDto;
import com.minimall.entity.*;
import com.minimall.repository.CartItemRepository;
import com.minimall.repository.OrderRepository;
import com.minimall.repository.ProductRepository;
import com.minimall.repository.UserRepository;
import com.minimall.util.MemberTier;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 订单服务：下单、支付、取消、管理端状态流转
 */
@Service
@RequiredArgsConstructor
public class OrderService {

    private static final String PENDING = "PENDING_PAYMENT";
    private static final String PAID = "PAID";

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    /** 从购物车创建订单：快照商品信息、扣减库存、清空购物车 */
    @Transactional
    public OrderDto create(Long userId, OrderCreateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "用户不存在"));
        List<CartItem> cartItems = cartItemRepository.findByUserIdOrderByIdAsc(userId);
        if (cartItems.isEmpty()) {
            throw new BusinessException("购物车为空，无法下单");
        }

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUser(user);
        order.setStatus(PENDING);
        order.setReceiverName(request.getReceiverName());
        order.setReceiverPhone(request.getReceiverPhone());
        order.setReceiverAddress(request.getReceiverAddress());

        // 会员折扣：按下单时用户当前等级计算（升级后从下一笔订单生效）
        int memberLevel = user.getMemberLevel() == null ? 0 : user.getMemberLevel();
        BigDecimal discountRate = MemberTier.discountRate(memberLevel);
        order.setMemberLevel(memberLevel);
        order.setDiscountRate(discountRate);

        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();
            if (!product.getStatus()) {
                throw new BusinessException("商品「" + product.getName() + "」已下架，请从购物车移除");
            }
            if (product.getStock() < cartItem.getQuantity()) {
                throw new BusinessException("商品「" + product.getName() + "」库存不足");
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProductId(product.getId());
            orderItem.setProductName(product.getName());
            orderItem.setProductImage(product.getImage());
            orderItem.setPrice(product.getPrice());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setSubtotal(product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
            orderItems.add(orderItem);
            total = total.add(orderItem.getSubtotal());

            // 扣减库存
            product.setStock(product.getStock() - cartItem.getQuantity());
        }

        order.setOriginalAmount(total);
        order.setTotalAmount(MemberTier.applyDiscount(total, memberLevel));
        order.setItems(orderItems);
        orderRepository.save(order);
        cartItemRepository.deleteByUserId(userId);
        return OrderDto.from(order);
    }

    /** 我的订单列表 */
    @Transactional(readOnly = true)
    public List<OrderDto> listByUser(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(OrderDto::from)
                .toList();
    }

    /** 订单详情（仅限本人） */
    @Transactional(readOnly = true)
    public OrderDto getByUser(Long userId, Long orderId) {
        return OrderDto.from(getOrderForUser(userId, orderId));
    }

    /** 模拟支付 */
    @Transactional
    public OrderDto pay(Long userId, Long orderId, String payMethod) {
        Order order = getOrderForUser(userId, orderId);
        if (!PENDING.equals(order.getStatus())) {
            throw new BusinessException("当前订单状态不可支付");
        }
        order.setStatus(PAID);
        order.setPayMethod(payMethod);
        order.setPaidAt(LocalDateTime.now());
        // 支付成功：累计消费并即时刷新会员等级（下一笔订单享受新折扣）
        User user = order.getUser();
        BigDecimal spent = user.getTotalSpent() == null ? BigDecimal.ZERO : user.getTotalSpent();
        user.setTotalSpent(spent.add(order.getTotalAmount()));
        user.setMemberLevel(MemberTier.resolveLevel(user.getTotalSpent()));
        return OrderDto.from(order);
    }

    /** 取消订单（仅待支付可取消，取消后回补库存） */
    @Transactional
    public OrderDto cancel(Long userId, Long orderId) {
        Order order = getOrderForUser(userId, orderId);
        if (!PENDING.equals(order.getStatus())) {
            throw new BusinessException("仅待支付订单可以取消");
        }
        order.setStatus("CANCELLED");
        restoreStock(order);
        return OrderDto.from(order);
    }

    /** 管理端：分页查询全部订单，可按状态过滤 */
    @Transactional(readOnly = true)
    public Page<OrderDto> adminPage(String status, int page, int size) {
        Specification<Order> spec = (root, query, criteriaBuilder) -> {
            if (status == null || status.isBlank()) {
                return null;
            }
            Predicate predicate = criteriaBuilder.equal(root.get("status"), status);
            return predicate;
        };
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        return orderRepository.findAll(spec, pageable).map(OrderDto::from);
    }

    /** 管理端：修改订单状态（发货/完成/取消） */
    @Transactional
    public OrderDto adminUpdateStatus(Long orderId, String targetStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "订单不存在"));
        String current = order.getStatus();
        switch (targetStatus) {
            case "SHIPPED" -> {
                if (!PAID.equals(current)) {
                    throw new BusinessException("仅已支付订单可以发货");
                }
            }
            case "COMPLETED" -> {
                if (!"SHIPPED".equals(current)) {
                    throw new BusinessException("仅已发货订单可以完成");
                }
            }
            case "CANCELLED" -> {
                if (!PENDING.equals(current) && !PAID.equals(current)) {
                    throw new BusinessException("当前状态不可取消");
                }
                restoreStock(order);
            }
            default -> throw new BusinessException("不支持的订单状态：" + targetStatus);
        }
        order.setStatus(targetStatus);
        return OrderDto.from(order);
    }

    /** 取消订单时回补库存 */
    private void restoreStock(Order order) {
        for (OrderItem item : order.getItems()) {
            productRepository.findById(item.getProductId()).ifPresent(product ->
                    product.setStock(product.getStock() + item.getQuantity()));
        }
    }

    private Order getOrderForUser(Long userId, Long orderId) {
        return orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "订单不存在"));
    }

    /** 生成订单号：时间戳 + 4 位随机数 */
    private String generateOrderNo() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
    }
}
