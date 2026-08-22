<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminOrders, updateOrderStatus } from '@/api/admin'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const status = ref('')
const keyword = ref('')
const detailVisible = ref(false)
const detailOrder = ref(null)

const statusOptions = [
  { value: '', label: '全部状态' },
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

async function loadList() {
  loading.value = true
  try {
    const data = await adminOrders({
      page: page.value - 1,
      size,
      status: status.value || undefined,
      keyword: keyword.value || undefined,
    })
    list.value = data.content
    total.value = data.totalElements
  } finally {
    loading.value = false
  }
}

async function handleStatus(order, target) {
  const labels = { SHIPPED: '发货', COMPLETED: '完成订单', CANCELLED: '取消订单' }
  await ElMessageBox.confirm(`确定${labels[target]}订单 ${order.orderNo} 吗？`, '提示', { type: 'warning' })
  await updateOrderStatus(order.id, target)
  ElMessage.success('操作成功')
  loadList()
}

function showDetail(order) {
  detailOrder.value = order
  detailVisible.value = true
}

function handleSearch() {
  page.value = 1
  loadList()
}

onMounted(loadList)
</script>

<template>
  <div>
    <div class="toolbar">
      <el-input
        v-model="keyword"
        placeholder="搜索订单号…"
        clearable
        class="search-input"
        @keyup.enter="handleSearch"
        @clear="handleSearch"
      />
      <el-select v-model="status" placeholder="全部状态" class="status-select" @change="loadList">
        <el-option v-for="opt in statusOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
      </el-select>
      <el-button @click="loadList">刷新</el-button>
    </div>

    <div class="page-card">
      <el-table v-loading="loading" :data="list">
        <el-table-column prop="orderNo" label="订单号" min-width="190" />
        <el-table-column prop="username" label="用户" width="130" />
        <el-table-column label="金额" width="120">
          <template #default="{ row }">
            <span class="price">{{ row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTagType[row.status] || ''">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="收货人" width="120">
          <template #default="{ row }">{{ row.receiverName }}（{{ row.receiverPhone }}）</template>
        </el-table-column>
        <el-table-column prop="createdAt" label="下单时间" min-width="165" />
        <el-table-column label="操作" width="210" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'PAID'" type="primary" size="small" @click="handleStatus(row, 'SHIPPED')">
              发货
            </el-button>
            <el-button v-if="row.status === 'SHIPPED'" type="success" size="small" @click="handleStatus(row, 'COMPLETED')">
              完成
            </el-button>
            <el-button v-if="row.status === 'PENDING_PAYMENT' || row.status === 'PAID'" type="danger" size="small" @click="handleStatus(row, 'CANCELLED')">
              取消
            </el-button>
            <el-button size="small" @click="showDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="total"
          :page-size="size"
          v-model:current-page="page"
          @current-change="loadList"
        />
      </div>
    </div>

    <el-dialog v-model="detailVisible" title="订单详情" width="720px">
      <template v-if="detailOrder">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号">{{ detailOrder.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="下单用户">{{ detailOrder.username }}</el-descriptions-item>
          <el-descriptions-item label="订单状态">{{ detailOrder.statusText }}</el-descriptions-item>
          <el-descriptions-item label="支付方式">{{ detailOrder.payMethodText }}</el-descriptions-item>
          <el-descriptions-item label="收货人">{{ detailOrder.receiverName }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ detailOrder.receiverPhone }}</el-descriptions-item>
          <el-descriptions-item label="收货地址" :span="2">{{ detailOrder.receiverAddress }}</el-descriptions-item>
          <el-descriptions-item label="下单时间" :span="2">{{ detailOrder.createdAt }}</el-descriptions-item>
        </el-descriptions>

        <el-table :data="detailOrder.items" class="items-table">
          <el-table-column prop="productName" label="商品" min-width="200" />
          <el-table-column label="单价" width="100">
            <template #default="{ row }">¥{{ row.price }}</template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="80" />
          <el-table-column label="小计" width="110">
            <template #default="{ row }">
              <span class="price">{{ row.subtotal }}</span>
            </template>
          </el-table-column>
        </el-table>
        <div class="detail-total">
          订单总额：<span class="price">{{ detailOrder.totalAmount }}</span>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
}

.status-select {
  width: 180px;
}

.search-input {
  width: 240px;
}

.items-table {
  margin-top: 16px;
}

.detail-total {
  margin-top: 14px;
  text-align: right;
  font-size: 14px;
}

.detail-total .price {
  font-size: 22px;
}
</style>
