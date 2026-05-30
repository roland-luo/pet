<template>
  <view class="page cart-page">
    <view v-if="lines.length" class="cart-list">
      <view v-for="line in lines" :key="line.productId" class="cart-card soft-card">
        <button class="select-btn" :class="{ active: line.selected }" @tap="toggle(line.productId)">
          <u-icon v-if="line.selected" name="checkmark" color="#FFFFFF" size="26" />
        </button>
        <image class="cart-image" mode="aspectFill" :src="line.product.image" @tap="goDetail(line.productId)" />
        <view class="cart-info">
          <text class="name" @tap="goDetail(line.productId)">{{ line.product.name }}</text>
          <text class="desc">{{ line.product.tags.join(" · ") }}</text>
          <view class="price-line">
            <text class="price">{{ formatCurrency(line.product.price) }}</text>
            <view class="quantity-control">
              <button class="quantity-btn" @tap="changeQuantity(line.productId, line.quantity - 1)">
                <u-icon name="minus" size="24" color="#8A7566" />
              </button>
              <text class="quantity">{{ line.quantity }}</text>
              <button class="quantity-btn" @tap="changeQuantity(line.productId, line.quantity + 1)">
                <u-icon name="plus" size="24" color="#8A7566" />
              </button>
            </view>
          </view>
        </view>
        <button class="remove-btn" @tap="removeOne(line.productId)">
          <u-icon name="trash" size="30" color="#DD524D" />
        </button>
      </view>
    </view>

    <view v-else class="empty-wrap">
      <u-empty mode="car" text="购物车还是空的" />
      <button class="primary-btn go-shop" @tap="goShop">去商城看看</button>
    </view>

    <view v-if="lines.length" class="bottom-bar safe-bottom">
      <button class="all-select" @tap="toggleAll">
        <view class="select-btn small" :class="{ active: allSelected }">
          <u-icon v-if="allSelected" name="checkmark" color="#FFFFFF" size="22" />
        </view>
        <text>全选</text>
      </button>
      <button class="delete-selected" @tap="removeSelected">删除</button>
      <view class="summary">
        <text class="summary-label">合计</text>
        <text class="summary-price">{{ formatCurrency(total) }}</text>
      </view>
      <button class="checkout-btn" @tap="checkout">结算</button>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed } from "vue";
import { onShow } from "@dcloudio/uni-app";
import {
  checkoutSelected,
  getCartLines,
  loadCart,
  removeCartItems,
  toggleCartAll,
  toggleCartItem,
  updateCartQuantity,
} from "@/store/pet";
import { formatCurrency } from "@/utils/format";

const lines = computed(() => getCartLines());
const selectedLines = computed(() => lines.value.filter((line) => line.selected));
const allSelected = computed(() => lines.value.length > 0 && selectedLines.value.length === lines.value.length);
const total = computed(() => selectedLines.value.reduce((sum, line) => sum + line.subtotal, 0));

onShow(() => {
  void loadCart();
});

async function toggle(productId: string) {
  await toggleCartItem(productId);
}

async function toggleAll() {
  await toggleCartAll(!allSelected.value);
}

async function changeQuantity(productId: string, quantity: number) {
  await updateCartQuantity(productId, quantity);
}

function removeOne(productId: string) {
  uni.showModal({
    title: "移除商品",
    content: "确认从购物车移除该商品吗？",
    confirmColor: "#DD524D",
    success: async (res) => {
      if (res.confirm) {
        await removeCartItems([productId]);
      }
    },
  });
}

function removeSelected() {
  const ids = selectedLines.value.map((line) => line.productId);
  if (!ids.length) {
    uni.showToast({ title: "请选择商品", icon: "none" });
    return;
  }

  uni.showModal({
    title: "删除所选",
    content: `确认删除 ${ids.length} 件商品吗？`,
    confirmColor: "#DD524D",
    success: async (res) => {
      if (res.confirm) {
        await removeCartItems(ids);
      }
    },
  });
}

