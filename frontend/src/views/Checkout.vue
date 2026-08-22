<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCart } from '@/api/cart'
import { createOrder } from '@/api/order'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'
import { memberLevelText, discountText, calcDiscountedTotal } from '@/utils/member'

const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const summary = ref({ items: [], totalCount: 0, totalAmount: 0 })
// 会员折扣预估：按当前用户等级计算应付金额
const memberRate = computed(() => userStore.user?.memberDiscountRate || 1)
const discountedTotal = computed(() => calcDiscountedTotal(summary.value.totalAmount, memberRate.value))
const savings = computed(() => Math.round((summary.value.totalAmount - discountedTotal.value) * 100) / 100)
const submitting = ref(false)
const formRef = ref()
const form = reactive({
  receiverName: userStore.user?.nickname || userStore.user?.username || '',
  receiverPhone: userStore.user?.phone || '',
  receiverAddress: userStore.user?.address || '',
})
const rules = {
  receiverName: [{ required: true, message: '请输入收货人姓名', trigger: 'blur' }],
  receiverPhone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  receiverAddress: [{ required: true, message: '请输入收货地址', trigger: 'blur' }],
}

onMounted(async () => {
  summary.value = await getCart()
  if (!summary.value.items.length) {
    ElMessage.warning('购物车为空，先去挑选商品吧')
    router.push('/')
  }
})

async function handleSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    const order = await createOrder({ ...form })
    cartStore.refresh()
    ElMessage.success('订单创建成功，请完成支付')
    router.push(`/orders/${order.id}/pay`)
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="container">
    <h2 class="page-title">确认订单</h2>
    <div class="checkout-grid">
      <div class="left">
        <div class="page-card">
          <h3 class="section-title">收货信息</h3>
          <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
            <el-form-item label="收货人姓名" prop="receiverName">
              <el-input v-model="form.receiverName" placeholder="请输入收货人姓名" />
            </el-form-item>
            <el-form-item label="手机号" prop="receiverPhone">
              <el-input v-model="form.receiverPhone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="收货地址" prop="receiverAddress">
              <el-input
                v-model="form.receiverAddress"
                type="textarea"
                :rows="3"
                placeholder="请输入详细收货地址"
              />
            </el-form-item>
          </el-form>
        </div>

        <div class="page-card">
          <h3 class="section-title">商品清单</h3>
          <el-table :data="summary.items">
            <el-table-column label="商品" min-width="220">
              <template #default="{ row }">
                <div class="product-cell">
                  <img :src="row.productImage" class="thumb" :alt="row.productName" />
                  <span>{{ row.productName }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="单价" width="110">
              <template #default="{ row }">
                <span class="price">{{ row.price }}</span>
              </template>
            </el-table-column>
            <el-table-column label="数量" width="80" prop="quantity" />
            <el-table-column label="小计" width="120">
              <template #default="{ row }">
                <span class="price">{{ row.subtotal }}</span>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>

      <div class="side">
        <div class="page-card summary-card">
          <h3 class="section-title">订单汇总</h3>
          <div class="summary-row">
            <span>商品件数</span>
            <span>{{ summary.totalCount }} 件</span>
          </div>
          <div class="summary-row">
            <span>商品金额</span>
            <span class="price">{{ summary.totalAmount }}</span>
          </div>
          <div class="summary-row" v-if="memberRate < 1">
            <span>会员折扣（{{ memberLevelText(userStore.user.memberLevel) }} {{ discountText(memberRate) }}）</span>
            <span class="savings">-¥{{ savings }}</span>
          </div>
          <div class="summary-row">
            <span>运费</span>
            <span>¥0.00</span>
          </div>
          <el-divider />
          <div class="summary-row total">
            <span>应付总额</span>
            <span class="price">{{ discountedTotal }}</span>
          </div>
          <el-button type="primary" size="large" class="submit-btn" :loading="submitting" @click="handleSubmit">
            提交订单
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.checkout-grid {
  display: grid;
  grid-template-columns: 1fr 340px;
  gap: 18px;
  align-items: start;
}

.left {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.section-title {
  font-size: 16px;
  font-weight: 700;
  margin-bottom: 16px;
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

.summary-card {
  position: sticky;
  top: 80px;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
  color: #666;
  font-size: 14px;
}

.summary-row.total {
  font-weight: 700;
  color: #333;
  font-size: 16px;
}

.summary-row.total .price {
  font-size: 26px;
}

.submit-btn {
  width: 100%;
}

.savings {
  color: #ee4d2d;
}
</style>
