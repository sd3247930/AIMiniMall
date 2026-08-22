package com.minimall.service;

import com.minimall.common.BusinessException;
import com.minimall.dto.CategoryDto;
import com.minimall.dto.CategoryRequest;
import com.minimall.entity.Category;
import com.minimall.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 分类服务
 */
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    /** 买家端：仅返回启用中的分类 */
    @Transactional(readOnly = true)
    public List<CategoryDto> list() {
        return categoryRepository.findAllByOrderBySortAsc().stream()
                .filter(Category::getStatus)
                .map(CategoryDto::from)
                .toList();
    }

    /** 管理端：返回全部分类 */
    @Transactional(readOnly = true)
    public List<CategoryDto> adminList() {
        return categoryRepository.findAllByOrderBySortAsc().stream()
                .map(CategoryDto::from)
                .toList();
    }

    /** 新增分类 */
    @Transactional
    public CategoryDto create(CategoryRequest request) {
        if (categoryRepository.existsByName(request.getName())) {
            throw new BusinessException(HttpStatus.CONFLICT, "分类名称已存在");
        }
        Category category = new Category();
        category.setName(request.getName());
        category.setSort(request.getSort() == null ? 0 : request.getSort());
        category.setStatus(request.getStatus() == null || request.getStatus());
        categoryRepository.save(category);
        return CategoryDto.from(category);
    }

    /** 修改分类 */
    @Transactional
    public CategoryDto update(Long id, CategoryRequest request) {
        Category category = findOrThrow(id);
        boolean nameConflict = categoryRepository.findAllByOrderBySortAsc().stream()
                .anyMatch(c -> c.getName().equals(request.getName()) && !c.getId().equals(id));
        if (nameConflict) {
            throw new BusinessException(HttpStatus.CONFLICT, "分类名称已存在");
        }
        category.setName(request.getName());
        if (request.getSort() != null) {
            category.setSort(request.getSort());
        }
        if (request.getStatus() != null) {
            category.setStatus(request.getStatus());
        }
        return CategoryDto.from(category);
    }

    /** 删除分类（存在商品时数据库外键会阻止并返回 409） */
    @Transactional
    public void delete(Long id) {
        categoryRepository.delete(findOrThrow(id));
    }

    private Category findOrThrow(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "分类不存在"));
    }
}
