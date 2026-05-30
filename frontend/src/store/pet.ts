import { reactive } from "vue";
import { communityApi, petCareApi, profileApi, shopApi } from "@/api/pet";
import { defaultUser } from "@/data/mock";
import type {
  CartLine,
  Order,
  PetProfile,
  PetReminder,
  Post,
  PostComment,
  Product,
  UserProfile,
} from "@/types/domain";

export const DRAFT_KEY = "pet-mini-post-draft";

const defaultPostImage = "https://images.unsplash.com/photo-1548199973-03cce0bbc87b?auto=format&fit=crop&w=900&h=520&q=80";

interface PetState {
  posts: Post[];
  minePosts: Post[];
  products: Product[];
  cart: CartLine[];
  favoritePosts: Post[];
  favoriteProducts: Product[];
  favoriteProductIds: string[];
  orders: Order[];
  user: UserProfile;
  pets: PetProfile[];
  reminders: PetReminder[];
  comments: PostComment[];
  ready: boolean;
  favoritesReady: boolean;
  minePostsReady: boolean;
}

export const petState = reactive<PetState>({
  posts: [],
  minePosts: [],
  products: [],
  cart: [],
  favoritePosts: [],
  favoriteProducts: [],
  favoriteProductIds: [],
  orders: [],
  user: { ...defaultUser },
  pets: [],
  reminders: [],
  comments: [],
  ready: false,
  favoritesReady: false,
  minePostsReady: false,
});

let loadingStore: Promise<void> | undefined;

function notifyError(error: unknown) {
  const message = error instanceof Error ? error.message : "请求失败";
  console.error(message, error);

  if (typeof uni !== "undefined" && uni.showToast) {
    uni.showToast({ title: message, icon: "none" });
  }
}

async function requestSafely<T>(task: () => Promise<T>) {
  try {
    return await task();
  } catch (error) {
    notifyError(error);
    return undefined;
  }
}

function replaceById<T extends { id: string }>(items: T[], item: T) {
  const index = items.findIndex((current) => current.id === item.id);
  if (index >= 0) {
    items.splice(index, 1, item);
  } else {
    items.unshift(item);
  }
}

function removeById<T extends { id: string }>(items: T[], id: string) {
  const index = items.findIndex((item) => item.id === id);
  if (index >= 0) items.splice(index, 1);
}

function syncFavoriteProductIds() {
  petState.favoriteProductIds = Array.from(
    new Set([
      ...petState.products.filter((product) => product.favorite).map((product) => product.id),
      ...petState.favoriteProducts.map((product) => product.id),
    ]),
  );
}

function syncProduct(product: Product) {
  replaceById(petState.products, product);
  petState.cart.forEach((line) => {
    if (line.productId === product.id) line.product = product;
  });
  if (product.favorite) {
    replaceById(petState.favoriteProducts, product);
  } else {
    removeById(petState.favoriteProducts, product.id);
  }
  syncFavoriteProductIds();
}

function syncPost(post: Post) {
  replaceById(petState.posts, post);
  if (post.isMine) {
    replaceById(petState.minePosts, post);
  } else {
    removeById(petState.minePosts, post.id);
  }
  if (post.favorite) {
    replaceById(petState.favoritePosts, post);
  } else {
    removeById(petState.favoritePosts, post.id);
  }
}

function removePostFromState(id: string) {
  removeById(petState.posts, id);
  removeById(petState.minePosts, id);
  removeById(petState.favoritePosts, id);
  petState.comments = petState.comments.filter((comment) => comment.postId !== id);
}

function syncComment(comment: PostComment) {
  replaceById(petState.comments, comment);
}

function syncOrder(order: Order) {
  replaceById(petState.orders, order);
}

function setCart(lines: CartLine[]) {
  petState.cart = lines;
  lines.forEach((line) => syncProduct(line.product));
}

export async function ensureStore(force = false) {
  if (petState.ready && !force) return;
  if (loadingStore && !force) return loadingStore;

  loadingStore = (async () => {
    await Promise.all([
      loadPosts(),
      loadProducts(),
      loadProfile(),
      loadCart(),
      loadOrders(),
      loadFavorites(),
      loadPets(),
      loadReminders(),
      loadMyPosts(),
    ]);
    petState.ready = true;
  })().finally(() => {
    loadingStore = undefined;
  });

  return loadingStore;
}

export async function resetLocalData() {
  try {
    uni.removeStorageSync(DRAFT_KEY);
  } catch (error) {
    console.warn("清理草稿失败", error);
  }
  petState.ready = false;
  await ensureStore(true);
}

export async function loadPosts() {
  const result = await requestSafely(() => communityApi.listPosts({ page: 0, size: 50 }));
  if (!result) return;
  petState.posts = result.items;
}

export async function loadProducts() {
  const result = await requestSafely(() => shopApi.listProducts({ page: 0, size: 50 }));
  if (!result) return;
  petState.products = result.items;
  syncFavoriteProductIds();
}

