<template>
  <view v-if="post" class="page detail-page">
    <swiper v-if="post.images.length > 1" class="image-swiper" indicator-dots circular>
      <swiper-item v-for="image in post.images" :key="image">
        <image class="detail-image" mode="aspectFill" :src="image" @tap="preview(image)" />
      </swiper-item>
    </swiper>
    <image v-else class="detail-image single" mode="aspectFill" :src="post.images[0]" @tap="preview(post.images[0])" />

    <view class="detail-card soft-card">
      <view class="category-line">
        <text class="category">{{ postCategoryLabels[post.category] }}</text>
        <text class="muted">{{ formatFullDate(post.createdAt) }}</text>
      </view>
      <text class="title">{{ post.title }}</text>
      <view class="author-row">
        <image class="avatar" mode="aspectFill" :src="post.authorAvatar" />
        <view class="author-info">
          <text class="author">{{ post.authorName }}</text>
          <text class="muted">{{ post.views }} 次浏览</text>
        </view>
      </view>
      <text class="content">{{ post.content }}</text>
    </view>

    <view class="comment-panel soft-card">
      <view class="comment-head">
        <text>经验回复</text>
        <text class="muted">{{ comments.length }} 条</text>
      </view>

      <view v-if="hotComments.length" class="hot-block">
        <text class="hot-title">热门评论</text>
        <view v-for="comment in hotComments" :key="comment.id" class="comment-item hot">
          <image class="comment-avatar" mode="aspectFill" :src="comment.authorAvatar" />
          <view class="comment-body">
            <view class="comment-top">
              <text class="comment-author">{{ comment.authorName }}</text>
              <text class="comment-time">{{ formatDateTime(comment.createdAt) }}</text>
            </view>
            <text class="comment-content">{{ comment.content }}</text>
            <view class="comment-actions">
              <button class="comment-like" :class="{ active: comment.liked }" @tap="toggleComment(comment.id)">
                <u-icon :name="comment.liked ? 'thumb-up-fill' : 'thumb-up'" size="24" :color="comment.liked ? '#FF8A1C' : '#8A7566'" />
                <text>{{ comment.likes }}</text>
              </button>
            </view>
          </view>
        </view>
      </view>

      <view v-if="comments.length" class="comment-list">
        <view v-for="comment in comments" :key="comment.id" class="comment-item">
          <image class="comment-avatar" mode="aspectFill" :src="comment.authorAvatar" />
          <view class="comment-body">
            <view class="comment-top">
              <text class="comment-author">{{ comment.authorName }}</text>
              <text class="comment-time">{{ formatDateTime(comment.createdAt) }}</text>
            </view>
            <text class="comment-content">{{ comment.content }}</text>
            <view class="comment-actions">
              <button class="comment-like" :class="{ active: comment.liked }" @tap="toggleComment(comment.id)">
                <u-icon :name="comment.liked ? 'thumb-up-fill' : 'thumb-up'" size="24" :color="comment.liked ? '#FF8A1C' : '#8A7566'" />
                <text>{{ comment.likes }}</text>
              </button>
              <button v-if="comment.isMine" class="comment-delete" @tap="removeComment(comment.id)">删除</button>
            </view>
          </view>
        </view>
      </view>
      <view v-else class="comment-empty">
        <text>还没有回复，分享第一条养宠经验吧。</text>
      </view>

      <view class="reply-box">
        <input
          v-model.trim="replyText"
          class="reply-input"
          maxlength="120"
          confirm-type="send"
          placeholder="写下经验回复"
          @confirm="submitComment"
        />
        <button class="reply-btn" @tap="submitComment">发送</button>
      </view>
    </view>

    <view class="bottom-actions safe-bottom">
      <button class="action-btn" :class="{ active: post.liked }" @tap="like">
        <u-icon :name="post.liked ? 'thumb-up-fill' : 'thumb-up'" size="34" :color="post.liked ? '#FF8A1C' : '#8A7566'" />
        <text>{{ post.likes }}</text>
      </button>
      <button class="action-btn" :class="{ active: post.favorite }" @tap="favorite">
        <u-icon :name="post.favorite ? 'heart-fill' : 'heart'" size="34" :color="post.favorite ? '#FF6B81' : '#8A7566'" />
        <text>{{ post.favorite ? "已收藏" : "收藏" }}</text>
      </button>
      <button v-if="post.isMine" class="action-btn" @tap="editPost">
        <u-icon name="edit-pen" size="34" color="#3F7F68" />
        <text>编辑</text>
      </button>
      <button v-if="post.isMine" class="action-btn danger" @tap="removePost">
        <u-icon name="trash" size="34" color="#DD524D" />
        <text>删除</text>
      </button>
    </view>
  </view>

  <view v-else-if="loading" class="page not-found">
    <u-loading-icon mode="circle" color="#FF8A1C" size="36" />
  </view>

  <view v-else class="page not-found">
    <u-empty mode="data" text="帖子不存在或已删除" />
  </view>
