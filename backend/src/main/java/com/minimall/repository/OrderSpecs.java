package com.minimall.repository;

import com.minimall.entity.Order;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/**
 * 订单动态查询条件构造器：支持按状态与订单号模糊组合过滤
 */
public final class OrderSpecs {

    private OrderSpecs() {
    }

    /**
     * 构造订单查询条件
     *
     * @param status  订单状态，为空或空白表示不过滤
     * @param keyword 订单号模糊关键词，为空或空白表示不过滤
     */
    public static Specification<Order> build(String status, String keyword) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null && !status.isBlank()) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }
            if (keyword != null && !keyword.isBlank()) {
                predicates.add(criteriaBuilder.like(root.get("orderNo"), "%" + keyword.trim() + "%"));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