export async function loadProfile() {
  const profile = await requestSafely(() => profileApi.getProfile());
  if (profile) petState.user = profile;
}

export async function loadMyPosts() {
  const posts = await requestSafely(() => profileApi.getMyPosts());
  if (!posts) return;
  petState.minePosts = posts;
  petState.minePostsReady = true;
}

export async function loadFavorites() {
  const favorites = await requestSafely(() => profileApi.getFavorites());
  if (!favorites) return;
  petState.favoritePosts = favorites.posts;
  petState.favoriteProducts = favorites.products;
  petState.favoritesReady = true;
  syncFavoriteProductIds();
}

export async function loadCart() {
  const lines = await requestSafely(() => shopApi.getCart());
  if (lines) setCart(lines);
}

export async function loadOrders() {
  const orders = await requestSafely(() => shopApi.listOrders());
  if (orders) petState.orders = orders;
}

export async function loadPets() {
  const pets = await requestSafely(() => petCareApi.listPets());
  if (pets) petState.pets = pets;
}

export async function loadReminders() {
  const reminders = await requestSafely(() => petCareApi.listReminders());
  if (reminders) petState.reminders = reminders;
}

export async function loadPostDetail(id: string) {
  const post = await requestSafely(() => communityApi.getPost(id));
  if (post) syncPost(post);
  await loadComments(id);
  return post;
}

export async function loadProductDetail(id: string) {
  const product = await requestSafely(() => shopApi.getProduct(id));
  if (product) syncProduct(product);
  return product;
}

export async function loadComments(postId: string) {
  const comments = await requestSafely(() => communityApi.listComments(postId));
  if (!comments) return;
  petState.comments = [
    ...petState.comments.filter((comment) => comment.postId !== postId),
    ...comments,
  ];
}

export function getPostById(id: string) {
  return petState.posts.find((post) => post.id === id) || petState.minePosts.find((post) => post.id === id);
}

export function getMinePosts() {
  return petState.minePostsReady ? petState.minePosts : petState.posts.filter((post) => post.isMine);
}

export async function createPost(payload: Pick<Post, "title" | "content" | "category" | "images">) {
  const post = await requestSafely(() =>
    communityApi.createPost({
      ...payload,
      images: payload.images.length > 0 ? payload.images : [defaultPostImage],
    }),
  );
  if (!post) return undefined;
  syncPost(post);
  petState.minePostsReady = true;
  return post;
}

export async function updatePost(id: string, payload: Pick<Post, "title" | "content" | "category" | "images">) {
  const post = await requestSafely(() =>
    communityApi.updatePost(id, {
      ...payload,
      images: payload.images.length > 0 ? payload.images : [defaultPostImage],
    }),
  );
  if (!post) return undefined;
  syncPost(post);
  return post;
}

export async function deletePost(id: string) {
  const result = await requestSafely(() => communityApi.deletePost(id));
  if (result === undefined) return false;
  removePostFromState(id);
  return true;
}

export async function increasePostViews(id: string) {
  return loadPostDetail(id);
}

export async function togglePostLike(id: string) {
  const post = await requestSafely(() => communityApi.togglePostLike(id));
  if (post) syncPost(post);
}

export async function togglePostFavorite(id: string) {
  const post = await requestSafely(() => communityApi.togglePostFavorite(id));
  if (post) syncPost(post);
  await loadFavorites();
}

export function getFavoritePosts() {
  return petState.favoritesReady ? petState.favoritePosts : petState.posts.filter((post) => post.favorite);
}

export function getCommentsByPostId(postId: string) {
  return petState.comments
    .filter((comment) => comment.postId === postId)
    .sort((left, right) => new Date(right.createdAt).getTime() - new Date(left.createdAt).getTime());
}

export function getHotCommentsByPostId(postId: string) {
  return getCommentsByPostId(postId)
    .filter((comment) => comment.likes > 0)
    .sort((left, right) => right.likes - left.likes)
    .slice(0, 2);
}

export async function createComment(postId: string, content: string) {
  const normalizedContent = content.trim();
  if (!normalizedContent) return undefined;

  const comment = await requestSafely(() => communityApi.createComment(postId, normalizedContent));
  if (!comment) return undefined;
  syncComment(comment);
  return comment;
}

export async function deleteComment(commentId: string) {
  const result = await requestSafely(() => communityApi.deleteComment(commentId));
  if (result === undefined) return false;
  removeById(petState.comments, commentId);
  return true;
}

export async function toggleCommentLike(commentId: string) {
  const comment = await requestSafely(() => communityApi.toggleCommentLike(commentId));
  if (comment) syncComment(comment);
}

export function getProductById(id: string) {
  return (
    petState.products.find((product) => product.id === id) ||
    petState.favoriteProducts.find((product) => product.id === id) ||
    petState.cart.find((line) => line.productId === id)?.product
  );
}

export function isProductFavorite(id: string) {
  return petState.favoriteProductIds.includes(id) || Boolean(getProductById(id)?.favorite);
}