</template>

<script setup lang="ts">
import { computed, ref } from "vue";
import { onLoad } from "@dcloudio/uni-app";
import {
  deletePost,
  createComment,
  deleteComment,
  getCommentsByPostId,
  getHotCommentsByPostId,
  getPostById,
  increasePostViews,
  toggleCommentLike,
  togglePostFavorite,
  togglePostLike,
} from "@/store/pet";
import { postCategoryLabels } from "@/types/domain";
import { formatDateTime, formatFullDate } from "@/utils/format";

const id = ref("");
const replyText = ref("");
const loading = ref(false);
const post = computed(() => getPostById(id.value));
const comments = computed(() => getCommentsByPostId(id.value));
const hotComments = computed(() => getHotCommentsByPostId(id.value));

onLoad(async (query) => {
  id.value = typeof query?.id === "string" ? query.id : "";
  if (id.value) {
    loading.value = true;
    await increasePostViews(id.value);
    loading.value = false;
  }
});

function preview(current: string) {
  if (!post.value) return;
  uni.previewImage({
    urls: post.value.images,
    current,
  });
}

async function like() {
  if (!post.value) return;
  await togglePostLike(post.value.id);
}

async function favorite() {
  if (!post.value) return;
  await togglePostFavorite(post.value.id);
}

function editPost() {
  if (!post.value) return;
  uni.navigateTo({ url: `/pages/post/publish?id=${post.value.id}` });
}

function removePost() {
  if (!post.value) return;
  uni.showModal({
    title: "删除帖子",
    content: "删除后无法恢复，确认删除吗？",
    confirmColor: "#DD524D",
    success: async (res) => {
      if (!res.confirm || !post.value) return;
      const removed = await deletePost(post.value.id);
      if (!removed) return;
      uni.showToast({ title: "已删除", icon: "success" });
      setTimeout(() => {
        uni.navigateBack();
      }, 350);
    },
  });
}

async function submitComment() {
  if (!post.value) return;
  if (!replyText.value) {
    uni.showToast({ title: "请输入回复内容", icon: "none" });
    return;
  }

  const comment = await createComment(post.value.id, replyText.value);
  if (!comment) return;
  replyText.value = "";
  uni.showToast({ title: "回复已发布", icon: "success" });
}

async function toggleComment(commentId: string) {
  await toggleCommentLike(commentId);
}

function removeComment(commentId: string) {
  uni.showModal({
    title: "删除回复",
    content: "确认删除这条回复吗？",
    confirmColor: "#DD524D",
    success: async (res) => {
      if (res.confirm) await deleteComment(commentId);
    },
  });
}
</script>

<style scoped lang="scss">
.detail-page {
  padding-bottom: 176rpx;
}

.image-swiper,
.detail-image {
  width: 100%;
  height: 520rpx;
  border-radius: 24rpx;
  background: #f4f8f2;
}

.detail-image.single {
  display: block;
}

.detail-card {
  margin-top: 22rpx;
  padding: 28rpx;
}

.comment-panel {
  margin-top: 22rpx;
  padding: 26rpx;
}

.comment-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #2f2a25;
  font-size: 32rpx;
  font-weight: 900;
}

.hot-block {
  margin-top: 18rpx;
  padding: 18rpx;
  border-radius: 18rpx;
  background: #fff8ef;
}

