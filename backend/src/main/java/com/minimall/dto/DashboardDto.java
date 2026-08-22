package com.minimall.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 后台控制台统计数据
 */
@Data
public class DashboardDto {

    private long userCount;
    private long productCount;
    private long orderCount;
    private BigDecimal salesAmount;
    private List<OrderDto> recentOrders;
}
