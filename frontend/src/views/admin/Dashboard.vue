<script setup>
import { ref, computed, onMounted } from 'vue'
import { getDashboard } from '@/api/admin'

const stats = ref({ userCount: 0, productCount: 0, orderCount: 0, salesAmount: 0, recentOrders: [] })

const cards = computed(() => [
  { label: '用户总数', value: stats.value.userCount, icon: '👤', color: '#409eff' },
  { label: '商品总数', value: stats.value.productCount, icon: '📦', color: '#67c23a' },
  { label: '订单总数', value: stats.value.orderCount, icon: '📋', color: '#e6a23c' },
  { label: '销售额（元）', value: stats.value.salesAmount, icon: '💰', color: '#ee4d2d' },
])

onMounted(async () => {
  stats.value = await getDashboard()
})
</script>

<template>
  <div>
    <h2 class="page-title">控制台</h2>

    <div class="stat-grid">
      <div v-for="card in cards" :key="card.label" class="stat-card">
        <div class="stat-icon" :style="{ background: card.color + '1a' }">{{ card.icon }}</div>
        <div class="stat-info">
          <div class="stat-value">{{ card.value }}</div>
          <div class="stat-label">{{ card.label }}</div>
        </div>
      </div>
    </div>

    <div class="page-card">
      <h3 class="section-title">最近订单</h3>
      <el-table :data="stats.recentOrders">
        <el-table-column prop="orderNo" label="订单号" min-width="200" />
        <el-table-column prop="username" label="用户" width="140" />
        <el-table-column label="金额" width="130">
          <template #default="{ row }">
            <span class="price">{{ row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="statusText" label="状态" width="100" />
        <el-table-column prop="createdAt" label="下单时间" min-width="170" />
      </el-table>
    </div>
  </div>
</template>

<style scoped>
.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 18px;
}

.stat-card {
  background: #fff;
  border-radius: 10px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 14px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
}

.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
}

.stat-value {
  font-size: 22px;
  font-weight: 700;
}

.stat-label {
  color: #999;
  font-size: 13px;
  margin-top: 4px;
}

.section-title {
  font-size: 16px;
  font-weight: 700;
  margin-bottom: 14px;
}
</style>
