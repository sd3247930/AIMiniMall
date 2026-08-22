package com.minimall.service;

import com.minimall.common.BusinessException;
import com.minimall.dto.ProductDto;
import com.minimall.dto.ProductRequest;
import com.minimall.entity.Category;
import com.minimall.entity.Product;
import com.minimall.repository.CartItemRepository;
import com.minimall.repository.CategoryRepository;
import com.minimall.repository.ProductRepository;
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

import java.util.ArrayList;
import java.util.List;

/**
 * 商品服务：分页搜索、增删改查、上下架
 */
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final CartItemRepository cartItemRepository;

    /**
     * 分页查询商品
     *
     * @param status null 表示不过滤状态（管理端），true 表示仅上架（买家端）
     */
    @Transactional(readOnly = true)
    public Page<ProductDto> page(int page, int size, String keyword, Long categoryId, Boolean status) {
        Specification<Product> spec = buildSpecification(keyword, categoryId, status);
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        return productRepository.findAll(spec, pageable).map(ProductDto::from);
    }

    /** 商品详情 */
    @Transactional(readOnly = true)
    public ProductDto getById(Long id) {
        return ProductDto.from(findOrThrow(id));
    }

    /** 新增商品 */
    @Transactional
    public ProductDto create(ProductRequest request) {
        Category category = findCategoryOrThrow(request.getCategoryId());
        Product product = new Product();
        product.setCategory(category);
        applyRequest(product, request);
        productRepository.save(product);
        return ProductDto.from(product);
    }

    /** 修改商品 */
    @Transactional
    public ProductDto update(Long id, ProductRequest request) {
        Product product = findOrThrow(id);
        product.setCategory(findCategoryOrThrow(request.getCategoryId()));
        applyRequest(product, request);
        return ProductDto.from(product);
    }

    /** 删除商品：先清理购物车引用，再删除 */
    @Transactional
    public void delete(Long id) {
        Product product = findOrThrow(id);
        cartItemRepository.deleteByProductId(id);
        productRepository.delete(product);
    }

    /** 上下架 */
    @Transactional
    public ProductDto updateStatus(Long id, boolean status) {
        Product product = findOrThrow(id);
        product.setStatus(status);
        return ProductDto.from(product);
    }

    /** 内部使用：按 ID 查找商品，不存在抛 404 */
    public Product findOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "商品不存在"));
    }

    /** 把请求字段应用到商品实体 */
    private void applyRequest(Product product, ProductRequest request) {
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setImage(request.getImage());
        product.setStatus(request.getStatus() == null || request.getStatus());
    }

    private Category findCategoryOrThrow(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "所选分类不存在"));
    }

    /** 动态拼接搜索条件：关键词 + 分类 + 上架状态 */
    private Specification<Product> buildSpecification(String keyword, Long categoryId, Boolean status) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }
            if (categoryId != null) {
                predicates.add(criteriaBuilder.equal(root.get("category").get("id"), categoryId));
            }
            if (keyword != null && !keyword.isBlank()) {
                String like = "%" + keyword.trim() + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(root.get("name"), like),
                        criteriaBuilder.like(root.get("description"), like)));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
