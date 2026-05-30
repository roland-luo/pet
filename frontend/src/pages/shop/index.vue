<template>
  <view class="page shop-page">
    <view class="search-wrap soft-card">
      <u-icon name="search" color="#8A7566" size="38" />
      <input
        v-model.trim="keyword"
        class="search-input"
        confirm-type="search"
        placeholder="搜索商品 / 分类"
        placeholder-class="input-placeholder"
      />
    </view>

    <view class="shop-banner">
      <view>
        <text class="banner-title">给它挑点真正用得上的好物</text>
        <text class="banner-desc">食品、用品、玩具、护理，一站式本地模拟选购。</text>
      </view>
      <button class="banner-cart" @tap="goCart">
        <u-icon name="shopping-cart" color="#FFFFFF" size="40" />
        <text v-if="cartCount > 0" class="cart-badge">{{ cartBadge }}</text>
      </button>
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

    <view class="sort-row">
      <button
        v-for="item in sortOptions"
        :key="item.value"
        class="sort-btn"
        :class="{ active: sortMode === item.value }"
        @tap="sortMode = item.value"
      >
        {{ item.label }}
      </button>
    </view>

    <view v-if="visibleProducts.length" class="product-grid">
      <view
        v-for="product in visibleProducts"
        :key="product.id"
        class="product-card soft-card"
        @tap="goDetail(product.id)"
      >
        <image class="product-image" mode="aspectFill" :src="product.image" />
        <view class="product-body">
          <view class="tag-row">
            <text v-for="tag in product.tags.slice(0, 2)" :key="tag" class="tag">{{ tag }}</text>
          </view>
          <text class="product-name">{{ product.name }}</text>
          <text class="product-desc">{{ product.desc }}</text>
          <view class="price-row">
            <text class="price">{{ formatCurrency(product.price) }}</text>
            <text class="sales">已售 {{ product.sales }}</text>
          </view>
          <view class="product-actions">
            <button class="favorite-btn" @tap.stop="favorite(product.id)">
              <u-icon :name="isFavorite(product.id) ? 'heart-fill' : 'heart'" size="30" :color="isFavorite(product.id) ? '#FF6B81' : '#8A7566'" />
            </button>
            <button class="add-btn" @tap.stop="add(product.id)">
              <u-icon name="plus" color="#FFFFFF" size="20" />
              <text>加购</text>
            </button>
          </view>
        </view>
      </view>
    </view>

    <view v-else class="empty-wrap">
      <u-empty mode="search" text="暂时没有找到相关商品" />
    </view>

    <view v-if="hasMore" class="load-more">
      <u-loading-icon mode="circle" color="#FF8A1C" size="28" />
      <text>继续上滑查看更多</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed, ref } from "vue";
import { onPullDownRefresh, onReachBottom, onShow } from "@dcloudio/uni-app";
import { addToCart, getCartCount, isProductFavorite, loadCart, loadProducts, petState, toggleProductFavorite } from "@/store/pet";
import { productCategoryLabels, type ProductCategory } from "@/types/domain";
import { formatCurrency } from "@/utils/format";

type CategoryValue = "all" | ProductCategory;
type SortMode = "recommend" | "sales" | "price";

const keyword = ref("");
const selectedCategory = ref<CategoryValue>("all");
const sortMode = ref<SortMode>("recommend");
const page = ref(1);
const pageSize = 8;

const categories: Array<{ label: string; value: CategoryValue }> = [
  { label: "全部", value: "all" },
  { label: productCategoryLabels.food, value: "food" },
  { label: productCategoryLabels.daily, value: "daily" },
  { label: productCategoryLabels.toy, value: "toy" },
  { label: productCategoryLabels.health, value: "health" },
];

const sortOptions: Array<{ label: string; value: SortMode }> = [
  { label: "推荐", value: "recommend" },
  { label: "销量", value: "sales" },
  { label: "价格", value: "price" },
];

const filteredProducts = computed(() => {
  const normalizedKeyword = keyword.value.toLowerCase();
  const result = petState.products.filter((product) => {
    const categoryMatched = selectedCategory.value === "all" || product.category === selectedCategory.value;
    const keywordMatched =
      !normalizedKeyword ||
      product.name.toLowerCase().includes(normalizedKeyword) ||
      product.desc.toLowerCase().includes(normalizedKeyword) ||
      product.tags.some((tag) => tag.toLowerCase().includes(normalizedKeyword));
    return categoryMatched && keywordMatched;
  });

  return [...result].sort((left, right) => {
    if (sortMode.value === "sales") return right.sales - left.sales;
    if (sortMode.value === "price") return left.price - right.price;
    return 0;
  });
});

