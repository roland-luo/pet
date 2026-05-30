<template>
  <view class="page posts-page">
    <view v-if="posts.length" class="post-list">
      <view v-for="post in posts" :key="post.id" class="post-row soft-card" @tap="goDetail(post.id)">
        <image class="cover" mode="aspectFill" :src="post.images[0]" />
        <view class="info">
          <text class="category">{{ postCategoryLabels[post.category] }}</text>
          <text class="title">{{ post.title }}</text>
          <text class="meta">{{ formatFullDate(post.createdAt) }} · {{ post.likes }} 赞</text>
          <view class="actions">
            <button class="edit" @tap.stop="edit(post.id)">编辑</button>
            <button class="delete" @tap.stop="remove(post.id)">删除</button>
          </view>
        </view>
      </view>
    </view>

    <view v-else class="empty-wrap">
      <u-empty mode="list" text="你还没有发布帖子" />
      <button class="primary-btn publish-btn" @tap="publish">去发布</button>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed } from "vue";
import { onShow } from "@dcloudio/uni-app";
import { deletePost, getMinePosts, loadMyPosts } from "@/store/pet";
import { postCategoryLabels } from "@/types/domain";
import { formatFullDate } from "@/utils/format";

const posts = computed(() => getMinePosts());

onShow(() => {
  void loadMyPosts();
});

function goDetail(id: string) {
  uni.navigateTo({ url: `/pages/post/detail?id=${id}` });
}

function edit(id: string) {
  uni.navigateTo({ url: `/pages/post/publish?id=${id}` });
}

function publish() {
  uni.navigateTo({ url: "/pages/post/publish" });
}

function remove(id: string) {
  uni.showModal({
    title: "删除帖子",
    content: "确认删除这条发布吗？",
    confirmColor: "#DD524D",
    success: async (res) => {
      if (res.confirm) {
        const removed = await deletePost(id);
        if (!removed) return;
        uni.showToast({ title: "已删除", icon: "success" });
      }
    },
  });
}
</script>

<style scoped lang="scss">
.post-row {
  display: flex;
  margin-bottom: 18rpx;
  padding: 18rpx;
}

.cover {
  width: 180rpx;
  height: 180rpx;
  flex: 0 0 180rpx;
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

.actions {
  display: flex;
  margin-top: 16rpx;
}

.edit,
.delete {
  height: 52rpx;
  padding: 0 24rpx;
  border-radius: 999rpx;
  font-size: 24rpx;
  font-weight: 800;
}

.edit {
  color: #3f7f68;
  background: #e7f7ef;
}

.delete {
  margin-left: 12rpx;
  color: #dd524d;
  background: #fff0ef;
}

.empty-wrap {
  display: flex;
  min-height: 70vh;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.publish-btn {
  width: 280rpx;
  margin-top: 34rpx;
}
</style>
