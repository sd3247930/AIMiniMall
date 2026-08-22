package com.minimall.service;

import com.minimall.common.BusinessException;
import com.minimall.dto.CartItemDto;
import com.minimall.dto.CartSummaryDto;
import com.minimall.entity.CartItem;
import com.minimall.entity.Product;
import com.minimall.repository.CartItemRepository;
import com.minimall.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 购物车服务
 */
@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductService productService;

    /** 查询购物车汇总 */
    @Transactional(readOnly = true)
    public CartSummaryDto getSummary(Long userId) {
        return CartSummaryDto.from(cartItemRepository.findByUserIdOrderByIdAsc(userId));
    }

    /** 加入购物车：已存在则累加数量 */
    @Transactional
    public CartItemDto add(Long userId, Long productId, int quantity) {
        Product product = productService.findOrThrow(productId);
        if (!product.getStatus()) {
            throw new BusinessException("商品已下架");
        }
        CartItem item = cartItemRepository.findByUserIdAndProductId(userId, productId).orElse(null);
        int newQuantity = (item == null ? 0 : item.getQuantity()) + quantity;
        if (newQuantity > product.getStock()) {
            throw new BusinessException("库存不足，当前库存 " + product.getStock());
        }
        if (item == null) {
            item = new CartItem();
            item.setUser(userRepository.getReferenceById(userId));
            item.setProduct(product);
        }
        item.setQuantity(newQuantity);
        cartItemRepository.save(item);
        return CartItemDto.from(item);
    }

    /** 修改购物车条目数量 */
    @Transactional
    public CartItemDto updateQuantity(Long userId, Long itemId, int quantity) {
        CartItem item = findOwnedItem(userId, itemId);
        int stock = item.getProduct().getStock();
        if (quantity > stock) {
            throw new BusinessException("库存不足，当前库存 " + stock);
        }
        item.setQuantity(quantity);
        return CartItemDto.from(item);
    }

    /** 删除单个购物车条目 */
    @Transactional
    public void remove(Long userId, Long itemId) {
        cartItemRepository.delete(findOwnedItem(userId, itemId));
    }

    /** 清空购物车 */
    @Transactional
    public void clear(Long userId) {
        cartItemRepository.deleteByUserId(userId);
    }

    /** 校验购物车条目归属当前用户 */
    private CartItem findOwnedItem(Long userId, Long itemId) {
        return cartItemRepository.findByIdAndUserId(itemId, userId)
                .orElseThrow(() -> new BusinessException("购物车条目不存在"));
    }
}
