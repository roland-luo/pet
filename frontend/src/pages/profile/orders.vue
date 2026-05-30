<template>
  <view class="page orders-page">
    <view class="tab-row">
      <button class="tab-btn" :class="{ active: filter === 'all' }" @tap="filter = 'all'">全部</button>
      <button class="tab-btn" :class="{ active: filter === 'pending' }" @tap="filter = 'pending'">待付款</button>
      <button class="tab-btn" :class="{ active: filter === 'completed' }" @tap="filter = 'completed'">已完成</button>
    </view>

    <view v-if="orders.length" class="order-list">
      <view v-for="order in orders" :key="order.id" class="order-card soft-card">
        <view class="order-head">
          <text class="status">{{ orderStatusLabels[order.status] }}</text>
          <text class="time">{{ formatFullDate(order.createdAt) }}</text>
        </view>
        <view v-for="item in order.items" :key="item.productId" class="order-item">
          <image class="image" mode="aspectFill" :src="item.image" />
          <view class="item-info">
            <text class="name">{{ item.name }}</text>
            <text class="muted">x{{ item.quantity }}</text>
          </view>
          <text class="price">{{ formatCurrency(item.price * item.quantity) }}</text>
        </view>
        <view class="order-foot">
          <text>合计 {{ formatCurrency(order.total) }}</text>
          <view class="order-actions">
            <button v-if="order.status === 'pending'" class="pay-btn" @tap="pay(order.id)">模拟付款</button>
            <button class="delete-btn" @tap="remove(order.id)">删除</button>
          </view>
        </view>
      </view>
    </view>

    <view v-else class="empty-wrap">
      <u-empty mode="order" text="还没有相关订单" />
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed, ref } from "vue";
import { onShow } from "@dcloudio/uni-app";
import { completeOrder, deleteOrder, loadOrders, petState } from "@/store/pet";
import { orderStatusLabels, type OrderStatus } from "@/types/domain";
import { formatCurrency, formatFullDate } from "@/utils/format";

type OrderFilter = "all" | OrderStatus;

const filter = ref<OrderFilter>("all");
const orders = computed(() => {
  if (filter.value === "all") return petState.orders;
  return petState.orders.filter((order) => order.status === filter.value);
});

onShow(() => {
  void loadOrders();
});

async function pay(orderId: string) {
  await completeOrder(orderId);
  uni.showToast({ title: "已完成模拟付款", icon: "success" });
}

function remove(orderId: string) {
  uni.showModal({
    title: "删除订单",
    content: "确认删除该模拟订单吗？",
    confirmColor: "#DD524D",
    success: async (res) => {
      if (res.confirm) {
        await deleteOrder(orderId);
      }
    },
  });
}
</script>

<style scoped lang="scss">
.tab-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  column-gap: 8rpx;
  margin-bottom: 24rpx;
  padding: 8rpx;
  border-radius: 999rpx;
  background: rgba(255, 255, 255, 0.82);
}

.tab-btn {
  height: 64rpx;
  border-radius: 999rpx;
  color: #8a7566;
  font-size: 26rpx;
  font-weight: 800;
}

.tab-btn.active {
  color: #ffffff;
  background: #65c6a4;
}

.order-card {
  margin-bottom: 18rpx;
  padding: 24rpx;
}

.order-head,
.order-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.status {
  color: #ff8a1c;
  font-size: 28rpx;
  font-weight: 900;
}

.time {
  color: #8a7566;
  font-size: 23rpx;
}

.order-item {
  display: flex;
  align-items: center;
  margin-top: 20rpx;
}

.image {
  width: 120rpx;
  height: 120rpx;
  border-radius: 16rpx;
  background: #f4f8f2;
}

.item-info {
  flex: 1;
  min-width: 0;
  margin-left: 16rpx;
}

.name {
  display: -webkit-box;
  overflow: hidden;
  color: #2f2a25;
  font-size: 27rpx;
  font-weight: 850;
  line-height: 1.35;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.price {
  color: #2f2a25;
  font-size: 27rpx;
  font-weight: 900;
}

.order-foot {
  margin-top: 22rpx;
  padding-top: 18rpx;
  border-top: 1rpx solid #f2e2d2;
  color: #ff7a00;
  font-size: 29rpx;
  font-weight: 950;
}

.order-actions {
  display: flex;
}

.pay-btn,
.delete-btn {
  height: 56rpx;
  padding: 0 22rpx;
  border-radius: 999rpx;
  font-size: 24rpx;
  font-weight: 800;
}

.pay-btn {
  color: #ffffff;
  background: #ff8a1c;
}

.delete-btn {
  margin-left: 12rpx;
  color: #dd524d;
  background: #fff0ef;
}

.empty-wrap {
  display: flex;
  min-height: 70vh;
  align-items: center;
  justify-content: center;
}
</style>