export async function toggleProductFavorite(id: string) {
  const product = await requestSafely(() => shopApi.toggleProductFavorite(id));
  if (product) syncProduct(product);
  await loadFavorites();
}

export function getFavoriteProducts() {
  return petState.favoritesReady ? petState.favoriteProducts : petState.products.filter((product) => product.favorite);
}

export async function addToCart(productId: string, quantity = 1) {
  const lines = await requestSafely(() => shopApi.addCartItem(productId, quantity));
  if (lines) setCart(lines);
}

export function getCartLines(): CartLine[] {
  return petState.cart;
}

export function getCartCount() {
  return petState.cart.reduce((sum, item) => sum + item.quantity, 0);
}

export async function updateCartQuantity(productId: string, quantity: number) {
  const lines = await requestSafely(() => shopApi.updateCartItem(productId, { quantity: Math.max(1, quantity) }));
  if (lines) setCart(lines);
}

export async function toggleCartItem(productId: string) {
  const item = petState.cart.find((cartItem) => cartItem.productId === productId);
  if (!item) return;
  const lines = await requestSafely(() => shopApi.updateCartItem(productId, { selected: !item.selected }));
  if (lines) setCart(lines);
}

export async function toggleCartAll(selected: boolean) {
  const lines = await requestSafely(() => shopApi.selectAllCart(selected));
  if (lines) setCart(lines);
}

export async function removeCartItems(productIds: string[]) {
  const lines = await requestSafely(() => shopApi.removeCartItems(productIds));
  if (lines) setCart(lines);
}

export async function checkoutSelected() {
  const order = await requestSafely(() => shopApi.checkout());
  if (!order) return undefined;
  syncOrder(order);
  await loadCart();
  return order;
}

export async function buyNow(productId: string, quantity = 1) {
  const order = await requestSafely(() => shopApi.buyNow(productId, quantity));
  if (!order) return undefined;
  syncOrder(order);
  return order;
}

export async function completeOrder(orderId: string) {
  const order = await requestSafely(() => shopApi.completeOrder(orderId));
  if (order) syncOrder(order);
}

export async function deleteOrder(orderId: string) {
  const result = await requestSafely(() => shopApi.deleteOrder(orderId));
  if (result !== undefined) removeById(petState.orders, orderId);
}

export async function createPet(payload: Omit<PetProfile, "id" | "createdAt">) {
  const pet = await requestSafely(() => petCareApi.createPet(payload));
  if (!pet) return undefined;
  replaceById(petState.pets, pet);
  return pet;
}

export async function updatePet(id: string, payload: Omit<PetProfile, "id" | "createdAt">) {
  const pet = await requestSafely(() => petCareApi.updatePet(id, payload));
  if (!pet) return undefined;
  replaceById(petState.pets, pet);
  return pet;
}

export async function deletePet(id: string) {
  const result = await requestSafely(() => petCareApi.deletePet(id));
  if (result === undefined) return false;
  removeById(petState.pets, id);
  petState.reminders = petState.reminders.filter((reminder) => reminder.petId !== id);
  return true;
}

export async function createReminder(payload: Omit<PetReminder, "id" | "createdAt" | "done"> & { done?: boolean }) {
  const reminder = await requestSafely(() => petCareApi.createReminder(payload));
  if (!reminder) return undefined;
  replaceById(petState.reminders, reminder);
  return reminder;
}

export async function updateReminder(
  id: string,
  payload: Omit<PetReminder, "id" | "createdAt" | "done"> & { done?: boolean },
) {
  const reminder = await requestSafely(() => petCareApi.updateReminder(id, payload));
  if (!reminder) return undefined;
  replaceById(petState.reminders, reminder);
  return reminder;
}

export async function toggleReminderDone(id: string) {
  const reminder = await requestSafely(() => petCareApi.toggleReminder(id));
  if (reminder) replaceById(petState.reminders, reminder);
}

export async function deleteReminder(id: string) {
  const result = await requestSafely(() => petCareApi.deleteReminder(id));
  if (result !== undefined) removeById(petState.reminders, id);
}

export function getUpcomingReminders(limit = 3) {
  return [...petState.reminders]
    .filter((reminder) => !reminder.done)
    .sort((left, right) => left.date.localeCompare(right.date))
    .slice(0, limit);
}

export async function updateUser(payload: Partial<UserProfile>) {
  const nextProfile = {
    ...petState.user,
    ...payload,
    nickname: payload.nickname ?? petState.user.nickname,
    avatar: payload.avatar ?? petState.user.avatar,
    bio: payload.bio ?? petState.user.bio,
  };
  const profile = await requestSafely(() => profileApi.updateProfile(nextProfile));
  if (!profile) return undefined;
  petState.user = profile;
  petState.posts.forEach((post) => {
    if (post.isMine) {
      post.authorName = profile.nickname;
      post.authorAvatar = profile.avatar;
    }
  });
  petState.minePosts.forEach((post) => {
    post.authorName = profile.nickname;
    post.authorAvatar = profile.avatar;
  });
  return profile;
}
