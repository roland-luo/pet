<template>
  <view class="page pets-page">
    <view class="top-panel">
      <view>
        <text class="page-title">宠物档案</text>
        <text class="page-desc">记录体重、疫苗、驱虫和过敏信息，把照顾计划放在一个地方。</text>
      </view>
      <button class="top-action" @tap="startCreatePet">
        <u-icon name="plus" color="#FFFFFF" size="30" />
      </button>
    </view>

    <view v-if="petState.pets.length" class="pet-list">
      <view v-for="pet in petState.pets" :key="pet.id" class="pet-card soft-card">
        <image class="pet-avatar" mode="aspectFill" :src="pet.avatar" />
        <view class="pet-info">
          <view class="pet-head">
            <text class="pet-name">{{ pet.name }}</text>
            <text class="pet-chip">{{ pet.species }}</text>
          </view>
          <text class="pet-meta">{{ pet.breed }} · {{ pet.birthday || "生日未填" }} · {{ pet.weight || "体重未填" }}</text>
          <view class="health-grid">
            <view class="health-item">
              <text class="health-label">疫苗</text>
              <text class="health-value">{{ pet.vaccine || "待补充" }}</text>
            </view>
            <view class="health-item">
              <text class="health-label">驱虫</text>
              <text class="health-value">{{ pet.deworm || "待补充" }}</text>
            </view>
            <view class="health-item wide">
              <text class="health-label">过敏信息</text>
              <text class="health-value">{{ pet.allergies || "暂未记录" }}</text>
            </view>
          </view>
          <view class="row-actions">
            <button class="mini-btn edit" @tap="editPet(pet)">编辑</button>
            <button class="mini-btn delete" @tap="removePet(pet.id)">删除</button>
          </view>
        </view>
      </view>
    </view>
    <view v-else class="empty-mini soft-card">
      <text>还没有宠物档案，先添加一个毛孩子吧。</text>
    </view>

    <view class="section-title">
      <text>{{ petEditingId ? "编辑档案" : "新增档案" }}</text>
      <button v-if="showPetForm" class="plain-link" @tap="resetPetForm">收起</button>
    </view>
    <view v-if="showPetForm" class="form-card soft-card">
      <button class="avatar-picker" @tap="choosePetAvatar">
        <image class="form-avatar" mode="aspectFill" :src="petForm.avatar" />
        <text>更换头像</text>
      </button>
      <input v-model.trim="petForm.name" class="form-input" maxlength="16" placeholder="宠物名字" />
      <view class="two-col">
        <input v-model.trim="petForm.species" class="form-input" maxlength="12" placeholder="物种，如猫咪/狗狗" />
        <input v-model.trim="petForm.breed" class="form-input" maxlength="18" placeholder="品种" />
      </view>
      <picker mode="date" :value="petForm.birthday" @change="onBirthdayChange">
        <view class="picker-row">
          <text>生日</text>
          <text>{{ petForm.birthday || "选择日期" }}</text>
        </view>
      </picker>
      <input v-model.trim="petForm.weight" class="form-input" maxlength="12" placeholder="体重，如 4.2kg" />
      <textarea v-model.trim="petForm.vaccine" class="form-textarea" maxlength="80" placeholder="疫苗记录" />
      <textarea v-model.trim="petForm.deworm" class="form-textarea" maxlength="80" placeholder="驱虫记录" />
      <textarea v-model.trim="petForm.allergies" class="form-textarea" maxlength="80" placeholder="过敏信息" />
      <button class="primary-btn submit-btn" @tap="savePet">{{ petEditingId ? "保存档案" : "添加档案" }}</button>
    </view>
    <button v-else class="ghost-btn add-wide" @tap="startCreatePet">
      <u-icon name="plus" color="#3F7F68" size="30" />
      <text>添加宠物档案</text>
    </button>

    <view class="section-title">
      <text>护理提醒</text>
      <button class="plain-link" @tap="startCreateReminder">新增</button>
    </view>
    <view v-if="petState.reminders.length" class="reminder-list">
      <view
        v-for="reminder in sortedReminders"
        :key="reminder.id"
        class="reminder-card soft-card"
        :class="{ done: reminder.done }"
      >
        <button class="done-btn" :class="{ active: reminder.done }" @tap="toggleReminderDone(reminder.id)">
          <u-icon v-if="reminder.done" name="checkmark" color="#FFFFFF" size="24" />
        </button>
        <view class="reminder-content">
          <view class="reminder-head">
            <text class="reminder-title">{{ reminder.title }}</text>
            <text class="reminder-date">{{ reminder.date }}</text>
          </view>
          <text class="reminder-meta">{{ petName(reminder.petId) }} · {{ reminderTypeLabels[reminder.type] }}</text>
          <text v-if="reminder.note" class="reminder-note">{{ reminder.note }}</text>
          <view class="row-actions">
            <button class="mini-btn edit" @tap="editReminder(reminder)">编辑</button>
            <button class="mini-btn delete" @tap="removeReminder(reminder.id)">删除</button>
          </view>
        </view>
      </view>
    </view>
    <view v-else class="empty-mini soft-card">
      <text>暂无提醒，可以添加“下次驱虫”“疫苗复查”或“洗澡护理”。</text>
    </view>

    <view v-if="showReminderForm" class="form-card soft-card reminder-form">
      <picker :range="petOptions" range-key="name" :value="petIndex" @change="onPetChange">
        <view class="picker-row">
          <text>宠物</text>
          <text>{{ petOptions[petIndex]?.name || "请先添加宠物" }}</text>
        </view>
      </picker>
      <picker :range="reminderTypeOptions" range-key="label" :value="typeIndex" @change="onTypeChange">
        <view class="picker-row">
          <text>提醒类型</text>
          <text>{{ reminderTypeOptions[typeIndex].label }}</text>
        </view>
      </picker>
      <input v-model.trim="reminderForm.title" class="form-input" maxlength="24" placeholder="提醒标题" />
      <picker mode="date" :value="reminderForm.date" @change="onReminderDateChange">
        <view class="picker-row">
          <text>日期</text>
          <text>{{ reminderForm.date || "选择日期" }}</text>
        </view>
      </picker>
      <textarea v-model.trim="reminderForm.note" class="form-textarea" maxlength="80" placeholder="备注，比如剂量、地点或护理注意事项" />
      <view class="form-actions">
        <button class="ghost-btn" @tap="resetReminderForm">取消</button>
        <button class="primary-btn" @tap="saveReminder">{{ reminderEditingId ? "保存提醒" : "添加提醒" }}</button>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed, reactive, ref } from "vue";
