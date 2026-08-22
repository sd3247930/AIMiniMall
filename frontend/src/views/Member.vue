<script setup>
import { ref, computed, onMounted } from 'vue'
import { getMemberLevels, getMyMember } from '@/api/member'
import { memberLevelText, discountText } from '@/utils/member'

const info = ref(null)
const levels = ref([])

// 升级进度：累计消费 / 下一等级门槛
const progress = computed(() => {
  if (!info.value) return 0
  const next = info.value.nextThreshold
  if (!next) return 100
  const percent = (info.value.totalSpent / next) * 100
  return Math.min(99, Math.round(percent))
})

onMounted(async () => {
  ;[info.value, levels.value] = await Promise.all([getMyMember(), getMemberLevels()])
})
</script>

<template>
  <div class="container" v-if="info">
    <h2 class="page-title">会员中心</h2>

    <!-- 会员卡片 -->
    <div class="member-card">
      <div class="member-left">
        <div class="avatar">{{ info.username.slice(0, 1).toUpperCase() }}</div>
        <div>
          <div class="member-name">{{ info.nickname || info.username }}</div>
          <div class="member-level">
            <span class="level-badge" :class="'lv' + info.memberLevel">
              {{ memberLevelText(info.memberLevel) }}
            </span>
            <span v-if="info.memberDiscountRate < 1" class="level-discount">
              全场 {{ discountText(info.memberDiscountRate) }}
            </span>
          </div>
        </div>
      </div>
      <div class="member-right">
        <div class="spent-label">累计消费（元）</div>
        <div class="spent-value">{{ info.totalSpent }}</div>
        <div v-if="info.nextThreshold" class="next-hint">
          再消费 <b>¥{{ info.needAmount }}</b> 升级 {{ memberLevelText(info.memberLevel + 1) }}，享
          {{ discountText(levels.find((l) => l.level === info.memberLevel + 1)?.discountRate) }}
        </div>
        <div v-else class="next-hint top-level">🎉 已达最高等级，享受全场最高折扣</div>
      </div>
    </div>

    <!-- 升级进度条 -->
    <div class="page-card progress-card" v-if="info.nextThreshold">
      <div class="progress-head">
        <span>升级进度：{{ info.totalSpent }} / {{ info.nextThreshold }} 元</span>
        <span>距下一等级还差 ¥{{ info.needAmount }}</span>
      </div>
      <el-progress :percentage="progress" :stroke-width="14" color="#ee4d2d" />
    </div>

    <!-- 等级规则 -->
    <div class="page-card">
      <h3 class="section-title">心悦等级权益</h3>
      <el-table :data="levels">
        <el-table-column label="等级" width="140">
          <template #default="{ row }">
            <span class="level-badge" :class="'lv' + row.level">{{ row.levelText }}</span>
          </template>
        </el-table-column>
        <el-table-column label="升级门槛" width="220">
          <template #default="{ row }">累计消费满 ¥{{ row.threshold }}</template>
        </el-table-column>
        <el-table-column label="专属折扣">
          <template #default="{ row }">
            <span class="discount-highlight">{{ row.discountText }}</span>
            <span class="discount-sub">（后续订单享{{ row.discountText }}）</span>
          </template>
        </el-table-column>
      </el-table>
      <p class="rule-tip">说明：按已支付订单累计金额计算等级，支付成功即时升级，升级后从下一笔订单开始享受折扣。</p>
    </div>
  </div>
</template>

<style scoped>
.member-card {
  background: linear-gradient(135deg, #3a3d5c 0%, #232f3e 100%);
  border-radius: 14px;
  color: #fff;
  padding: 30px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18px;
}

.member-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: #ee4d2d;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  font-weight: 800;
}

.member-name {
  font-size: 20px;
  font-weight: 700;
  margin-bottom: 8px;
}

.member-level {
  display: flex;
  align-items: center;
  gap: 10px;
}

.level-badge {
  display: inline-block;
  padding: 3px 12px;
  border-radius: 14px;
  font-size: 13px;
  background: #666;
  color: #fff;
}

.level-badge.lv1 {
  background: #c9a05f;
}

.level-badge.lv2 {
  background: linear-gradient(135deg, #a7844a, #e3c98c);
}

.level-badge.lv3 {
  background: linear-gradient(135deg, #7b2cbf, #e100ff);
}

.level-discount {
  color: #ffd9a8;
  font-size: 14px;
}

.member-right {
  text-align: right;
}

.spent-label {
  color: rgba(255, 255, 255, 0.7);
  font-size: 13px;
}

.spent-value {
  font-size: 30px;
  font-weight: 800;
  margin: 4px 0;
}

.next-hint {
  color: rgba(255, 255, 255, 0.85);
  font-size: 13px;
}

.next-hint.top-level {
  color: #ffd9a8;
}

.progress-card {
  margin-bottom: 18px;
}

.progress-head {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
  color: #666;
  font-size: 14px;
}

.section-title {
  font-size: 16px;
  font-weight: 700;
  margin-bottom: 14px;
}

.discount-highlight {
  color: #ee4d2d;
  font-weight: 700;
  font-size: 18px;
  margin-right: 8px;
}

.discount-sub {
  color: #999;
  font-size: 13px;
}

.rule-tip {
  margin-top: 14px;
  color: #999;
  font-size: 13px;
}
</style>
