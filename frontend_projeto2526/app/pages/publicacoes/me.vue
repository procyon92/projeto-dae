<template>
  <div class="container mt-5">
    <h2>As Minhas Publicações</h2>
    <hr>

    <div v-if="pending" class="text-center py-5">
      <div class="spinner-border text-primary" role="status"></div>
    </div>

    <div v-else-if="publicacoes.length === 0" class="alert alert-info">
      Ainda não submeteste nenhuma publicação.
    </div>

    <div v-else class="row">
      <div v-for="pub in publicacoes" :key="pub.id" class="col-md-6 mb-3">
        <div class="card shadow-sm border-0">
          <div class="card-body">
            <div class="d-flex justify-content-between align-items-start">
              <h5 class="card-title text-primary">{{ pub.titulo }}</h5>
              <span v-if="pub.confidencial" class="badge bg-warning text-dark">
                <i class="bi bi-lock-fill"></i> Confidencial
              </span>
            </div>
            <p class="card-text text-muted">{{ pub.tipo }} | {{ pub.dataPublicacao }}</p>
            <NuxtLink :to="`/publicacoes/${pub.id}`" class="btn btn-sm btn-primary">
              Ver Detalhes
            </NuxtLink>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useAuthStore } from '~/stores/auth-store'

// Segurança: Garante que só utilizadores logados acedem
definePageMeta({ middleware: 'auth' })

const authStore = useAuthStore()
const config = useRuntimeConfig()

// Usamos useFetch (padrão Nuxt) em vez do fetch nativo
// O useFetch lida melhor com o estado de 'pending' e erros
const { data: publicacoes, pending, error } = await useFetch(`${config.public.apiBase}/publicacoes/me`, {
  headers: {
    // Buscamos o token diretamente da Store
    Authorization: `Bearer ${authStore.token}`
  },
  // Inicializa como array vazio caso falhe
  default: () => []
})

// Debug: Caso continues a receber 401, verifica o token no log do browser
if (error.value) {
  console.error("Erro no pedido /me:", error.value.statusCode, error.value.data)
}
</script>