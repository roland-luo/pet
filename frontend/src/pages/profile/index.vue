<template>
  <view class="page profile-page">
    <view class="profile-card">
      <image class="avatar" mode="aspectFill" :src="petState.user.avatar" @tap="chooseAvatar" />
      <view class="profile-info">
        <view v-if="editing" class="edit-box">
          <input v-model.trim="draftName" class="name-input" maxlength="18" placeholder="输入昵称" />
          <input v-model.trim="draftBio" class="bio-input" maxlength="40" placeholder="输入个人签名" />
        </view>
        <view v-else>
          <text class="nickname">{{ petState.user.nickname }}</text>
          <text class="bio">{{ petState.user.bio }}</text>
        </view>
      </view>
      <button class="edit-btn" @tap="toggleEdit">
        <u-icon :name="editing ? 'checkmark' : 'edit-pen'" color="#FFFFFF" size="30" />
      </button>
    </view>

    <view class="stats soft-card">
      <view class="stat-item" @tap="go('/pages/profile/posts')">
        <text class="stat-num">{{ mineCount }}</text>
        <text class="stat-label">我的发布</text>
      </view>
      <view class="stat-item" @tap="go('/pages/profile/favorites')">
        <text class="stat-num">{{ favoriteCount }}</text>
        <text class="stat-label">我的收藏</text>
      </view>
      <view class="stat-item" @tap="goCart">
        <text class="stat-num">{{ cartCount }}</text>
        <text class="stat-label">购物车</text>
      </view>
      <view class="stat-item" @tap="go('/pages/profile/orders')">
        <text class="stat-num">{{ petState.orders.length }}</text>
        <text class="stat-label">订单</text>
      </view>
    </view>

    <view class="menu soft-card">
      <button v-for="item in menus" :key="item.title" class="menu-row" @tap="openMenu(item)">
        <view class="menu-left">
          <view class="menu-icon" :class="item.tone">
            <u-icon :name="item.icon" size="34" color="#FFFFFF" />
          </view>
          <text>{{ item.title }}</text>
        </view>
        <u-icon name="arrow-right" color="#B8A697" size="28" />
      </button>
    </view>

    <view class="section-title">
      <text>近期护理提醒</text>
      <button class="plain-link" @tap="go('/pages/profile/pets')">管理</button>
    </view>
    <view v-if="upcomingReminders.length" class="reminder-preview soft-card">
      <view v-for="reminder in upcomingReminders" :key="reminder.id" class="reminder-row">
        <view class="reminder-dot" />
        <view class="reminder-info">
          <text class="reminder-title">{{ reminder.title }}</text>
          <text class="reminder-meta">{{ reminderTypeLabels[reminder.type] }} · {{ reminder.date }}</text>
        </view>
      </view>
    </view>
    <view v-else class="empty-mini soft-card">
      <text>暂无待办提醒，可以给宠物添加驱虫、疫苗或洗澡计划。</text>
    </view>

    <view class="section-title">
      <text>最近订单</text>
      <button class="plain-link" @tap="go('/pages/profile/orders')">全部</button>
    </view>
    <view v-if="petState.orders.length" class="order-preview soft-card">
      <view class="order-head">
        <text>{{ orderStatusLabels[petState.orders[0].status] }}</text>
        <text class="muted">{{ formatFullDate(petState.orders[0].createdAt) }}</text>
      </view>
      <view class="preview-products">
        <image
          v-for="item in petState.orders[0].items.slice(0, 3)"
          :key="item.productId"
          class="preview-image"
          mode="aspectFill"
          :src="item.image"
        />
      </view>
      <view class="order-total">
        <text>共 {{ petState.orders[0].items.length }} 件</text>
        <text>{{ formatCurrency(petState.orders[0].total) }}</text>
      </view>
    </view>
    <view v-else class="empty-mini soft-card">
      <text>还没有模拟订单，去商城挑点好物吧。</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed, ref } from "vue";
import { onShow } from "@dcloudio/uni-app";
import {
  getCartCount,
  getFavoritePosts,
  getFavoriteProducts,
  getMinePosts,
  getUpcomingReminders,
  loadCart,
  loadFavorites,
  loadMyPosts,
  loadOrders,
  loadProfile,
  loadReminders,
  petState,
  updateUser,
} from "@/store/pet";
import { orderStatusLabels, reminderTypeLabels } from "@/types/domain";
import { formatCurrency, formatFullDate } from "@/utils/format";

interface MenuItem {
  title: string;
  icon: string;
  tone: string;
  url?: string;
  tab?: string;
}

const editing = ref(false);
const draftName = ref("");
const draftBio = ref("");

const mineCount = computed(() => getMinePosts().length);
const favoriteCount = computed(() => getFavoritePosts().length + getFavoriteProducts().length);
const cartCount = computed(() => getCartCount());
const upcomingReminders = computed(() => getUpcomingReminders(3));

const menus: MenuItem[] = [
  { title: "我的发布", icon: "file-text", tone: "orange", url: "/pages/profile/posts" },
  { title: "我的收藏", icon: "heart", tone: "mint", url: "/pages/profile/favorites" },
  { title: "宠物档案与提醒", icon: "calendar", tone: "orange", url: "/pages/profile/pets" },
  { title: "我的购物车", icon: "shopping-cart", tone: "dark", tab: "/pages/cart/index" },
  { title: "我的订单", icon: "order", tone: "orange", url: "/pages/profile/orders" },
  { title: "设置", icon: "setting", tone: "mint", url: "/pages/profile/settings" },
];

