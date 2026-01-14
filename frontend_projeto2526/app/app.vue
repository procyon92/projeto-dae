<script setup lang="ts">
import { useAuthStore } from '~/stores/auth-store'

const authStore = useAuthStore()

// Lógica da Ficha 8:
// Ao montar a aplicação (F5 ou primeira visita), verifica se existe token no localStorage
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