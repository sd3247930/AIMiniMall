package com.minimall.repository;

import com.minimall.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 分类数据访问层
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /** 按排序值升序返回全部分类 */
    List<Category> findAllByOrderBySortAsc();

    boolean existsByName(String name);
}
