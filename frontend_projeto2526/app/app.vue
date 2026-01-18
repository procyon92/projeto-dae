<script setup>
import { onMounted } from 'vue'
import { useAuthStore } from '~/stores/auth-store'

const authStore = useAuthStore()

// Lógica da Ficha 8:
// onMounted só acontece no browser, por isso o localStorage está disponível.
// Isto restaura a sessão se o utilizador fizer Refresh (F5)
onMounted(() => {
  authStore.checkAuth()
})
</script>

<template>
  <div>
    <NuxtLayout>
      <NuxtPage />
    </NuxtLayout>
  </div>
</template>