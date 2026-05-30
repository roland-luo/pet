<template>
  <view class="page community-page">
    <view class="search-wrap soft-card">
      <u-icon name="search" color="#8A7566" size="38" />
      <input
        v-model.trim="keyword"
        class="search-input"
        confirm-type="search"
        placeholder="搜索宠物帖子 / 关键词"
        placeholder-class="input-placeholder"
      />
    </view>

    <view class="community-hero">
      <view class="hero-copy">
        <text class="hero-title">今天也和毛孩子好好生活</text>
        <text class="hero-desc">分享日常、求助经验、学习养宠知识，也给等待回家的小伙伴多一次被看见。</text>
      </view>
      <image class="hero-image" mode="aspectFill" :src="heroImage" />
    </view>

    <scroll-view scroll-x class="category-scroll" show-scrollbar="false">
      <view class="category-row">
        <button
          v-for="category in categories"
          :key="category.value"
          class="pill category-pill"
          :class="{ active: selectedCategory === category.value }"
          @tap="selectCategory(category.value)"
        >
          {{ category.label }}
        </button>
      </view>
    </scroll-view>

    <view class="section-title">
      <text>社区新鲜事</text>
      <text class="count">{{ filteredPosts.length }} 条</text>
    </view>

    <view v-if="visiblePosts.length" class="masonry">
      <view class="masonry-column">
        <view
          v-for="post in leftPosts"
          :key="post.id"
          class="post-card soft-card"
          @tap="goDetail(post.id)"
        >
          <image class="post-cover" mode="aspectFill" :src="post.images[0]" />
          <view class="post-body">
            <text class="post-category">{{ categoryLabel(post.category) }}</text>
            <text class="post-title">{{ post.title }}</text>
            <view class="post-meta">
              <image class="avatar" mode="aspectFill" :src="post.authorAvatar" />
              <text class="author">{{ post.authorName }}</text>
              <text class="time">{{ formatDateTime(post.createdAt) }}</text>
            </view>
            <view class="post-actions">
              <button class="icon-action" @tap.stop="like(post.id)">
                <u-icon :name="post.liked ? 'thumb-up-fill' : 'thumb-up'" size="28" :color="post.liked ? '#FF8A1C' : '#8A7566'" />
                <text>{{ post.likes }}</text>
              </button>
              <button class="icon-action" @tap.stop="favorite(post.id)">
                <u-icon :name="post.favorite ? 'heart-fill' : 'heart'" size="28" :color="post.favorite ? '#FF6B81' : '#8A7566'" />
              </button>
            </view>
          </view>
        </view>
      </view>

      <view class="masonry-column">
        <view
          v-for="post in rightPosts"
          :key="post.id"
          class="post-card soft-card"
          @tap="goDetail(post.id)"
        >
          <image class="post-cover short" mode="aspectFill" :src="post.images[0]" />
          <view class="post-body">
            <text class="post-category">{{ categoryLabel(post.category) }}</text>
            <text class="post-title">{{ post.title }}</text>
            <view class="post-meta">
              <image class="avatar" mode="aspectFill" :src="post.authorAvatar" />
              <text class="author">{{ post.authorName }}</text>
              <text class="time">{{ formatDateTime(post.createdAt) }}</text>
            </view>
            <view class="post-actions">
              <button class="icon-action" @tap.stop="like(post.id)">
                <u-icon :name="post.liked ? 'thumb-up-fill' : 'thumb-up'" size="28" :color="post.liked ? '#FF8A1C' : '#8A7566'" />
                <text>{{ post.likes }}</text>
              </button>
              <button class="icon-action" @tap.stop="favorite(post.id)">
                <u-icon :name="post.favorite ? 'heart-fill' : 'heart'" size="28" :color="post.favorite ? '#FF6B81' : '#8A7566'" />
              </button>
            </view>
          </view>
        </view>
      </view>
    </view>

    <view v-else class="empty-wrap">
      <u-empty mode="search" text="暂时没有找到相关帖子" />
    </view>

    <view v-if="hasMore" class="load-more">
      <u-loading-icon mode="circle" color="#FF8A1C" size="28" />
      <text>继续上滑查看更多</text>
    </view>

    <button class="publish-fab" hover-class="publish-fab-hover" @tap="goPublish">
      <u-icon name="plus" color="#FFFFFF" size="48" />
    </button>
  </view>
</template>

<script setup lang="ts">
import { computed, ref } from "vue";
import { onPullDownRefresh, onReachBottom, onShow } from "@dcloudio/uni-app";
import { loadPosts, petState, togglePostFavorite, togglePostLike } from "@/store/pet";
import { postCategoryLabels, type Post, type PostCategory } from "@/types/domain";
import { formatDateTime } from "@/utils/format";

type CategoryValue = "all" | PostCategory;

const heroImage = "https://images.unsplash.com/photo-1548199973-03cce0bbc87b?auto=format&fit=crop&w=900&h=520&q=80";
const keyword = ref("");
const selectedCategory = ref<CategoryValue>("all");
const page = ref(1);
const pageSize = 8;

const categories: Array<{ label: string; value: CategoryValue }> = [
  { label: "全部", value: "all" },
  { label: postCategoryLabels.daily, value: "daily" },
  { label: postCategoryLabels.help, value: "help" },
  { label: postCategoryLabels.knowledge, value: "knowledge" },
  { label: postCategoryLabels.adoption, value: "adoption" },
];

