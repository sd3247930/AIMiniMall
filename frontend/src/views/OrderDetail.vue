<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getOrder } from '@/api/order'
import { discountText } from '@/utils/member'

const route = useRoute()
const router = useRouter()
const order = ref(null)

onMounted(async () => {
  order.value = await getOrder(route.params.id)
})
</script>

<template>
  <div class="container" v-if="order">
    <h2 class="page-title">订单详情</h2>
    <div class="page-card">
      <div class="detail-head">
        <el-tag>{{ order.statusText }}</el-tag>
        <el-button v-if="order.status === 'PENDING_PAYMENT'" type="danger" @click="router.push(`/orders/${order.id}/pay`)">
          去支付
        </el-button>
      </div>

      <el-descriptions :column="2" border class="desc">
        <el-descriptions-item label="订单号">{{ order.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="下单时间">{{ order.createdAt }}</el-descriptions-item>
        <el-descriptions-item label="收货人">{{ order.receiverName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ order.receiverPhone }}</el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="2">{{ order.receiverAddress }}</el-descriptions-item>
        <el-descriptions-item label="支付方式">{{ order.payMethodText }}</el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ order.paidAt || '未支付' }}</el-descriptions-item>
        <el-descriptions-item label="会员等级">{{ order.memberLevelText }}</el-descriptions-item>
        <el-descriptions-item v-if="order.discountRate < 1" label="会员折扣">{{ discountText(order.discountRate) }}</el-descriptions-item>
        <el-descriptions-item v-if="order.discountRate < 1" label="商品原价">
          <span class="original-price">¥{{ order.originalAmount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="订单金额" :span="2">
          <span class="price">{{ order.totalAmount }}</span>
        </el-descriptions-item>
      </el-descriptions>

      <h3 class="section-title">商品明细</h3>
      <el-table :data="order.items">
        <el-table-column label="商品" min-width="240">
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
        <el-table-column label="数量" width="90" prop="quantity" />
        <el-table-column label="小计" width="130">
          <template #default="{ row }">
            <span class="price">{{ row.subtotal }}</span>
          </template>
        </el-table-column>
      </el-table>

      <div class="back">
        <el-button @click="router.push('/orders')">返回订单列表</el-button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.detail-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18px;
}

.desc {
  margin-bottom: 20px;
}

.section-title {
  font-size: 16px;
  font-weight: 700;
  margin: 18px 0 12px;
}

.product-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.thumb {
  width: 48px;
  height: 48px;
  border-radius: 6px;
  object-fit: cover;
}

.original-price {
  color: #999;
  text-decoration: line-through;
}

.back {
  margin-top: 18px;
}
</style>