import { onShow } from "@dcloudio/uni-app";
import {
  createPet,
  createReminder,
  deletePet,
  deleteReminder,
  loadPets,
  loadReminders,
  petState,
  toggleReminderDone,
  updatePet,
  updateReminder,
} from "@/store/pet";
import { reminderTypeLabels, type PetProfile, type PetReminder, type ReminderType } from "@/types/domain";

const defaultPetAvatar = "https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?auto=format&fit=crop&w=480&h=480&q=80";
const showPetForm = ref(false);
const petEditingId = ref("");
const showReminderForm = ref(false);
const reminderEditingId = ref("");
const petIndex = ref(0);
const typeIndex = ref(1);

const reminderTypeOptions: Array<{ label: string; value: ReminderType }> = [
  { label: reminderTypeLabels.feeding, value: "feeding" },
  { label: reminderTypeLabels.deworm, value: "deworm" },
  { label: reminderTypeLabels.vaccine, value: "vaccine" },
  { label: reminderTypeLabels.bath, value: "bath" },
  { label: reminderTypeLabels.checkup, value: "checkup" },
];

const petForm = reactive<Omit<PetProfile, "id" | "createdAt">>({
  name: "",
  species: "猫咪",
  breed: "",
  birthday: "",
  weight: "",
  vaccine: "",
  deworm: "",
  allergies: "",
  avatar: defaultPetAvatar,
});

const reminderForm = reactive<Omit<PetReminder, "id" | "createdAt" | "done">>({
  petId: "",
  type: "deworm",
  title: "",
  date: "",
  note: "",
});

const petOptions = computed(() => petState.pets);
const sortedReminders = computed(() =>
  [...petState.reminders].sort((left, right) => Number(left.done) - Number(right.done) || left.date.localeCompare(right.date)),
);

onShow(() => {
  void Promise.all([loadPets(), loadReminders()]);
});

function startCreatePet() {
  resetPetForm();
  showPetForm.value = true;
}

function resetPetForm() {
  petEditingId.value = "";
  showPetForm.value = false;
  Object.assign(petForm, {
    name: "",
    species: "猫咪",
    breed: "",
    birthday: "",
    weight: "",
    vaccine: "",
    deworm: "",
    allergies: "",
    avatar: defaultPetAvatar,
  });
}

