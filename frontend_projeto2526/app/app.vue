<script setup>
import { useAuthStore } from '~/stores/auth-store'

const authStore = useAuthStore()
authStore.checkAuth()

</script>

<template>
  <div>
    <NuxtLayout>
      <NuxtPage />
    </NuxtLayout>
  </div>
</template>