<template>
  <div class="container mt-5 mb-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <div>
        <h3 class="fw-bold text-dark mb-0">
          <i class="bi bi-shield-lock-fill text-primary me-2"></i>Histórico
          Global
        </h3>
        <span class="text-muted small"
          >Registo de todas as atividades do sistema</span
        >
      </div>

      <div class="d-flex gap-2">
        <button
          @click="refresh"
          class="btn btn-light border shadow-sm"
          :disabled="pending"
        >
          <i
            class="bi bi-arrow-clockwise"
            :class="{ 'spin-icon': pending }"
          ></i>
          Atualizar
        </button>
      </div>
    </div>

    <div class="row g-3 mb-4">
      <div class="col-md-12">
        <div
          class="card border-0 shadow-sm rounded-3 p-3 bg-primary text-white bg-gradient"
        >
          <div class="d-flex align-items-center justify-content-between">
            <div>
              <h6 class="mb-1 text-white-50">Total de Registos</h6>
              <h3 class="fw-bold mb-0">{{ totalItems }}</h3>
            </div>
            <div class="fs-1 opacity-25">
              <i class="bi bi-database-fill"></i>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="card border-0 shadow-lg rounded-4 overflow-hidden">
      <div class="card-body p-0">
        <div v-if="pending" class="text-center py-5">
          <div class="spinner-border text-primary" role="status"></div>
          <p class="text-muted mt-2">A carregar registos...</p>
        </div>

        <div v-else-if="error" class="text-center py-5 text-danger">
          <i class="bi bi-exclamation-triangle-fill fs-1"></i>
          <p class="mt-2 fw-bold">Erro ao carregar o histórico.</p>
          <small
            >Verifique se o backend está a correr e se o endpoint
            <code>/api/historico</code> existe.</small
          >
        </div>

        <div v-else class="table-responsive">
          <table class="table table-hover align-middle mb-0">
            <thead class="bg-light text-uppercase small text-muted">
              <tr>
                <th scope="col" class="ps-4">Data</th>
                <th scope="col">Utilizador</th>
                <th scope="col">Tipo</th>
                <th scope="col">Descrição</th>
                <th scope="col" class="text-end pe-4">Ref.</th>
              </tr>
            </thead>
            <tbody class="border-top-0">
              <tr v-for="log in logs" :key="log.id">
                <td class="ps-4 text-nowrap text-muted small">
                  <i class="bi bi-calendar3 me-2 opacity-50"></i>
                  {{ log.timestamp }}
                </td>

                <td class="fw-bold text-primary">
                  <nuxt-link
                    :to="`/admin/utilizadores/${log.username}`"
                    class="text-decoration-none"
                  >
                    <i class="bi bi-person-circle me-1"></i>{{ log.username }}
                  </nuxt-link>
                </td>

                <td>
                  <span :class="getBadgeClass(log.type)">
                    {{ formatType(log.type) }}
                  </span>
                </td>

                <td>
                  <span class="text-dark">{{ log.description }}</span>
                  <span
                    v-if="isDeletedContent(log)"
                    class="badge bg-secondary ms-2"
                    style="font-size: 0.65rem"
                    >APAGADO</span
                  >
                </td>

                <td class="text-end pe-4">
                  <nuxt-link
                    v-if="log.publicacaoId"
                    :to="`/publicacoes/${log.publicacaoId}`"
                    class="btn btn-sm btn-outline-primary border-0 bg-primary bg-opacity-10 text-primary fw-bold"
                    title="Ver Publicação"
                  >
                    <i class="bi bi-box-arrow-up-right me-1"></i> Ver
                  </nuxt-link>
                  <span v-else class="text-muted text-opacity-25">-</span>
                </td>
              </tr>

              <tr v-if="logs.length === 0">
                <td colspan="5" class="text-center py-5 text-muted">
                  <i class="bi bi-inbox fs-1 d-block mb-2 opacity-25"></i>
                  <span>Não há registos de atividade no sistema.</span>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <div
        class="card-footer bg-light border-top py-3"
        v-if="!pending && !error"
      >
        <div
          class="d-flex justify-content-between align-items-center flex-wrap gap-2"
        >
          <small class="text-muted text-nowrap">
            A mostrar <strong>{{ logs.length }}</strong> de
            <strong>{{ totalItems }}</strong> registos
          </small>

          <nav v-if="totalPages > 1" aria-label="Navegação de histórico">
            <ul class="pagination pagination-sm mb-0">
              <li class="page-item" :class="{ disabled: currentPage === 1 }">
                <button
                  class="page-link"
                  @click="changePage(currentPage - 1)"
                  aria-label="Anterior"
                >
                  <i class="bi bi-chevron-left"></i>
                </button>
              </li>

              <li
                v-for="p in visiblePages"
                :key="p"
                class="page-item"
                :class="{ active: p === currentPage }"
              >
                <button class="page-link" @click="changePage(p)">
                  {{ p }}
                </button>
              </li>

              <li
                class="page-item"
                :class="{ disabled: currentPage === totalPages }"
              >
                <button
                  class="page-link"
                  @click="changePage(currentPage + 1)"
                  aria-label="Próximo"
                >
                  <i class="bi bi-chevron-right"></i>
                </button>
              </li>
            </ul>
          </nav>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useAuthStore } from "~/stores/auth-store";

