<script setup>
defineProps({
  product: {
    type: Object,
    required: true,
  },
})
</script>

<template>
  <router-link :to="`/product/${product.id}`" class="product-card">
    <div class="cover">
      <img :src="product.image" :alt="product.name" loading="lazy" />
      <span v-if="product.stock === 0" class="sold-out">已售罄</span>
    </div>
    <div class="info">
      <div class="name">{{ product.name }}</div>
      <div class="desc">{{ product.description }}</div>
      <div class="bottom">
        <span class="price">{{ product.price }}</span>
        <span class="stock">库存 {{ product.stock }}</span>
      </div>
    </div>
  </router-link>
</template>

<style scoped>
.product-card {
  background: #fff;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
  transition: transform 0.2s, box-shadow 0.2s;
  display: block;
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
}

.cover {
  position: relative;
  aspect-ratio: 1;
  overflow: hidden;
  background: #f0f1f2;
}

.cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.sold-out {
  position: absolute;
  top: 8px;
  right: 8px;
  background: rgba(0, 0, 0, 0.6);
  color: #fff;
  font-size: 12px;
  padding: 3px 8px;
  border-radius: 4px;
}

.info {
  padding: 12px;
}

.name {
  font-size: 15px;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.desc {
  font-size: 12px;
  color: #999;
  margin: 6px 0 10px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 34px;
}

.bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.price {
  font-size: 20px;
}

.stock {
  font-size: 12px;
  color: #bbb;
}
</style>
