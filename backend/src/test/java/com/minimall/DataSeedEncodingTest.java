package com.minimall;

import com.minimall.entity.Category;
import com.minimall.entity.Product;
import com.minimall.repository.CategoryRepository;
import com.minimall.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 种子数据编码回归测试：
 * 验证 schema.sql / data.sql 里的中文在 H2 中正确入库（防止 Windows GBK 读取导致乱码）
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class DataSeedEncodingTest {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    // 用例：data.sql 中的商品名称应为正确中文
    void 种子商品中文名称正常() {
        Product product = productRepository.findById(1L).orElseThrow();
        assertEquals("无线蓝牙耳机 Pro", product.getName());
        assertEquals("手机数码", product.getCategory().getName());
    }

    @Test
    // 用例：data.sql 中的分类名称应为正确中文
    void 种子分类中文名称正常() {
        Category category = categoryRepository.findById(3L).orElseThrow();
        assertEquals("家用电器", category.getName());
    }
}