function editPet(pet: PetProfile) {
  petEditingId.value = pet.id;
  showPetForm.value = true;
  Object.assign(petForm, {
    name: pet.name,
    species: pet.species,
    breed: pet.breed,
    birthday: pet.birthday,
    weight: pet.weight,
    vaccine: pet.vaccine,
    deworm: pet.deworm,
    allergies: pet.allergies,
    avatar: pet.avatar,
  });
}

function choosePetAvatar() {
  uni.chooseImage({
    count: 1,
    sizeType: ["compressed"],
    sourceType: ["album", "camera"],
    success: (res) => {
      petForm.avatar = res.tempFilePaths[0];
    },
  });
}

function onBirthdayChange(event: { detail: { value: string | number } }) {
  petForm.birthday = String(event.detail.value);
}

async function savePet() {
  if (!petForm.name) {
    uni.showToast({ title: "请填写宠物名字", icon: "none" });
    return;
  }

  if (petEditingId.value) {
    const pet = await updatePet(petEditingId.value, { ...petForm });
    if (!pet) return;
    uni.showToast({ title: "档案已保存", icon: "success" });
  } else {
    const pet = await createPet({ ...petForm });
    if (!pet) return;
    petIndex.value = 0;
    if (!reminderForm.petId) reminderForm.petId = pet.id;
    uni.showToast({ title: "档案已添加", icon: "success" });
  }
  resetPetForm();
}

function removePet(id: string) {
  uni.showModal({
    title: "删除宠物档案",
    content: "会同时删除这个宠物的本地提醒，确认删除吗？",
    confirmColor: "#DD524D",
    success: async (res) => {
      if (res.confirm) await deletePet(id);
    },
  });
}

function startCreateReminder() {
  if (!petState.pets.length) {
    uni.showToast({ title: "请先添加宠物档案", icon: "none" });
    startCreatePet();
    return;
  }
  resetReminderForm();
  showReminderForm.value = true;
}

function resetReminderForm() {
  reminderEditingId.value = "";
  showReminderForm.value = false;
  petIndex.value = 0;
  typeIndex.value = 1;
  Object.assign(reminderForm, {
    petId: petState.pets[0]?.id || "",
    type: "deworm",
    title: "",
    date: "",
    note: "",
  });
}

function editReminder(reminder: PetReminder) {
  reminderEditingId.value = reminder.id;
  showReminderForm.value = true;
  petIndex.value = Math.max(0, petState.pets.findIndex((pet) => pet.id === reminder.petId));
  typeIndex.value = Math.max(0, reminderTypeOptions.findIndex((item) => item.value === reminder.type));
  Object.assign(reminderForm, {
    petId: reminder.petId,
    type: reminder.type,
    title: reminder.title,
    date: reminder.date,
    note: reminder.note,
  });
}

function onPetChange(event: { detail: { value: string | number } }) {
  petIndex.value = Number(event.detail.value);
  reminderForm.petId = petState.pets[petIndex.value]?.id || "";
}

function onTypeChange(event: { detail: { value: string | number } }) {
  typeIndex.value = Number(event.detail.value);
  reminderForm.type = reminderTypeOptions[typeIndex.value].value;
  if (!reminderForm.title) reminderForm.title = reminderTypeOptions[typeIndex.value].label;
}

function onReminderDateChange(event: { detail: { value: string | number } }) {
  reminderForm.date = String(event.detail.value);
}

async function saveReminder() {
  if (!reminderForm.petId) {
    uni.showToast({ title: "请选择宠物", icon: "none" });
    return;
  }
  if (!reminderForm.title || !reminderForm.date) {
    uni.showToast({ title: "请填写标题和日期", icon: "none" });
    return;
  }

  if (reminderEditingId.value) {
    const reminder = await updateReminder(reminderEditingId.value, { ...reminderForm });
    if (!reminder) return;
    uni.showToast({ title: "提醒已保存", icon: "success" });
  } else {
    const reminder = await createReminder({ ...reminderForm });
    if (!reminder) return;
    uni.showToast({ title: "提醒已添加", icon: "success" });
  }
  resetReminderForm();
}

async function removeReminder(id: string) {
  await deleteReminder(id);
}

function petName(id: string) {
  return petState.pets.find((pet) => pet.id === id)?.name || "未命名宠物";
}
</script>

<style scoped lang="scss">
.pets-page {
  padding-bottom: 120rpx;
}

