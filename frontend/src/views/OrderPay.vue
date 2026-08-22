<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getOrder, payOrder } from '@/api/order'

const route = useRoute()
const router = useRouter()
const order = ref(null)
const payMethod = ref('ALIPAY')
const paying = ref(false)
const methods = [
  { value: 'ALIPAY', label: '支付宝', icon: '💙' },
  { value: 'WECHAT', label: '微信支付', icon: '💚' },
  { value: 'CARD', label: '银行卡', icon: '💳' },
  { value: 'BALANCE', label: '余额支付', icon: '👛' },
]

onMounted(async () => {
  order.value = await getOrder(route.params.id)
})

async function handlePay() {
  paying.value = true
  try {
    order.value = await payOrder(order.value.id, payMethod.value)
    ElMessage.success('支付成功')
  } finally {
    paying.value = false
  }
}
</script>

<template>
  <div class="container">
    <div class="page-card pay-card" v-if="order">
      <!-- 支付成功状态 -->
      <template v-if="order.status !== 'PENDING_PAYMENT'">
        <el-result icon="success" title="支付成功" :sub-title="`订单 ${order.orderNo} 已完成支付`">
          <template #extra>
            <el-button type="primary" @click="router.push('/orders')">查看订单</el-button>
            <el-button @click="router.push('/')">继续购物</el-button>
          </template>
        </el-result>
      </template>

      <!-- 待支付状态 -->
      <template v-else>
        <h2 class="page-title">订单支付</h2>
        <div class="amount-box">
          <div class="amount-label">需支付金额</div>
          <div class="amount"><span class="price">{{ order.totalAmount }}</span></div>
          <div class="order-no">订单号：{{ order.orderNo }}</div>
        </div>

        <div class="method-list">
          <div
            v-for="m in methods"
            :key="m.value"
            class="method-item"
            :class="{ active: payMethod === m.value }"
            @click="payMethod = m.value"
          >
            <span class="method-icon">{{ m.icon }}</span>
            <span>{{ m.label }}</span>
            <el-icon v-if="payMethod === m.value" class="check"><CircleCheckFilled /></el-icon>
          </div>
        </div>

        <el-button type="primary" size="large" class="pay-btn" :loading="paying" @click="handlePay">
          确认支付
        </el-button>
        <div class="back-link">
          <el-button link @click="router.push('/orders')">返回订单列表</el-button>
        </div>
      </template>
    </div>
  </div>
</template>

<style scoped>
.pay-card {
  max-width: 560px;
  margin: 0 auto;
  padding: 32px;
}

.amount-box {
  text-align: center;
  padding: 24px 0;
  border-bottom: 1px dashed #eee;
  margin-bottom: 20px;
}

.amount-label {
  color: #999;
  font-size: 14px;
  margin-bottom: 8px;
}

.amount .price {
  font-size: 44px;
}

.order-no {
  color: #999;
  font-size: 13px;
  margin-top: 8px;
}

.method-list {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-bottom: 24px;
}

.method-item {
  border: 1px solid #e5e4e7;
  border-radius: 10px;
  padding: 16px;
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  transition: all 0.2s;
  position: relative;
}

.method-item:hover {
  border-color: #ee4d2d;
}

.method-item.active {
  border-color: #ee4d2d;
  background: #fff7f5;
}

.method-icon {
  font-size: 22px;
}

.check {
  color: #ee4d2d;
  margin-left: auto;
}

.pay-btn {
  width: 100%;
}

.back-link {
  text-align: center;
  margin-top: 12px;
}
</style>