definePageMeta({ middleware: "auth" });
useHead({ title: "Histórico Global" });

const authStore = useAuthStore();
const config = useRuntimeConfig();
const router = useRouter();

if (!authStore.isAdmin) {
  router.push("/");
}

// --- ESTADO DA PAGINAÇÃO ---
const page = ref(1);
const limit = ref(20); // Logs merecem listas maiores

// --- FETCH COM REATIVIDADE AUTOMÁTICA ---
// --- FETCH PROTEGIDO ---
const {
  data: response,
  pending,
  error,
  refresh,
} = await useFetch(`${config.public.apiBase}/historico`, {
  headers: {
    Authorization: `Bearer ${authStore.token}`,
  },
  query: {
    page: page,
    limit: limit,
  },
  // CRÍTICO: O pedido só é disparado se esta condição for verdadeira
  immediate: authStore.isAdmin,
  // Se não for admin, o pedido nem chega a sair do browser
  watch: [page],
  key: "global-history",
});

// --- COMPUTED PROPERTIES (Extrair dados do DTO) ---
// O backend agora devolve { data: [], totalItems: X, ... }
// Precisamos de extrair isso para variáveis usáveis

const logs = computed(() => {
  if (response.value && response.value.data) {
    return response.value.data;
  }
  return [];
});

const totalItems = computed(() => response.value?.totalItems || 0);
const totalPages = computed(() => response.value?.totalPages || 1);
const currentPage = computed(() => response.value?.currentPage || 1);

// Calcular páginas visíveis (Para não mostrar 100 botões se houver 100 páginas)
const visiblePages = computed(() => {
  const current = currentPage.value;
  const total = totalPages.value;
  const delta = 2; // Quantas páginas mostrar antes e depois da atual

  let start = Math.max(1, current - delta);
  let end = Math.min(total, current + delta);

  const pages = [];
  for (let i = start; i <= end; i++) {
    pages.push(i);
  }
  return pages;
});

// --- ACTIONS ---

function changePage(newPage) {
  if (newPage >= 1 && newPage <= totalPages.value) {
    page.value = newPage;
    // Scroll para o topo para melhor UX
    if (process.client) {
      window.scrollTo({ top: 0, behavior: "smooth" });
    }
  }
}

// --- HELPERS VISUAIS (Inalterados) ---

function formatType(type) {
  if (!type) return "N/A";
  return type.replace(/_/g, " ");
}

function isDeletedContent(log) {
  return (
    log.type && log.type.toUpperCase().includes("REMOCAO") && !log.publicacaoId
  );
}

function getBadgeClass(type) {
  const baseClass = "badge rounded-pill border px-3 py-2 fw-bold small ";

  if (!type)
    return (
      baseClass + "bg-secondary bg-opacity-10 text-secondary border-secondary"
    );

  const t = type.toUpperCase();

  if (t.includes("UPLOAD") || t.includes("CRIACAO")) {
    return baseClass + "bg-success bg-opacity-10 text-success border-success";
  }

  if (t.includes("EDICAO") || t.includes("UPDATE")) {
    return baseClass + "bg-warning bg-opacity-10 text-warning border-warning";
  }

  if (t.includes("REMOCAO") || t.includes("DELETE")) {
    return baseClass + "bg-danger bg-opacity-10 text-danger border-danger";
  }

  return (
    baseClass + "bg-secondary bg-opacity-10 text-secondary border-secondary"
  );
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

.table > :not(caption) > * > * {
  padding: 1rem 0.5rem;
}

.page-link {
  cursor: pointer;
}
</style>
