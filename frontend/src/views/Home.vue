<script setup>
import { ref, onMounted } from 'vue'
import { listProducts } from '@/api/product'
import { listCategories } from '@/api/category'
import ProductCard from '@/components/ProductCard.vue'

const products = ref([])
const categories = ref([])
const total = ref(0)
const loading = ref(false)
const keyword = ref('')
const categoryId = ref(null)
const page = ref(1)
const size = 8

async function loadProducts() {
  loading.value = true
  try {
    const data = await listProducts({
      page: page.value - 1,
      size,
      keyword: keyword.value || undefined,
      categoryId: categoryId.value || undefined,
    })
    products.value = data.content
    total.value = data.totalElements
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  page.value = 1
  loadProducts()
}

function selectCategory(id) {
  categoryId.value = id
  page.value = 1
  loadProducts()
}

onMounted(async () => {
  categories.value = await listCategories()
  loadProducts()
})
</script>

<template>
  <div class="container">
    <!-- 顶部横幅 -->
    <section class="hero">
      <div class="hero-text">
        <h1>Mini Mall 微型商城</h1>
        <p>Vue 3 + Spring Boot 全栈学习项目，从浏览到下单一气呵成</p>
      </div>
      <div class="hero-search">
        <el-input
          v-model="keyword"
          placeholder="搜索商品名称或描述…"
          size="large"
          clearable
          @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
          </template>
        </el-input>
      </div>
    </section>

    <!-- 分类筛选 -->
    <div class="category-bar">
      <span
        class="category-item"
        :class="{ active: categoryId === null }"
        @click="selectCategory(null)"
      >
        全部
      </span>
      <span
        v-for="cat in categories"
        :key="cat.id"
        class="category-item"
        :class="{ active: categoryId === cat.id }"
        @click="selectCategory(cat.id)"
      >
        {{ cat.name }}
      </span>
    </div>

    <!-- 商品网格 -->
    <div v-loading="loading" class="product-grid">
      <ProductCard v-for="product in products" :key="product.id" :product="product" />
    </div>

    <el-empty v-if="!loading && products.length === 0" description="没有找到相关商品" />

    <div v-if="total > size" class="pagination-wrap">
      <el-pagination
        background
        layout="prev, pager, next"
        :total="total"
        :page-size="size"
        v-model:current-page="page"
        @current-change="loadProducts"
      />
    </div>
  </div>
</template>

<style scoped>
.hero {
  background: linear-gradient(135deg, #ff7a59 0%, #ee4d2d 60%, #d93a1f 100%);
  border-radius: 14px;
  padding: 44px 40px;
  color: #fff;
  margin-bottom: 20px;
}

.hero-text h1 {
  font-size: 32px;
  margin-bottom: 8px;
}

.hero-text p {
  opacity: 0.9;
  margin-bottom: 24px;
}

.hero-search {
  max-width: 620px;
}

.category-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 20px;
}

.category-item {
  background: #fff;
  border-radius: 18px;
  padding: 7px 18px;
  font-size: 14px;
  color: #555;
  cursor: pointer;
  transition: all 0.2s;
  border: 1px solid transparent;
}

.category-item:hover {
  color: #ee4d2d;
}

.category-item.active {
  background: #ee4d2d;
  color: #fff;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  min-height: 160px;
}

@media (max-width: 900px) {
  .product-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