const filteredPosts = computed(() => {
  const normalizedKeyword = keyword.value.toLowerCase();
  return petState.posts.filter((post) => {
    const categoryMatched = selectedCategory.value === "all" || post.category === selectedCategory.value;
    const keywordMatched =
      !normalizedKeyword ||
      post.title.toLowerCase().includes(normalizedKeyword) ||
      post.content.toLowerCase().includes(normalizedKeyword) ||
      post.authorName.toLowerCase().includes(normalizedKeyword);
    return categoryMatched && keywordMatched;
  });
});

const visiblePosts = computed(() => filteredPosts.value.slice(0, page.value * pageSize));
const leftPosts = computed(() => visiblePosts.value.filter((_, index) => index % 2 === 0));
const rightPosts = computed(() => visiblePosts.value.filter((_, index) => index % 2 === 1));
const hasMore = computed(() => visiblePosts.value.length < filteredPosts.value.length);

onShow(() => {
  void loadPosts();
});

onPullDownRefresh(async () => {
  await loadPosts();
  page.value = 1;
  uni.stopPullDownRefresh();
});

onReachBottom(() => {
  if (hasMore.value) {
    page.value += 1;
  }
});

function selectCategory(category: CategoryValue) {
  selectedCategory.value = category;
  page.value = 1;
}

function categoryLabel(category: Post["category"]) {
  return postCategoryLabels[category];
}

async function like(id: string) {
  await togglePostLike(id);
}

async function favorite(id: string) {
  await togglePostFavorite(id);
}

function goPublish() {
  uni.navigateTo({ url: "/pages/post/publish" });
}

function goDetail(id: string) {
  uni.navigateTo({ url: `/pages/post/detail?id=${id}` });
}
</script>

<style scoped lang="scss">
.community-page {
  position: relative;
}

.search-wrap {
  display: flex;
  align-items: center;
  height: 76rpx;
  padding: 0 24rpx;
}

.search-input {
  flex: 1;
  height: 72rpx;
  padding-left: 16rpx;
  color: #2f2a25;
  font-size: 28rpx;
}

.input-placeholder {
  color: #b8a697;
}

.community-hero {
  position: relative;
  min-height: 280rpx;
  margin-top: 24rpx;
  padding: 32rpx 280rpx 34rpx 30rpx;
  overflow: hidden;
  border-radius: 22rpx;
  background: linear-gradient(135deg, #ffe5bf, #d9f3e6);
}

.hero-copy {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
}

.hero-title {
  color: #2f2a25;
  font-size: 40rpx;
  font-weight: 900;
  line-height: 1.22;
}

.hero-desc {
  margin-top: 16rpx;
  color: #6e5d50;
  font-size: 24rpx;
  line-height: 1.55;
}

.hero-image {
  position: absolute;
  right: 0;
  bottom: 0;
  width: 290rpx;
  height: 280rpx;
  border-top-left-radius: 44rpx;
}

.category-scroll {
  width: 100%;
  margin-top: 26rpx;
  white-space: nowrap;
}

.category-row {
  display: flex;
  width: max-content;
  padding-right: 24rpx;
  padding-bottom: 4rpx;
}

.category-pill {
  margin-right: 16rpx;
}

.count {
  color: #8a7566;
  font-size: 24rpx;
  font-weight: 600;
}

.masonry {
  display: flex;
  align-items: flex-start;
  margin: 0 -8rpx;
}

.masonry-column {
  width: 50%;
  padding: 0 8rpx;
}

.post-card {
  margin-bottom: 18rpx;
  overflow: hidden;
}

.post-cover {
  width: 100%;
  height: 250rpx;
  background: #f4f8f2;
}

.post-cover.short {
  height: 212rpx;
}

.post-body {
  display: flex;
  flex-direction: column;
  padding: 18rpx;
}

.post-category {
  color: #3f7f68;
  font-size: 22rpx;
  font-weight: 700;
}

.post-title {
  display: -webkit-box;
  margin-top: 8rpx;
  overflow: hidden;
  color: #2f2a25;
  font-size: 28rpx;
  font-weight: 800;
  line-height: 1.38;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.post-meta {
  display: flex;
  align-items: center;
  margin-top: 16rpx;
}

.avatar {
  width: 38rpx;
  height: 38rpx;
  flex: 0 0 38rpx;
  border-radius: 50%;
  background: #f0dfcc;
}

.author,
.time {
  min-width: 0;
  color: #8a7566;
  font-size: 22rpx;
}

.author {
  max-width: 110rpx;
  margin-left: 8rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.time {
  margin-left: auto;
}

.post-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 16rpx;
}

.icon-action {
  display: flex;
  align-items: center;
  min-height: 44rpx;
  color: #8a7566;
  font-size: 22rpx;
}

.icon-action text {
  margin-left: 6rpx;
}

.empty-wrap {
  padding-top: 90rpx;
}

.load-more {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 90rpx;
  color: #8a7566;
  font-size: 24rpx;
}

.load-more text {
  margin-left: 10rpx;
}

.publish-fab {
  position: fixed;
  right: 34rpx;
  bottom: calc(178rpx + env(safe-area-inset-bottom));
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 108rpx;
  height: 108rpx;
  border: 6rpx solid rgba(255, 255, 255, 0.96);
  border-radius: 50%;
  background:
    radial-gradient(circle at 34% 28%, rgba(255, 255, 255, 0.26), transparent 30rpx),
    linear-gradient(145deg, #ff9b31 0%, #ff7a00 100%);
  box-shadow:
    0 18rpx 38rpx rgba(255, 122, 0, 0.32),
    0 5rpx 10rpx rgba(118, 65, 18, 0.14);
}

.publish-fab-hover {
  transform: scale(0.96);
  opacity: 0.92;
}
</style>