onShow(async () => {
  await Promise.all([loadProfile(), loadMyPosts(), loadFavorites(), loadCart(), loadOrders(), loadReminders()]);
  draftName.value = petState.user.nickname;
  draftBio.value = petState.user.bio;
});

async function toggleEdit() {
  if (!editing.value) {
    draftName.value = petState.user.nickname;
    draftBio.value = petState.user.bio;
    editing.value = true;
    return;
  }

  if (!draftName.value) {
    uni.showToast({ title: "昵称不能为空", icon: "none" });
    return;
  }

  const profile = await updateUser({
    nickname: draftName.value,
    bio: draftBio.value || "记录陪伴，也认真照顾每一个小生命。",
  });
  if (!profile) return;
  editing.value = false;
  uni.showToast({ title: "资料已保存", icon: "success" });
}

function chooseAvatar() {
  uni.chooseImage({
    count: 1,
    sizeType: ["compressed"],
    sourceType: ["album", "camera"],
    success: async (res) => {
      const profile = await updateUser({ avatar: res.tempFilePaths[0] });
      if (!profile) return;
      uni.showToast({ title: "头像已更新", icon: "success" });
    },
  });
}

function openMenu(item: MenuItem) {
  if (item.tab) {
    uni.switchTab({ url: item.tab });
    return;
  }
  if (item.url) {
    go(item.url);
  }
}

function go(url: string) {
  uni.navigateTo({ url });
}

function goCart() {
  uni.switchTab({ url: "/pages/cart/index" });
}
</script>

<style scoped lang="scss">
.profile-card {
  display: flex;
  align-items: center;
  min-height: 230rpx;
  padding: 30rpx;
  border-radius: 26rpx;
  color: #ffffff;
  background: linear-gradient(135deg, #ff8a1c, #65c6a4);
  box-shadow: 0 18rpx 42rpx rgba(92, 65, 38, 0.12);
}

.avatar {
  width: 128rpx;
  height: 128rpx;
  flex: 0 0 128rpx;
  border: 6rpx solid rgba(255, 255, 255, 0.65);
  border-radius: 50%;
  background: #ffffff;
}

.profile-info {
  flex: 1;
  min-width: 0;
  margin-left: 24rpx;
}

.nickname {
  display: block;
  font-size: 40rpx;
  font-weight: 900;
}

.bio {
  display: block;
  margin-top: 12rpx;
  color: rgba(255, 255, 255, 0.86);
  font-size: 25rpx;
  line-height: 1.45;
}

.edit-box {
  display: flex;
  flex-direction: column;
}

.name-input,
.bio-input {
  width: 100%;
  height: 62rpx;
  padding: 0 18rpx;
  border-radius: 999rpx;
  color: #2f2a25;
  background: rgba(255, 255, 255, 0.92);
}

.bio-input {
  margin-top: 12rpx;
  font-size: 24rpx;
}

.edit-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 70rpx;
  height: 70rpx;
  margin-left: 14rpx;
  border-radius: 50%;
  background: rgba(47, 42, 37, 0.24);
}

.stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  margin-top: 22rpx;
  padding: 24rpx 10rpx;
}

.stat-item {
  display: flex;
  align-items: center;
  flex-direction: column;
}

.stat-num {
  color: #2f2a25;
  font-size: 34rpx;
  font-weight: 950;
}

.stat-label {
  margin-top: 8rpx;
  color: #8a7566;
  font-size: 22rpx;
}

.menu {
  margin-top: 24rpx;
  padding: 8rpx 24rpx;
}

.menu-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 94rpx;
  border-bottom: 1rpx solid #f2e2d2;
}

.menu-row:last-child {
  border-bottom: 0;
}

.menu-left {
  display: flex;
  align-items: center;
  color: #2f2a25;
  font-size: 28rpx;
  font-weight: 800;
}

.menu-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 58rpx;
  height: 58rpx;
  margin-right: 18rpx;
  border-radius: 18rpx;
}

.menu-icon.orange {
  background: #ff8a1c;
}

.menu-icon.mint {
  background: #65c6a4;
}

.menu-icon.dark {
  background: #2f2a25;
}

.plain-link {
  color: #ff8a1c;
  font-size: 24rpx;
  font-weight: 800;
}

.order-preview {
  padding: 24rpx;
}

.reminder-preview {
  padding: 8rpx 24rpx;
}

.reminder-row {
  display: flex;
  align-items: center;
  min-height: 92rpx;
  border-bottom: 1rpx solid #f2e2d2;
}

.reminder-row:last-child {
  border-bottom: 0;
}

.reminder-dot {
  width: 18rpx;
  height: 18rpx;
  margin-right: 18rpx;
  border-radius: 50%;
  background: #ff8a1c;
}

.reminder-info {
  display: flex;
  min-width: 0;
  flex: 1;
  flex-direction: column;
}

.reminder-title {
  color: #2f2a25;
  font-size: 28rpx;
  font-weight: 850;
}

.reminder-meta {
  margin-top: 8rpx;
  color: #8a7566;
  font-size: 23rpx;
}

.order-head,
.order-total {
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #2f2a25;
  font-size: 26rpx;
  font-weight: 800;
}

.preview-products {
  display: flex;
  margin-top: 18rpx;
}

.preview-image {
  width: 118rpx;
  height: 118rpx;
  margin-right: 14rpx;
  border-radius: 16rpx;
  background: #f4f8f2;
}

.order-total {
  margin-top: 18rpx;
  color: #ff7a00;
}

.empty-mini {
  padding: 28rpx;
  color: #8a7566;
  font-size: 26rpx;
  line-height: 1.5;
}
</style>
