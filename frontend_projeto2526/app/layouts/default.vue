<script setup>
//import { useAuthStore } from "~/app/stores/auth-store.js";
//const router = useRouter()
//const authStore = useAuthStore()
//const {token} =  storeToRefs(authStore)
function logout() {
  authStore.logout();
  router.push("/");
}
</script>
<template>
  <nuxt-link to="/auth-test">Test</nuxt-link>
  |
  <nuxt-link to="/auth/login">Login</nuxt-link>
  |
  <nuxt-link to="/students">Students</nuxt-link>
  |
  <a v-if="token" href="#" @click.prevent="logout">Logout</a>
  <h1 class="p-5 bg-blue-500">Olá Mundo</h1>
  <div>
    <slot />
  </div>
</template>
