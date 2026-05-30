<template>
  <view class="page publish-page">
    <view class="form-card soft-card">
      <input
        v-model.trim="title"
        class="title-input"
        maxlength="40"
        placeholder="给帖子起个标题"
        placeholder-class="input-placeholder"
      />
      <textarea
        v-model.trim="content"
        class="content-input"
        maxlength="800"
        auto-height
        placeholder="记录养宠故事、求助情况或经验心得"
        placeholder-class="input-placeholder"
      />
      <view class="counter">{{ content.length }}/800</view>
    </view>

    <view class="section-title">
      <text>帖子分类</text>
      <text class="hint">单选</text>
    </view>
    <view class="category-grid">
      <button
        v-for="item in categories"
        :key="item.value"
        class="pill category-pill"
        :class="{ active: category === item.value }"
        @tap="category = item.value"
      >
        {{ item.label }}
      </button>
    </view>

    <view class="section-title">
      <text>图片</text>
      <text class="hint">{{ images.length }}/9</text>
    </view>
    <view class="image-grid">
      <view v-for="(image, index) in images" :key="image" class="image-cell">
        <image class="image-cover" mode="aspectFill" :src="image" @tap="preview(index)" />
        <button class="remove-image" @tap.stop="removeImage(index)">
          <u-icon name="close" color="#FFFFFF" size="22" />
        </button>
      </view>
      <button v-if="images.length < 9" class="upload-cell" @tap="chooseImages">
        <u-icon name="camera" color="#8A7566" size="44" />
        <text>添加图片</text>
      </button>
    </view>

    <view v-if="!isEdit" class="draft-tip">
      <u-icon name="file-text" color="#65C6A4" size="30" />
      <text>草稿会自动保存在本地，退出后再回来也能继续编辑。</text>
    </view>

    <view class="bottom-bar safe-bottom">
      <button class="ghost-btn" @tap="saveDraftNow">保存草稿</button>
      <button class="primary-btn" @tap="submitPost">{{ isEdit ? "保存修改" : "发布帖子" }}</button>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, watch } from "vue";
import { onLoad, onUnload } from "@dcloudio/uni-app";
import { createPost, DRAFT_KEY, getPostById, loadPostDetail, updatePost } from "@/store/pet";
import { postCategoryLabels, type PostCategory } from "@/types/domain";

interface Draft {
  title: string;
  content: string;
  category: PostCategory;
  images: string[];
}

const title = ref("");
const content = ref("");
const category = ref<PostCategory>("daily");
const images = ref<string[]>([]);
const editId = ref("");
const isEdit = ref(false);

const categories: Array<{ label: string; value: PostCategory }> = [
  { label: postCategoryLabels.daily, value: "daily" },
  { label: postCategoryLabels.help, value: "help" },
  { label: postCategoryLabels.knowledge, value: "knowledge" },
  { label: postCategoryLabels.adoption, value: "adoption" },
];

onLoad(async (query) => {
  editId.value = typeof query?.id === "string" ? query.id : "";
  isEdit.value = Boolean(editId.value);

  if (isEdit.value) {
    const post = getPostById(editId.value) || await loadPostDetail(editId.value);
    if (post) {
      title.value = post.title;
      content.value = post.content;
      category.value = post.category;
      images.value = [...post.images];
    }
    return;
  }

  const draft = readDraft();
  if (draft) {
    title.value = draft.title;
    content.value = draft.content;
    category.value = draft.category;
    images.value = draft.images;
  }
});

onUnload(() => {
  if (!isEdit.value) {
    writeDraft();
  }
});

watch([title, content, category, images], () => {
  if (!isEdit.value) {
    writeDraft();
  }
}, { deep: true });

function readDraft() {
  try {
    const draft = uni.getStorageSync(DRAFT_KEY) as Draft | "";
    return draft || undefined;
  } catch (error) {
    console.warn("读取草稿失败", error);
    return undefined;
  }
}

