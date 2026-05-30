export type PostCategory = "daily" | "help" | "knowledge" | "adoption";

export type ProductCategory = "food" | "daily" | "toy" | "health";

export type OrderStatus = "pending" | "completed";

export type ReminderType = "feeding" | "deworm" | "vaccine" | "bath" | "checkup";

export interface Post {
  id: string;
  title: string;
  content: string;
  category: PostCategory;
  images: string[];
  authorName: string;
  authorAvatar: string;
  createdAt: string;
  likes: number;
  liked: boolean;
  favorite: boolean;
  views: number;
  isMine?: boolean;
}

export interface PostComment {
  id: string;
  postId: string;
  content: string;
  authorName: string;
  authorAvatar: string;
  createdAt: string;
  likes: number;
  liked: boolean;
  isMine?: boolean;
}

export interface ProductParam {
  label: string;
  value: string;
}

export interface Product {
  id: string;
  name: string;
  category: ProductCategory;
  image: string;
  price: number;
  sales: number;
  stock: number;
  desc: string;
  tags: string[];
  params: ProductParam[];
  favorite?: boolean;
}

export interface CartItem {
  productId: string;
  quantity: number;
  selected: boolean;
}

export interface CartLine extends CartItem {
  product: Product;
  subtotal: number;
}

export interface OrderLine {
  productId: string;
  name: string;
  image: string;
  price: number;
  quantity: number;
}

export interface Order {
  id: string;
  items: OrderLine[];
  total: number;
  status: OrderStatus;
  createdAt: string;
}

export interface UserProfile {
  nickname: string;
  avatar: string;
  bio: string;
}

export interface PetProfile {
  id: string;
  name: string;
  species: string;
  breed: string;
  birthday: string;
  weight: string;
  vaccine: string;
  deworm: string;
  allergies: string;
  avatar: string;
  createdAt: string;
}

export interface PetReminder {
  id: string;
  petId: string;
  type: ReminderType;
  title: string;
  date: string;
  note: string;
  done: boolean;
  createdAt: string;
}

export const postCategoryLabels: Record<PostCategory, string> = {
  daily: "萌宠日常",
  help: "宠物求助",
  knowledge: "养宠知识",
  adoption: "宠物领养",
};

export const productCategoryLabels: Record<ProductCategory, string> = {
  food: "宠物食品",
  daily: "宠物用品",
  toy: "宠物玩具",
  health: "医疗保健",
};

export const orderStatusLabels: Record<OrderStatus, string> = {
  pending: "待付款",
  completed: "已完成",
};

export const reminderTypeLabels: Record<ReminderType, string> = {
  feeding: "喂养记录",
  deworm: "下次驱虫",
  vaccine: "疫苗复查",
  bath: "洗澡护理",
  checkup: "健康检查",
};