.hot-title {
  display: block;
  margin-bottom: 4rpx;
  color: #ff8a1c;
  font-size: 24rpx;
  font-weight: 900;
}

.comment-list {
  margin-top: 12rpx;
}

.comment-item {
  display: flex;
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f2e2d2;
}

.comment-item:last-child {
  border-bottom: 0;
}

.comment-item.hot {
  padding-bottom: 14rpx;
}

.comment-avatar {
  width: 62rpx;
  height: 62rpx;
  flex: 0 0 62rpx;
  border-radius: 50%;
  background: #f4f8f2;
}

.comment-body {
  flex: 1;
  min-width: 0;
  margin-left: 16rpx;
}

.comment-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.comment-author {
  color: #2f2a25;
  font-size: 26rpx;
  font-weight: 850;
}

.comment-time {
  color: #b08f78;
  font-size: 22rpx;
}

.comment-content {
  display: block;
  margin-top: 10rpx;
  color: #4b4038;
  font-size: 27rpx;
  line-height: 1.55;
}

.comment-actions {
  display: flex;
  align-items: center;
  margin-top: 12rpx;
}

.comment-like,
.comment-delete {
  display: flex;
  align-items: center;
  height: 46rpx;
  padding: 0 18rpx;
  border-radius: 999rpx;
  color: #8a7566;
  background: #f8f0e7;
  font-size: 22rpx;
  font-weight: 800;
}

.comment-like text {
  margin-left: 5rpx;
}

.comment-like.active {
  color: #ff8a1c;
  background: #fff0db;
}

.comment-delete {
  margin-left: 12rpx;
  color: #dd524d;
  background: #fff0ef;
}

.comment-empty {
  margin-top: 20rpx;
  padding: 26rpx;
  border-radius: 18rpx;
  color: #8a7566;
  background: #fff8ef;
  font-size: 25rpx;
  line-height: 1.5;
  text-align: center;
}

.reply-box {
  display: grid;
  grid-template-columns: 1fr 126rpx;
  column-gap: 14rpx;
  margin-top: 20rpx;
}

.reply-input {
  height: 72rpx;
  padding: 0 22rpx;
  border-radius: 999rpx;
  color: #2f2a25;
  background: #fff8ef;
  font-size: 26rpx;
}

.reply-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 72rpx;
  border-radius: 999rpx;
  color: #ffffff;
  background: #ff8a1c;
  font-size: 26rpx;
  font-weight: 900;
}

.category-line {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.category {
  color: #3f7f68;
  font-size: 24rpx;
  font-weight: 800;
}

.title {
  display: block;
  margin-top: 16rpx;
  color: #2f2a25;
  font-size: 42rpx;
  font-weight: 900;
  line-height: 1.28;
}

.author-row {
  display: flex;
  align-items: center;
  margin-top: 26rpx;
}

.avatar {
  width: 74rpx;
  height: 74rpx;
  border-radius: 50%;
}

.author-info {
  display: flex;
  flex-direction: column;
  margin-left: 16rpx;
}

.author {
  margin-bottom: 8rpx;
  color: #2f2a25;
  font-size: 28rpx;
  font-weight: 800;
}

.content {
  display: block;
  margin-top: 30rpx;
  color: #4b4038;
  font-size: 30rpx;
  line-height: 1.75;
}

.bottom-actions {
  position: fixed;
  right: 0;
  bottom: 0;
  left: 0;
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  column-gap: 10rpx;
  padding: 18rpx 24rpx;
  background: rgba(255, 255, 255, 0.96);
  box-shadow: 0 -12rpx 30rpx rgba(92, 65, 38, 0.08);
}

.action-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 76rpx;
  border-radius: 999rpx;
  color: #8a7566;
  background: #f8f0e7;
  font-size: 24rpx;
  font-weight: 700;
}

.action-btn text {
  margin-left: 6rpx;
}

.action-btn.active {
  color: #ff8a1c;
  background: #fff0db;
}

.action-btn.danger {
  color: #dd524d;
  background: #fff0ef;
}

.not-found {
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
