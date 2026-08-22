package com.minimall.service;

import com.minimall.dto.DashboardDto;
import com.minimall.dto.OrderDto;
import com.minimall.repository.OrderRepository;
import com.minimall.repository.ProductRepository;
import com.minimall.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 管理端统计服务
 */
@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    /** 控制台统计数据：用户数、商品数、订单数、销售额、最近订单 */
    @Transactional(readOnly = true)
    public DashboardDto dashboard() {
        DashboardDto dto = new DashboardDto();
        dto.setUserCount(userRepository.count());
        dto.setProductCount(productRepository.count());
        dto.setOrderCount(orderRepository.count());
        dto.setSalesAmount(orderRepository.sumSalesAmount(List.of("PAID", "SHIPPED", "COMPLETED")));
        dto.setRecentOrders(orderRepository.findTop5ByOrderByCreatedAtDesc().stream()
                .map(OrderDto::from)
                .toList());
        return dto;
    }
}
