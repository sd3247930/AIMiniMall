<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrders, cancelOrder } from '@/api/order'

const router = useRouter()
const orders = ref([])
const activeStatus = ref('ALL')
const statusOptions = [
  { value: 'ALL', label: '全部' },
  { value: 'PENDING_PAYMENT', label: '待支付' },
  { value: 'PAID', label: '已支付' },
  { value: 'SHIPPED', label: '已发货' },
  { value: 'COMPLETED', label: '已完成' },
  { value: 'CANCELLED', label: '已取消' },
]
const statusTagType = {
  PENDING_PAYMENT: 'warning',
  PAID: '',
  SHIPPED: 'primary',
  COMPLETED: 'success',
  CANCELLED: 'info',
}

const filteredOrders = computed(() =>
  activeStatus.value === 'ALL'
    ? orders.value
    : orders.value.filter((o) => o.status === activeStatus.value),
)

async function loadOrders() {
  orders.value = await getOrders()
}

async function handleCancel(order) {
  await ElMessageBox.confirm(`确定取消订单 ${order.orderNo} 吗？`, '提示', { type: 'warning' })
  await cancelOrder(order.id)
  ElMessage.success('订单已取消')
  loadOrders()
}

onMounted(loadOrders)
</script>

<template>
  <div class="container">
    <h2 class="page-title">我的订单</h2>

    <el-tabs v-model="activeStatus" class="status-tabs">
      <el-tab-pane v-for="opt in statusOptions" :key="opt.value" :label="opt.label" :name="opt.value" />
    </el-tabs>

    <el-empty v-if="filteredOrders.length === 0" description="暂无相关订单">
      <el-button type="primary" @click="router.push('/')">去购物</el-button>
    </el-empty>

    <div class="order-list">
      <div v-for="order in filteredOrders" :key="order.id" class="page-card order-card">
        <div class="order-head">
          <div>
            <span class="order-no">订单号：{{ order.orderNo }}</span>
            <span class="order-time">{{ order.createdAt }}</span>
          </div>
          <el-tag :type="statusTagType[order.status] || ''">{{ order.statusText }}</el-tag>
        </div>

        <div class="order-items">
          <div v-for="item in order.items" :key="item.id" class="order-item">
            <img :src="item.productImage" class="thumb" :alt="item.productName" />
            <div class="item-name">
              <div>{{ item.productName }}</div>
              <div class="item-sub">¥{{ item.price }} × {{ item.quantity }}</div>
            </div>
            <span class="price">{{ item.subtotal }}</span>
          </div>
        </div>

        <div class="order-foot">
          <div class="total">
            实付金额 <span class="price">{{ order.totalAmount }}</span>
          </div>
          <div class="actions">
            <el-button v-if="order.status === 'PENDING_PAYMENT'" type="danger" @click="router.push(`/orders/${order.id}/pay`)">
              去支付
            </el-button>
            <el-button v-if="order.status === 'PENDING_PAYMENT'" @click="handleCancel(order)">取消订单</el-button>
            <el-button @click="router.push(`/orders/${order.id}`)">查看详情</el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.status-tabs {
  background: #fff;
  border-radius: 10px;
  padding: 0 16px;
  margin-bottom: 16px;
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.order-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #f2f2f2;
  padding-bottom: 12px;
  margin-bottom: 12px;
}

.order-no {
  font-weight: 600;
  margin-right: 14px;
}

.order-time {
  color: #999;
  font-size: 13px;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 0;
}

.thumb {
  width: 52px;
  height: 52px;
  border-radius: 8px;
  object-fit: cover;
}

.item-name {
  flex: 1;
}

.item-sub {
  color: #999;
  font-size: 13px;
  margin-top: 4px;
}

.order-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-top: 1px solid #f2f2f2;
  padding-top: 12px;
  margin-top: 8px;
}

.total {
  font-size: 14px;
  color: #666;
}

.total .price {
  font-size: 22px;
  margin-left: 6px;
}

.actions {
  display: flex;
  gap: 10px;
}
</style>