async function checkout() {
  const order = await checkoutSelected();
  if (!order) {
    uni.showToast({ title: "请选择商品", icon: "none" });
    return;
  }

  uni.showModal({
    title: "模拟订单已生成",
    content: "无真实支付流程，可在我的订单中查看并模拟完成付款。",
    confirmText: "查看订单",
    success: (res) => {
      if (res.confirm) {
        uni.navigateTo({ url: "/pages/profile/orders" });
      }
    },
  });
}

function goShop() {
  uni.switchTab({ url: "/pages/shop/index" });
}

function goDetail(productId: string) {
  uni.navigateTo({ url: `/pages/shop/detail?id=${productId}` });
}
</script>

<style scoped lang="scss">
.cart-page {
  padding-bottom: 190rpx;
}

.cart-list {
  display: flex;
  flex-direction: column;
}

.cart-card {
  position: relative;
  display: flex;
  align-items: center;
  margin-bottom: 18rpx;
  padding: 18rpx;
}

.select-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 42rpx;
  height: 42rpx;
  flex: 0 0 42rpx;
  border: 2rpx solid #e7cfb8;
  border-radius: 50%;
  background: #ffffff;
}

.select-btn.active {
  border-color: #65c6a4;
  background: #65c6a4;
}

.select-btn.small {
  width: 36rpx;
  height: 36rpx;
  flex-basis: 36rpx;
}

.cart-image {
  width: 166rpx;
  height: 166rpx;
  margin-left: 18rpx;
  border-radius: 16rpx;
  background: #f4f8f2;
}

.cart-info {
  flex: 1;
  min-width: 0;
  margin-left: 18rpx;
  padding-right: 38rpx;
}

.name {
  display: -webkit-box;
  overflow: hidden;
  color: #2f2a25;
  font-size: 29rpx;
  font-weight: 850;
  line-height: 1.35;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.desc {
  display: block;
  margin-top: 8rpx;
  color: #8a7566;
  font-size: 23rpx;
}

.price-line {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 18rpx;
}

.price {
  color: #ff7a00;
  font-size: 31rpx;
  font-weight: 900;
}

.quantity-control {
  display: flex;
  align-items: center;
  padding: 6rpx;
  border-radius: 999rpx;
  background: #f8f0e7;
}

.quantity-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 44rpx;
  height: 44rpx;
  border-radius: 50%;
  background: #ffffff;
}

.quantity {
  width: 52rpx;
  text-align: center;
  color: #2f2a25;
  font-size: 26rpx;
  font-weight: 800;
}

.remove-btn {
  position: absolute;
  top: 16rpx;
  right: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 48rpx;
  height: 48rpx;
  border-radius: 50%;
  background: #fff0ef;
}

.empty-wrap {
  display: flex;
  min-height: 70vh;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.go-shop {
  width: 300rpx;
  margin-top: 36rpx;
}

.bottom-bar {
  position: fixed;
  right: 0;
  bottom: 0;
  left: 0;
  display: grid;
  grid-template-columns: 120rpx 86rpx 1fr 180rpx;
  column-gap: 12rpx;
  align-items: center;
  padding: 18rpx 24rpx;
  background: rgba(255, 255, 255, 0.96);
  box-shadow: 0 -12rpx 30rpx rgba(92, 65, 38, 0.08);
}

.all-select {
  display: flex;
  align-items: center;
  color: #6e5d50;
  font-size: 25rpx;
  font-weight: 700;
}

.all-select text {
  margin-left: 8rpx;
}

.delete-selected {
  color: #dd524d;
  font-size: 25rpx;
  font-weight: 800;
}

.summary {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  justify-content: center;
  min-width: 0;
}

.summary-label {
  color: #8a7566;
  font-size: 22rpx;
}

.summary-price {
  margin-top: 4rpx;
  color: #ff7a00;
  font-size: 34rpx;
  font-weight: 950;
}

.checkout-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 78rpx;
  border-radius: 999rpx;
  color: #ffffff;
  background: #ff8a1c;
  font-size: 28rpx;
  font-weight: 900;
}
</style>
