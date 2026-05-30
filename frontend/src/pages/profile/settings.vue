<template>
  <view class="page settings-page">
    <view class="settings-card soft-card">
      <view class="setting-row">
        <view>
          <text class="setting-title">后端联调模式</text>
          <text class="setting-desc">社区、商城、个人中心数据来自 Spring Boot 接口，当前无登录，统一使用默认用户。</text>
        </view>
      </view>
      <view class="setting-row">
        <view>
          <text class="setting-title">本地保留内容</text>
          <text class="setting-desc">仅保留发帖草稿和图片临时路径，业务数据以 MySQL 中的接口数据为准。</text>
        </view>
      </view>
    </view>

    <view class="settings-card soft-card">
      <button class="setting-link" @tap="showHelp">
        <text>使用帮助</text>
        <u-icon name="arrow-right" color="#B8A697" size="28" />
      </button>
      <button class="setting-link" @tap="showAbout">
        <text>关于我们</text>
        <u-icon name="arrow-right" color="#B8A697" size="28" />
      </button>
    </view>

    <button class="danger-btn clear-btn" @tap="clearCache">清空草稿并刷新</button>
  </view>
</template>

<script setup lang="ts">
import { resetLocalData } from "@/store/pet";

function showHelp() {
  uni.showModal({
    title: "使用帮助",
    content: "可在社区发布图文帖子与回复，管理宠物档案和护理提醒，也能在商城加入购物车并生成模拟订单。当前版本不包含真实登录和支付。",
    showCancel: false,
  });
}

function showAbout() {
  uni.showModal({
    title: "关于暖宠星球",
    content: "一个温馨治愈的宠物社区与商城小程序原型，当前版本正在进行前后端联调。",
    showCancel: false,
  });
}

function clearCache() {
  uni.showModal({
    title: "清空草稿并刷新",
    content: "将清空本地发帖草稿，并重新从后端接口读取最新数据。",
    confirmColor: "#DD524D",
    success: async (res) => {
      if (!res.confirm) return;
      await resetLocalData();
      uni.showToast({ title: "已刷新", icon: "success" });
      setTimeout(() => {
        uni.reLaunch({ url: "/pages/community/index" });
      }, 400);
    },
  });
}
</script>

<style scoped lang="scss">
.settings-card {
  margin-bottom: 22rpx;
  padding: 8rpx 24rpx;
}

.setting-row {
  padding: 24rpx 0;
  border-bottom: 1rpx solid #f2e2d2;
}

.setting-row:last-child {
  border-bottom: 0;
}

.setting-title {
  display: block;
  color: #2f2a25;
  font-size: 30rpx;
  font-weight: 850;
}

.setting-desc {
  display: block;
  margin-top: 10rpx;
  color: #8a7566;
  font-size: 25rpx;
  line-height: 1.55;
}

.setting-link {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 96rpx;
  border-bottom: 1rpx solid #f2e2d2;
  color: #2f2a25;
  font-size: 29rpx;
  font-weight: 800;
}

.setting-link:last-child {
  border-bottom: 0;
}

.clear-btn {
  margin-top: 40rpx;
}
</style>
