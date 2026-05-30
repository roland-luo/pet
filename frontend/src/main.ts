import { createSSRApp } from "vue";
import uviewPlus from "uview-plus";
import App from "./App.vue";
import { ensureStore } from "@/store/pet";

export function createApp() {
  const app = createSSRApp(App);
  app.use(uviewPlus);
  void ensureStore();

  return {
    app,
  };
}
