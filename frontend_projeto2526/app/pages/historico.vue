<template>
  <div class="container mt-5 mb-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <div>
        <h3 class="fw-bold text-dark mb-0">
          <i class="bi bi-clock-history text-primary me-2"></i>O meu Histórico
        </h3>
        <span class="text-muted small"
          >Consulte a sua atividade recente na plataforma</span
        >
      </div>

      <div class="d-flex gap-2">
        <button
          @click="refresh"
          class="btn btn-white border shadow-sm text-primary"
          :disabled="pending"
          title="Atualizar lista"
        >
          <i
            class="bi bi-arrow-clockwise"
            :class="{ 'spin-icon': pending }"
          ></i>
          <span class="d-none d-md-inline ms-1">Atualizar</span>
        </button>

        <nuxt-link to="/perfil" class="btn btn-outline-secondary shadow-sm">
          <i class="bi bi-person me-1"></i> Perfil
        </nuxt-link>
      </div>
    </div>

    <div class="row g-3 mb-4">
      <div class="col-md-12">
        <div class="card border-0 shadow-sm rounded-4 p-3 bg-white">
          <div class="d-flex align-items-center">
            <div
              class="bg-primary bg-opacity-10 text-primary p-3 rounded-circle me-3"
            >
              <i class="bi bi-list-check fs-4"></i>
            </div>
            <div>
              <h6 class="text-muted small mb-0 text-uppercase">
                Total de Ações
              </h6>
              <h3 class="fw-bold mb-0">{{ totalItems }}</h3>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="card border-0 shadow-lg rounded-4 overflow-hidden">
      <div v-if="pending" class="text-center py-5">
        <div class="spinner-border text-primary" role="status"></div>
        <p class="text-muted mt-2">A carregar a sua atividade...</p>
      </div>

      <div v-else-if="error" class="text-center py-5">
        <div class="text-danger mb-3">
          <i class="bi bi-emoji-frown fs-1"></i>
        </div>
        <h5 class="fw-bold">Não foi possível carregar o histórico</h5>
        <p class="text-muted">Ocorreu um erro ao comunicar com o servidor.</p>
        <button
          @click="refresh"
          class="btn btn-primary btn-sm rounded-pill px-4"
        >
          Tentar Novamente
        </button>
      </div>

      <div v-else class="card-body p-0">
        <ActivityLogTable 
            :logs="logs" 
            :total-items="totalItems"
            :total-pages="totalPages"
            :current-page="currentPage"
            @change-page="handlePageChange"
        />
      </div>

      <div
        class="card-footer bg-light py-3 text-center text-muted small border-top-0"
      >
        <i class="bi bi-info-circle me-1"></i> Apenas você tem acesso a esta
        página.
      </div>
    </div>
  </div>
</template>

<script setup>
import { useAuthStore } from "~/stores/auth-store";

// Configurações da Página
definePageMeta({ middleware: "auth" });
useHead({ title: "O meu Histórico" });

const authStore = useAuthStore();
const config = useRuntimeConfig();

// --- ESTADO DA PAGINAÇÃO ---
const page = ref(1);
const limit = ref(10); // Para uso pessoal, 10 por página é suficiente

// --- FETCH COM REATIVIDADE AUTOMÁTICA ---
// Endpoint: /api/utilizadores/me/historico?page=1&limit=10
const {
  data: response, // Isto agora é o PaginatedDTO
  pending,
  error,
  refresh,
} = await useFetch(`${config.public.apiBase}/utilizadores/me/historico`, {
  headers: {
    Authorization: `Bearer ${authStore.token}`,
  },
  query: {
    page: page,
    limit: limit
  },
  key: "my-history",
  watch: [page], // Recarrega automaticamente quando 'page' muda
  lazy: true,
  retry: 1,
});

// --- DADOS COMPUTADOS (Extração do DTO) ---
const logs = computed(() => response.value?.data || []);
const totalItems = computed(() => response.value?.totalItems || 0);
const totalPages = computed(() => response.value?.totalPages || 1);
const currentPage = computed(() => response.value?.currentPage || 1);

// --- HANDLER DE MUDANÇA DE PÁGINA ---
function handlePageChange(newPage) {
  page.value = newPage; 
  // O 'watch' no useFetch trata do resto
  
  if (process.client) {
      window.scrollTo({ top: 0, behavior: 'smooth' });
  }
}
</script>

<style scoped>
.spin-icon {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>