.top-panel {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 220rpx;
  padding: 30rpx;
  border-radius: 26rpx;
  color: #ffffff;
  background: linear-gradient(135deg, #ff8a1c, #65c6a4);
  box-shadow: 0 18rpx 42rpx rgba(92, 65, 38, 0.12);
}

.page-title {
  display: block;
  font-size: 42rpx;
  font-weight: 950;
}

.page-desc {
  display: block;
  max-width: 510rpx;
  margin-top: 14rpx;
  color: rgba(255, 255, 255, 0.86);
  font-size: 25rpx;
  line-height: 1.5;
}

.top-action {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 76rpx;
  height: 76rpx;
  border-radius: 50%;
  background: rgba(47, 42, 37, 0.24);
}

.pet-card,
.reminder-card {
  display: flex;
  margin-top: 20rpx;
  padding: 20rpx;
}

.pet-avatar {
  width: 132rpx;
  height: 132rpx;
  flex: 0 0 132rpx;
  border-radius: 22rpx;
  background: #f4f8f2;
}

.pet-info,
.reminder-content {
  flex: 1;
  min-width: 0;
  margin-left: 18rpx;
}

.pet-head,
.reminder-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.pet-name,
.reminder-title {
  color: #2f2a25;
  font-size: 31rpx;
  font-weight: 900;
}

.pet-chip {
  padding: 6rpx 14rpx;
  border-radius: 999rpx;
  color: #3f7f68;
  background: #e7f7ef;
  font-size: 22rpx;
  font-weight: 800;
}

.pet-meta,
.reminder-meta,
.reminder-note {
  display: block;
  margin-top: 10rpx;
  color: #8a7566;
  font-size: 24rpx;
  line-height: 1.45;
}

.health-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12rpx;
  margin-top: 16rpx;
}

.health-item {
  min-width: 0;
  padding: 14rpx;
  border-radius: 16rpx;
  background: #fff8ef;
}

.health-item.wide {
  grid-column: 1 / -1;
}

.health-label {
  display: block;
  color: #b08f78;
  font-size: 21rpx;
}

.health-value {
  display: block;
  margin-top: 6rpx;
  color: #4b4038;
  font-size: 23rpx;
  line-height: 1.4;
}

.row-actions {
  display: flex;
  margin-top: 16rpx;
}

.mini-btn {
  height: 52rpx;
  padding: 0 24rpx;
  border-radius: 999rpx;
  font-size: 24rpx;
  font-weight: 800;
}

.mini-btn.edit {
  color: #3f7f68;
  background: #e7f7ef;
}

.mini-btn.delete {
  margin-left: 12rpx;
  color: #dd524d;
  background: #fff0ef;
}

.form-card {
  padding: 24rpx;
}

.avatar-picker {
  display: flex;
  align-items: center;
  margin-bottom: 18rpx;
  color: #8a7566;
  font-size: 24rpx;
  font-weight: 800;
}

.form-avatar {
  width: 92rpx;
  height: 92rpx;
  margin-right: 16rpx;
  border-radius: 20rpx;
  background: #f4f8f2;
}

.form-input,
.form-textarea,
.picker-row {
  width: 100%;
  margin-top: 14rpx;
  border-radius: 16rpx;
  color: #2f2a25;
  background: #fff8ef;
  font-size: 26rpx;
}

.form-input,
.picker-row {
  height: 76rpx;
  padding: 0 20rpx;
}

.picker-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #8a7566;
}

.picker-row text:last-child {
  color: #2f2a25;
  font-weight: 800;
}

.form-textarea {
  min-height: 118rpx;
  padding: 18rpx 20rpx;
  line-height: 1.5;
}

.two-col {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  column-gap: 14rpx;
}

.submit-btn,
.add-wide {
  margin-top: 18rpx;
}

.add-wide text {
  margin-left: 8rpx;
}

.done-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 42rpx;
  height: 42rpx;
  flex: 0 0 42rpx;
  margin-top: 8rpx;
  border: 2rpx solid #e7cfb8;
  border-radius: 50%;
  background: #ffffff;
}

.done-btn.active {
  border-color: #65c6a4;
  background: #65c6a4;
}

.reminder-card.done {
  opacity: 0.72;
}

.reminder-date {
  color: #ff8a1c;
  font-size: 24rpx;
  font-weight: 900;
}

.form-actions {
  display: grid;
  grid-template-columns: 220rpx 1fr;
  column-gap: 18rpx;
  margin-top: 18rpx;
}

.empty-mini {
  margin-top: 20rpx;
  padding: 28rpx;
  color: #8a7566;
  font-size: 26rpx;
  line-height: 1.5;
}
</style>
