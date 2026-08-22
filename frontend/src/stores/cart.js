import { defineStore } from 'pinia'
import { getCart } from '@/api/cart'

/**
 * 购物车状态：仅维护角标数量，明细在页面内拉取
 */
export const useCartStore = defineStore('cart', {
  state: () => ({
    count: 0,
  }),

  actions: {
    async refresh() {
      try {
        const data = await getCart()
        this.count = data.totalCount || 0
      } catch {
        this.count = 0
      }
    },
    add(n = 1) {
      this.count += n
    },
    reset() {
      this.count = 0
    },
  },
})