const visibleProducts = computed(() => filteredProducts.value.slice(0, page.value * pageSize));
const hasMore = computed(() => visibleProducts.value.length < filteredProducts.value.length);
const cartCount = computed(() => getCartCount());
const cartBadge = computed(() => (cartCount.value > 99 ? "99+" : `${cartCount.value}`));

onShow(() => {
  void loadProducts();
  void loadCart();
});

onPullDownRefresh(async () => {
  await Promise.all([loadProducts(), loadCart()]);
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

function isFavorite(id: string) {
  return isProductFavorite(id);
}

async function favorite(id: string) {
  await toggleProductFavorite(id);
}

async function add(id: string) {
  await addToCart(id);
  uni.showToast({ title: "已加入购物车", icon: "success" });
}

function goDetail(id: string) {
  uni.navigateTo({ url: `/pages/shop/detail?id=${id}` });
}

function goCart() {
  uni.switchTab({ url: "/pages/cart/index" });
}
</script>

<style scoped lang="scss">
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

.shop-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 220rpx;
  margin-top: 24rpx;
  padding: 30rpx;
  border-radius: 24rpx;
  background: linear-gradient(135deg, #2f2a25, #3f7f68);
  color: #ffffff;
}

.banner-title {
  display: block;
  max-width: 470rpx;
  font-size: 38rpx;
  font-weight: 900;
  line-height: 1.25;
}

.banner-desc {
  display: block;
  max-width: 430rpx;
  margin-top: 14rpx;
  color: rgba(255, 255, 255, 0.78);
  font-size: 24rpx;
  line-height: 1.5;
}

.banner-cart {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 108rpx;
  height: 108rpx;
  flex: 0 0 108rpx;
  border-radius: 50%;
  background: #ff8a1c;
  box-shadow: 0 16rpx 30rpx rgba(0, 0, 0, 0.18);
}

.cart-badge {
  position: absolute;
  top: 10rpx;
  right: 10rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 34rpx;
  height: 34rpx;
  padding: 0 8rpx;
  border: 3rpx solid #ff8a1c;
  border-radius: 999rpx;
  color: #ffffff;
  background: #2f2a25;
  font-size: 20rpx;
  font-weight: 900;
  line-height: 1;
}

.category-scroll {
  width: 100%;
  margin-top: 26rpx;
  white-space: nowrap;
}

.category-row {
  display: flex;
  width: max-content;
  padding-bottom: 4rpx;
}

.category-pill {
  margin-right: 16rpx;
}

.sort-row {
  display: flex;
  align-items: center;
  margin: 26rpx 0 20rpx;
  padding: 8rpx;
  border-radius: 999rpx;
  background: rgba(255, 255, 255, 0.78);
}

.sort-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 1;
  height: 58rpx;
  border-radius: 999rpx;
  color: #8a7566;
  font-size: 25rpx;
  font-weight: 700;
  line-height: 1;
  text-align: center;
}

.sort-btn.active {
  color: #ffffff;
  background: #65c6a4;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  column-gap: 18rpx;
  row-gap: 18rpx;
}

.product-card {
  overflow: hidden;
}

.product-image {
  width: 100%;
  height: 250rpx;
  background: #f4f8f2;
}

.product-body {
  padding: 18rpx;
}

.tag-row {
  display: flex;
  flex-wrap: wrap;
  min-height: 34rpx;
}

.tag {
  margin-right: 8rpx;
  margin-bottom: 6rpx;
  padding: 5rpx 10rpx;
  border-radius: 999rpx;
  color: #3f7f68;
  background: #e7f7ef;
  font-size: 20rpx;
  font-weight: 700;
}

.product-name {
  display: -webkit-box;
  min-height: 76rpx;
  overflow: hidden;
  color: #2f2a25;
  font-size: 28rpx;
  font-weight: 850;
  line-height: 1.36;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.product-desc {
  display: -webkit-box;
  min-height: 64rpx;
  margin-top: 8rpx;
  overflow: hidden;
  color: #8a7566;
  font-size: 22rpx;
  line-height: 1.45;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.price-row {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-top: 12rpx;
}

.price {
  color: #ff7a00;
  font-size: 32rpx;
  font-weight: 900;
}

.sales {
  color: #b08f78;
  font-size: 21rpx;
}

.product-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 16rpx;
}

.favorite-btn,
.add-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 999rpx;
  font-weight: 800;
}

.favorite-btn {
  width: 58rpx;
  height: 58rpx;
  flex: 0 0 58rpx;
  background: #f8f0e7;
}

.add-btn {
  width: auto;
  min-width: 126rpx;
  height: 54rpx;
  padding: 0 22rpx;
  color: #ffffff;
  background: #ff8a1c;
  font-size: 22rpx;
  line-height: 1;
}

.add-btn text {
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
</style>
