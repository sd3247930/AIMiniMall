package com.minimall.dto;

import com.minimall.entity.Order;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.minimall.util.MemberTier;

/**
 * 订单响应（含明细）
 */
@Data
public class OrderDto {

    private Long id;
    private String orderNo;
    private String username;
    private BigDecimal originalAmount;
    private BigDecimal discountRate;
    private Integer memberLevel;
    private String memberLevelText;
    private BigDecimal totalAmount;
    private String status;
    private String statusText;
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;
    private String payMethod;
    private String payMethodText;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
    private List<OrderItemDto> items;

    public static OrderDto from(Order order) {
        OrderDto dto = new OrderDto();
        dto.setId(order.getId());
        dto.setOrderNo(order.getOrderNo());
        dto.setUsername(order.getUser().getUsername());
        dto.setOriginalAmount(order.getOriginalAmount());
        dto.setDiscountRate(order.getDiscountRate());
        dto.setMemberLevel(order.getMemberLevel());
        dto.setMemberLevelText(MemberTier.levelText(order.getMemberLevel() == null ? 0 : order.getMemberLevel()));
        dto.setTotalAmount(order.getTotalAmount());
        dto.setStatus(order.getStatus());
        dto.setStatusText(order.getStatusText());
        dto.setReceiverName(order.getReceiverName());
        dto.setReceiverPhone(order.getReceiverPhone());
        dto.setReceiverAddress(order.getReceiverAddress());
        dto.setPayMethod(order.getPayMethod());
        dto.setPayMethodText(order.getPayMethodText());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setPaidAt(order.getPaidAt());
        dto.setItems(order.getItems().stream().map(OrderItemDto::from).toList());
        return dto;
    }
}
