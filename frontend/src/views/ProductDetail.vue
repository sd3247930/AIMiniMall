<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getProduct } from '@/api/product'
import { addToCart } from '@/api/cart'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const product = ref(null)
const quantity = ref(1)

onMounted(async () => {
  product.value = await getProduct(route.params.id)
})

/** 加入购物车（buyNow=true 时加入后直接去结算） */
async function handleAddToCart(buyNow = false) {
  if (!userStore.isLoggedIn) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  await addToCart({ productId: product.value.id, quantity: quantity.value })
  cartStore.refresh()
  if (buyNow) {
    router.push('/checkout')
  } else {
    ElMessage.success('已加入购物车')
  }
}
</script>

<template>
  <div class="container" v-if="product">
    <div class="detail">
      <div class="image-wrap">
        <img :src="product.image" :alt="product.name" />
      </div>
      <div class="info">
        <div class="category">{{ product.categoryName }}</div>
        <h1 class="name">{{ product.name }}</h1>
        <div class="price-row">
          <span class="price">{{ product.price }}</span>
          <span class="stock">库存 {{ product.stock }}</span>
        </div>
        <p class="desc">{{ product.description }}</p>

        <div class="buy-row">
          <span class="label">数量</span>
          <el-input-number v-model="quantity" :min="1" :max="Math.max(product.stock, 1)" />
        </div>

        <div class="actions">
          <el-button type="primary" size="large" @click="handleAddToCart(false)">
            加入购物车
          </el-button>
          <el-button type="danger" size="large" @click="handleAddToCart(true)">
            立即购买
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.detail {
  display: grid;
  grid-template-columns: 440px 1fr;
  gap: 36px;
  background: #fff;
  border-radius: 14px;
  padding: 32px;
}

.image-wrap {
  border-radius: 12px;
  overflow: hidden;
  aspect-ratio: 1;
  background: #f5f6f7;
}

.image-wrap img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.category {
  color: #ee4d2d;
  font-size: 13px;
  margin-bottom: 8px;
}

.name {
  font-size: 26px;
  font-weight: 700;
  margin-bottom: 18px;
}

.price-row {
  display: flex;
  align-items: baseline;
  gap: 16px;
  background: #fff7f5;
  border-radius: 8px;
  padding: 14px 18px;
  margin-bottom: 18px;
}

.price {
  font-size: 30px;
}

.stock {
  color: #999;
  font-size: 13px;
}

.desc {
  color: #666;
  line-height: 1.8;
  margin-bottom: 24px;
}

.buy-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 26px;
}

.label {
  color: #666;
}

.actions {
  display: flex;
  gap: 14px;
}

.actions .el-button {
  min-width: 150px;
}
</style>
