<template>
  <view class="page favorite-page">
    <view class="tab-row">
      <button class="tab-btn" :class="{ active: tab === 'posts' }" @tap="tab = 'posts'">帖子</button>
      <button class="tab-btn" :class="{ active: tab === 'products' }" @tap="tab = 'products'">商品</button>
    </view>

    <view v-if="tab === 'posts'">
      <view v-if="favoritePosts.length" class="list">
        <view v-for="post in favoritePosts" :key="post.id" class="post-row soft-card" @tap="goPost(post.id)">
          <image class="cover" mode="aspectFill" :src="post.images[0]" />
          <view class="info">
            <text class="category">{{ postCategoryLabels[post.category] }}</text>
            <text class="title">{{ post.title }}</text>
            <text class="meta">{{ post.authorName }} · {{ formatDateTime(post.createdAt) }}</text>
            <button class="remove" @tap.stop="removePost(post.id)">取消收藏</button>
          </view>
        </view>
      </view>
      <view v-else class="empty-wrap">
        <u-empty mode="favor" text="还没有收藏帖子" />
      </view>
    </view>

    <view v-else>
      <view v-if="favoriteProducts.length" class="product-grid">
        <view v-for="product in favoriteProducts" :key="product.id" class="product-card soft-card" @tap="goProduct(product.id)">
          <image class="product-image" mode="aspectFill" :src="product.image" />
          <view class="product-body">
            <text class="product-name">{{ product.name }}</text>
            <view class="product-line">
              <text class="price">{{ formatCurrency(product.price) }}</text>
              <button class="cart-btn" @tap.stop="add(product.id)">加购</button>
            </view>
            <button class="remove product-remove" @tap.stop="removeProduct(product.id)">取消收藏</button>
          </view>
        </view>
      </view>
      <view v-else class="empty-wrap">
        <u-empty mode="favor" text="还没有收藏商品" />
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed, ref } from "vue";
import { onShow } from "@dcloudio/uni-app";
import {
  addToCart,
  getFavoritePosts,
  getFavoriteProducts,
  loadFavorites,
  togglePostFavorite,
  toggleProductFavorite,
} from "@/store/pet";
import { postCategoryLabels } from "@/types/domain";
import { formatCurrency, formatDateTime } from "@/utils/format";

const tab = ref<"posts" | "products">("posts");
const favoritePosts = computed(() => getFavoritePosts());
const favoriteProducts = computed(() => getFavoriteProducts());

onShow(() => {
  void loadFavorites();
});

function goPost(id: string) {
  uni.navigateTo({ url: `/pages/post/detail?id=${id}` });
}

function goProduct(id: string) {
  uni.navigateTo({ url: `/pages/shop/detail?id=${id}` });
}

async function removePost(id: string) {
  await togglePostFavorite(id);
}

async function removeProduct(id: string) {
  await toggleProductFavorite(id);
}

async function add(id: string) {
  await addToCart(id);
  uni.showToast({ title: "已加入购物车", icon: "success" });
}
</script>

<style scoped lang="scss">
.tab-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  column-gap: 10rpx;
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
  background: #ff8a1c;
}

.post-row {
  display: flex;
  margin-bottom: 18rpx;
  padding: 18rpx;
}

.cover {
  width: 174rpx;
  height: 174rpx;
  flex: 0 0 174rpx;
  border-radius: 16rpx;
  background: #f4f8f2;
}

.info {
  flex: 1;
  min-width: 0;
  margin-left: 18rpx;
}

.category {
  color: #3f7f68;
  font-size: 23rpx;
  font-weight: 800;
}

.title {
  display: -webkit-box;
  margin-top: 8rpx;
  overflow: hidden;
  color: #2f2a25;
  font-size: 30rpx;
  font-weight: 850;
  line-height: 1.35;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.meta {
  display: block;
  margin-top: 10rpx;
  color: #8a7566;
  font-size: 23rpx;
}

.remove {
  height: 52rpx;
  margin-top: 14rpx;
  padding: 0 24rpx;
  border-radius: 999rpx;
  color: #dd524d;
  background: #fff0ef;
  font-size: 24rpx;
  font-weight: 800;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18rpx;
}

.product-card {
  overflow: hidden;
}

.product-image {
  width: 100%;
  height: 230rpx;
  background: #f4f8f2;
}

.product-body {
  padding: 18rpx;
}

.product-name {
  display: -webkit-box;
  min-height: 74rpx;
  overflow: hidden;
  color: #2f2a25;
  font-size: 28rpx;
  font-weight: 850;
  line-height: 1.35;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.product-line {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 14rpx;
}

.price {
  color: #ff7a00;
  font-size: 31rpx;
  font-weight: 900;
}

.cart-btn {
  height: 52rpx;
  padding: 0 22rpx;
  border-radius: 999rpx;
  color: #ffffff;
  background: #65c6a4;
  font-size: 23rpx;
  font-weight: 800;
}

.product-remove {
  width: 100%;
}

.empty-wrap {
  display: flex;
  min-height: 70vh;
  align-items: center;
  justify-content: center;
}
</style>
