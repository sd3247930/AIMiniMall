<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCart, updateCartItem, removeCartItem, clearCart } from '@/api/cart'
import { useCartStore } from '@/stores/cart'

const router = useRouter()
const cartStore = useCartStore()
const summary = ref({ items: [], totalCount: 0, totalAmount: 0 })
const loading = ref(false)

async function loadCart() {
  loading.value = true
  try {
    summary.value = await getCart()
  } finally {
    loading.value = false
  }
}

async function handleQuantityChange(row) {
  try {
    await updateCartItem(row.id, row.quantity)
    await loadCart()
    cartStore.refresh()
  } catch {
    await loadCart()
  }
}

async function handleRemove(row) {
  await ElMessageBox.confirm(`确定删除「${row.productName}」吗？`, '提示', { type: 'warning' })
  await removeCartItem(row.id)
  ElMessage.success('已删除')
  await loadCart()
  cartStore.refresh()
}

async function handleClear() {
  await ElMessageBox.confirm('确定清空购物车吗？', '提示', { type: 'warning' })
  await clearCart()
  ElMessage.success('购物车已清空')
  await loadCart()
  cartStore.refresh()
}

function goCheckout() {
  if (!summary.value.items.length) {
    ElMessage.warning('购物车为空')
    return
  }
  router.push('/checkout')
}

onMounted(loadCart)
</script>

<template>
  <div class="container">
    <h2 class="page-title">购物车</h2>
    <div v-loading="loading" class="page-card">
      <el-empty v-if="!loading && summary.items.length === 0" description="购物车空空如也，去逛逛吧">
        <el-button type="primary" @click="router.push('/')">去购物</el-button>
      </el-empty>

      <template v-else>
        <el-table :data="summary.items" style="width: 100%">
          <el-table-column label="商品" min-width="280">
            <template #default="{ row }">
              <div class="product-cell">
                <img :src="row.productImage" class="thumb" :alt="row.productName" />
                <span>{{ row.productName }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="单价" width="120">
            <template #default="{ row }">
              <span class="price">{{ row.price }}</span>
            </template>
          </el-table-column>
          <el-table-column label="数量" width="180">
            <template #default="{ row }">
              <el-input-number
                v-model="row.quantity"
                :min="1"
                size="small"
                @change="handleQuantityChange(row)"
              />
            </template>
          </el-table-column>
          <el-table-column label="小计" width="140">
            <template #default="{ row }">
              <span class="price">{{ row.subtotal }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100">
            <template #default="{ row }">
              <el-button link type="danger" @click="handleRemove(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="footer-bar">
          <el-button @click="handleClear">清空购物车</el-button>
          <div class="total">
            共 <b>{{ summary.totalCount }}</b> 件商品，合计
            <span class="price total-price">{{ summary.totalAmount }}</span>
            <el-button type="primary" size="large" @click="goCheckout">去结算</el-button>
          </div>
        </div>
      </template>
    </div>
  </div>
</template>

<style scoped>
.product-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.thumb {
  width: 56px;
  height: 56px;
  border-radius: 8px;
  object-fit: cover;
}

.footer-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 18px;
}

.total {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
}

.total-price {
  font-size: 26px;
}
</style>
