<template>
  <view v-if="product" class="page detail-page">
    <image class="hero-image" mode="aspectFill" :src="product.image" />

    <view class="product-panel soft-card">
      <view class="title-row">
        <view class="title-copy">
          <text class="product-name">{{ product.name }}</text>
          <text class="product-desc">{{ product.desc }}</text>
        </view>
        <button class="favorite-btn" @tap="favorite">
          <u-icon :name="favoriteActive ? 'heart-fill' : 'heart'" size="38" :color="favoriteActive ? '#FF6B81' : '#8A7566'" />
        </button>
      </view>

      <view class="price-row">
        <text class="price">{{ formatCurrency(product.price) }}</text>
        <text class="sales">已售 {{ product.sales }} · 库存 {{ product.stock }}</text>
      </view>

      <view class="tag-row">
        <text v-for="tag in product.tags" :key="tag" class="tag">{{ tag }}</text>
      </view>
    </view>

    <view class="section-title">
      <text>商品参数</text>
    </view>
    <view class="params soft-card">
      <view v-for="param in product.params" :key="param.label" class="param-row">
        <text class="param-label">{{ param.label }}</text>
        <text class="param-value">{{ param.value }}</text>
      </view>
    </view>

    <view class="section-title">
      <text>购买数量</text>
    </view>
    <view class="quantity-panel soft-card">
      <button class="quantity-btn" @tap="changeQuantity(-1)">
        <u-icon name="minus" size="28" color="#8A7566" />
      </button>
      <text class="quantity">{{ quantity }}</text>
      <button class="quantity-btn" @tap="changeQuantity(1)">
        <u-icon name="plus" size="28" color="#8A7566" />
      </button>
    </view>

    <view class="bottom-bar safe-bottom">
      <button class="ghost-btn" @tap="add">
        <u-icon name="shopping-cart" color="#3F7F68" size="32" />
        <text>加入购物车</text>
      </button>
      <button class="primary-btn" @tap="buy">立即购买</button>
    </view>
  </view>

  <view v-else-if="loading" class="page not-found">
    <u-loading-icon mode="circle" color="#FF8A1C" size="36" />
  </view>

  <view v-else class="page not-found">
    <u-empty mode="data" text="商品不存在" />
  </view>
</template>

<script setup lang="ts">
import { computed, ref } from "vue";
import { onLoad, onShow } from "@dcloudio/uni-app";
import { addToCart, buyNow, getProductById, isProductFavorite, loadProductDetail, toggleProductFavorite } from "@/store/pet";
import { formatCurrency } from "@/utils/format";

const id = ref("");
const quantity = ref(1);
const loading = ref(false);
const product = computed(() => getProductById(id.value));
const favoriteActive = computed(() => (product.value ? isProductFavorite(product.value.id) : false));

onLoad(async (query) => {
  id.value = typeof query?.id === "string" ? query.id : "";
  if (id.value) {
    loading.value = true;
    await loadProductDetail(id.value);
    loading.value = false;
  }
});

onShow(() => {
  quantity.value = Math.max(1, quantity.value);
});

function changeQuantity(delta: number) {
  if (!product.value) return;
  quantity.value = Math.max(1, Math.min(product.value.stock, quantity.value + delta));
}

async function favorite() {
  if (!product.value) return;
  await toggleProductFavorite(product.value.id);
}

async function add() {
  if (!product.value) return;
  await addToCart(product.value.id, quantity.value);
  uni.showToast({ title: "已加入购物车", icon: "success" });
}

async function buy() {
  if (!product.value) return;
  const order = await buyNow(product.value.id, quantity.value);
  if (!order) return;
  uni.showToast({ title: "已生成订单", icon: "success" });
  setTimeout(() => {
    uni.navigateTo({ url: "/pages/profile/orders" });
  }, 450);
}
</script>

<style scoped lang="scss">
.detail-page {
  padding-bottom: 190rpx;
}

.hero-image {
  width: 100%;
  height: 560rpx;
  border-radius: 24rpx;
  background: #f4f8f2;
}

.product-panel {
  margin-top: 22rpx;
  padding: 28rpx;
}

.title-row {
  display: flex;
  align-items: flex-start;
}

.title-copy {
  flex: 1;
  min-width: 0;
}

.product-name {
  display: block;
  color: #2f2a25;
  font-size: 40rpx;
  font-weight: 900;
  line-height: 1.28;
}

.product-desc {
  display: block;
  margin-top: 12rpx;
  color: #8a7566;
  font-size: 26rpx;
  line-height: 1.55;
}

.favorite-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 76rpx;
  height: 76rpx;
  margin-left: 18rpx;
  border-radius: 50%;
  background: #f8f0e7;
}

.price-row {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-top: 24rpx;
}

.price {
  color: #ff7a00;
  font-size: 44rpx;
  font-weight: 950;
}

.sales {
  color: #b08f78;
  font-size: 24rpx;
}

.tag-row {
  display: flex;
  flex-wrap: wrap;
  margin-top: 18rpx;
}

.tag {
  margin-right: 10rpx;
  margin-bottom: 8rpx;
  padding: 8rpx 16rpx;
  border-radius: 999rpx;
  color: #3f7f68;
  background: #e7f7ef;
  font-size: 23rpx;
  font-weight: 800;
}

.params {
  padding: 4rpx 26rpx;
}

.param-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 82rpx;
  border-bottom: 1rpx solid #f2e2d2;
}

.param-row:last-child {
  border-bottom: 0;
}

.param-label {
  color: #8a7566;
  font-size: 26rpx;
}

.param-value {
  color: #2f2a25;
  font-size: 27rpx;
  font-weight: 800;
}

.quantity-panel {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 250rpx;
  padding: 12rpx;
}

.quantity-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 62rpx;
  height: 62rpx;
  border-radius: 50%;
  background: #f8f0e7;
}

.quantity {
  color: #2f2a25;
  font-size: 32rpx;
  font-weight: 900;
}

.bottom-bar {
  position: fixed;
  right: 0;
  bottom: 0;
  left: 0;
  display: grid;
  grid-template-columns: 1fr 1fr;
  column-gap: 18rpx;
  padding: 18rpx 24rpx;
  background: rgba(255, 255, 255, 0.96);
  box-shadow: 0 -12rpx 30rpx rgba(92, 65, 38, 0.08);
}

.ghost-btn text {
  margin-left: 8rpx;
}

.not-found {
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