function writeDraft() {
  if (!title.value && !content.value && images.value.length === 0) return;
  const draft: Draft = {
    title: title.value,
    content: content.value,
    category: category.value,
    images: images.value,
  };
  uni.setStorageSync(DRAFT_KEY, draft);
}

function clearDraft() {
  uni.removeStorageSync(DRAFT_KEY);
}

function chooseImages() {
  uni.chooseImage({
    count: 9 - images.value.length,
    sizeType: ["compressed"],
    sourceType: ["album", "camera"],
    success: (res) => {
      images.value = [...images.value, ...res.tempFilePaths];
    },
  });
}

function removeImage(index: number) {
  images.value.splice(index, 1);
}

function preview(index: number) {
  uni.previewImage({
    urls: images.value,
    current: images.value[index],
  });
}

function saveDraftNow() {
  writeDraft();
  uni.showToast({ title: "草稿已保存", icon: "success" });
}

async function submitPost() {
  if (!title.value) {
    uni.showToast({ title: "请填写标题", icon: "none" });
    return;
  }

  if (!content.value) {
    uni.showToast({ title: "请填写内容", icon: "none" });
    return;
  }

  const payload = {
    title: title.value,
    content: content.value,
    category: category.value,
    images: images.value,
  };

  if (isEdit.value) {
    const post = await updatePost(editId.value, payload);
    if (!post) return;
  } else {
    const post = await createPost(payload);
    if (!post) return;
    clearDraft();
  }

  uni.showToast({ title: isEdit.value ? "已保存" : "发布成功", icon: "success" });
  setTimeout(() => {
    uni.navigateBack();
  }, 450);
}
</script>

<style scoped lang="scss">
.publish-page {
  padding-bottom: 190rpx;
}

.form-card {
  padding: 24rpx;
}

.title-input {
  height: 78rpx;
  color: #2f2a25;
  font-size: 34rpx;
  font-weight: 800;
}

.content-input {
  width: 100%;
  min-height: 280rpx;
  margin-top: 18rpx;
  color: #4b4038;
  font-size: 28rpx;
  line-height: 1.65;
}

.input-placeholder {
  color: #b8a697;
  font-weight: 400;
}

.counter,
.hint {
  color: #8a7566;
  font-size: 24rpx;
  font-weight: 500;
}

.counter {
  margin-top: 10rpx;
  text-align: right;
}

.category-grid {
  display: flex;
  flex-wrap: wrap;
  margin: -8rpx;
}

.category-pill {
  margin: 8rpx;
}

.image-grid {
  display: flex;
  flex-wrap: wrap;
  margin: -8rpx;
}

.image-cell,
.upload-cell {
  position: relative;
  width: 218rpx;
  height: 218rpx;
  margin: 8rpx;
  overflow: hidden;
  border-radius: 18rpx;
  background: #ffffff;
}

.upload-cell {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border: 2rpx dashed #e7cfb8;
  color: #8a7566;
  font-size: 24rpx;
}

.upload-cell text {
  margin-top: 12rpx;
}

.remove-image {
  position: absolute;
  top: 10rpx;
  right: 10rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 42rpx;
  height: 42rpx;
  border-radius: 50%;
  background: rgba(47, 42, 37, 0.62);
}

.draft-tip {
  display: flex;
  align-items: center;
  margin-top: 28rpx;
  padding: 20rpx 22rpx;
  border-radius: 18rpx;
  color: #5f7d70;
  background: #eaf7ef;
  font-size: 24rpx;
  line-height: 1.5;
}

.draft-tip text {
  margin-left: 10rpx;
}

.bottom-bar {
  position: fixed;
  right: 0;
  bottom: 0;
  left: 0;
  display: grid;
  grid-template-columns: 220rpx 1fr;
  column-gap: 18rpx;
  padding: 18rpx 24rpx;
  background: rgba(255, 255, 255, 0.96);
  box-shadow: 0 -12rpx 30rpx rgba(92, 65, 38, 0.08);
}
</style>
