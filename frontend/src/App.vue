<script setup lang="ts">
import { onLaunch, onShow, onHide } from "@dcloudio/uni-app";
import { ensureStore } from "@/store/pet";

onLaunch(() => {
  void ensureStore();
});
onShow(() => {
  void ensureStore();
});
onHide(() => {
  // Local data is persisted eagerly by the store.
});
</script>
<style lang="scss">
@import "uview-plus/theme.scss";
@import "uview-plus/index.scss";
@import "./styles/app.scss";
</style>
