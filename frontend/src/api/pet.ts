import { request, type PageResponse } from "@/api/client";
import type {
  CartLine,
  Order,
  PetProfile,
  PetReminder,
  Post,
  PostCategory,
  PostComment,
  Product,
  ProductCategory,
  ReminderType,
  UserProfile,
} from "@/types/domain";

type QueryValue = string | number | boolean | undefined | null;

type ListParams<TCategory extends string> = Record<string, QueryValue> & {
  category?: TCategory;
  keyword?: string;
  page?: number;
  size?: number;
};

type PostPayload = Pick<Post, "title" | "content" | "category" | "images">;
type ProfilePayload = Required<UserProfile>;
type PetPayload = Omit<PetProfile, "id" | "createdAt">;
type ReminderPayload = Omit<PetReminder, "id" | "createdAt" | "done"> & { done?: boolean };

export const communityApi = {
  listPosts: (params: ListParams<PostCategory> = {}) =>
    request<PageResponse<Post>>({ path: "/posts", query: params }),
  getPost: (id: string) => request<Post>({ path: `/posts/${id}` }),
  createPost: (data: PostPayload) => request<Post>({ path: "/posts", method: "POST", data }),
  updatePost: (id: string, data: PostPayload) => request<Post>({ path: `/posts/${id}`, method: "PUT", data }),
  deletePost: (id: string) => request<void>({ path: `/posts/${id}`, method: "DELETE" }),
  togglePostLike: (id: string) => request<Post>({ path: `/posts/${id}/like`, method: "POST" }),
  togglePostFavorite: (id: string) => request<Post>({ path: `/posts/${id}/favorite`, method: "POST" }),
  listComments: (postId: string) => request<PostComment[]>({ path: `/posts/${postId}/comments` }),
  createComment: (postId: string, content: string) =>
    request<PostComment>({ path: `/posts/${postId}/comments`, method: "POST", data: { content } }),
  deleteComment: (id: string) => request<void>({ path: `/comments/${id}`, method: "DELETE" }),
  toggleCommentLike: (id: string) => request<PostComment>({ path: `/comments/${id}/like`, method: "POST" }),
};

export const shopApi = {
  listProducts: (params: ListParams<ProductCategory> = {}) =>
    request<PageResponse<Product>>({ path: "/products", query: params }),
  getProduct: (id: string) => request<Product>({ path: `/products/${id}` }),
  toggleProductFavorite: (id: string) => request<Product>({ path: `/products/${id}/favorite`, method: "POST" }),
  getCart: () => request<CartLine[]>({ path: "/cart" }),
  addCartItem: (productId: string, quantity = 1) =>
    request<CartLine[]>({ path: "/cart/items", method: "POST", data: { productId: Number(productId), quantity } }),
  updateCartItem: (productId: string, data: { quantity?: number; selected?: boolean }) =>
    request<CartLine[]>({ path: `/cart/items/${productId}`, method: "PUT", data }),
  selectAllCart: (selected: boolean) =>
    request<CartLine[]>({ path: "/cart/select-all", method: "PUT", query: { selected } }),
  removeCartItems: (productIds: string[]) =>
    request<CartLine[]>({
      path: "/cart/items",
      method: "DELETE",
      data: { productIds: productIds.map((id) => Number(id)) },
    }),
  checkout: () => request<Order>({ path: "/orders/checkout", method: "POST" }),
  buyNow: (productId: string, quantity = 1) =>
    request<Order>({ path: "/orders/buy-now", method: "POST", data: { productId: Number(productId), quantity } }),
  listOrders: () => request<Order[]>({ path: "/orders" }),
  completeOrder: (id: string) => request<Order>({ path: `/orders/${id}/complete`, method: "POST" }),
  deleteOrder: (id: string) => request<void>({ path: `/orders/${id}`, method: "DELETE" }),
};

export const profileApi = {
  getProfile: () => request<UserProfile>({ path: "/profile" }),
  updateProfile: (data: ProfilePayload) => request<UserProfile>({ path: "/profile", method: "PUT", data }),
  getMyPosts: () => request<Post[]>({ path: "/profile/posts" }),
  getFavorites: () => request<{ posts: Post[]; products: Product[] }>({ path: "/profile/favorites" }),
};

export const petCareApi = {
  listPets: () => request<PetProfile[]>({ path: "/pets" }),
  createPet: (data: PetPayload) => request<PetProfile>({ path: "/pets", method: "POST", data }),
  updatePet: (id: string, data: PetPayload) => request<PetProfile>({ path: `/pets/${id}`, method: "PUT", data }),
  deletePet: (id: string) => request<void>({ path: `/pets/${id}`, method: "DELETE" }),
  listReminders: () => request<PetReminder[]>({ path: "/reminders" }),
  listUpcomingReminders: (limit = 3) => request<PetReminder[]>({ path: "/reminders/upcoming", query: { limit } }),
  createReminder: (data: ReminderPayload) =>
    request<PetReminder>({
      path: "/reminders",
      method: "POST",
      data: { ...data, petId: Number(data.petId) },
    }),
  updateReminder: (id: string, data: ReminderPayload) =>
    request<PetReminder>({
      path: `/reminders/${id}`,
      method: "PUT",
      data: { ...data, petId: Number(data.petId) },
    }),
  toggleReminder: (id: string) => request<PetReminder>({ path: `/reminders/${id}/toggle`, method: "POST" }),
  deleteReminder: (id: string) => request<void>({ path: `/reminders/${id}`, method: "DELETE" }),
};
