package com.minimall.dto;

import com.minimall.entity.CartItem;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 购物车汇总响应
 */
@Data
public class CartSummaryDto {

    private List<CartItemDto> items;
    private Integer totalCount;
    private BigDecimal totalAmount;

    public static CartSummaryDto from(List<CartItem> items) {
        CartSummaryDto dto = new CartSummaryDto();
        List<CartItemDto> itemDtos = items.stream().map(CartItemDto::from).toList();
        dto.setItems(itemDtos);
        dto.setTotalCount(itemDtos.stream().mapToInt(CartItemDto::getQuantity).sum());
        dto.setTotalAmount(itemDtos.stream()
                .map(CartItemDto::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        return dto;
    }
}
