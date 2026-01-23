<template>
  <div>
    <div class="table-responsive">
      <table class="table table-hover align-middle mb-0">
        <thead class="bg-light text-uppercase small text-muted">
          <tr>
            <th scope="col" class="ps-4" style="width: 20%;">Data</th>
            <th scope="col" style="width: 15%;">Tipo</th>
            <th scope="col">Descrição</th>
            <th scope="col" class="text-end pe-4" style="width: 10%;">Ações</th>
          </tr>
        </thead>
        <tbody class="border-top-0">
          
          <tr v-if="!logs || logs.length === 0">
            <td colspan="4" class="text-center py-5 text-muted">
              <i class="bi bi-inbox fs-1 d-block mb-2 opacity-25"></i>
              <span>Sem atividade registada.</span>
            </td>
          </tr>

          <tr v-for="log in logs" :key="log.id">
            
            <td class="ps-4 text-nowrap text-muted small">
              <i class="bi bi-calendar3 me-2 opacity-50"></i>
              {{ log.timestamp }}
            </td>

            <td>
              <span :class="getBadgeClass(log.type)">
                {{ formatType(log.type) }}
              </span>
            </td>

            <td>
              <span class="text-dark">{{ log.description }}</span>
              <span v-if="isDeletedContent(log)" class="badge bg-secondary ms-2" style="font-size: 0.65rem;">APAGADO</span>
            </td>

            <td class="text-end pe-4">
              <nuxt-link 
                v-if="log.publicacaoId" 
                :to="`/publicacoes/${log.publicacaoId}`" 
                class="btn btn-sm btn-outline-primary border-0 bg-primary bg-opacity-10 text-primary fw-bold"
                title="Ver Publicação Associada"
              >
                <i class="bi bi-box-arrow-up-right me-1"></i> Ver
              </nuxt-link>
              <span v-else class="text-muted opacity-25">-</span>
            </td>

          </tr>
        </tbody>
      </table>
    </div>

    <div v-if="totalPages > 1" class="d-flex justify-content-between align-items-center flex-wrap gap-2 p-3 border-top bg-light">
          
      <small class="text-muted text-nowrap">
        Total: <strong>{{ totalItems }}</strong> registos
      </small>

      <nav aria-label="Navegação de histórico">
        <ul class="pagination pagination-sm mb-0">
          
          <li class="page-item" :class="{ disabled: currentPage === 1 }">
            <button 
              class="page-link" 
              @click.prevent="onPageChange(currentPage - 1)"
              aria-label="Anterior"
            >
              <i class="bi bi-chevron-left"></i>
            </button>
          </li>

          <li 
            v-for="page in visiblePages" 
            :key="page" 
            class="page-item" 
            :class="{ active: page === currentPage }"
          >
            <button class="page-link" @click.prevent="onPageChange(page)">
              {{ page }}
            </button>
          </li>

          <li class="page-item" :class="{ disabled: currentPage === totalPages }">
            <button 
              class="page-link" 
              @click.prevent="onPageChange(currentPage + 1)"
              aria-label="Próximo"
            >
              <i class="bi bi-chevron-right"></i>
            </button>
          </li>

        </ul>
      </nav>
    </div>
  </div>
</template>

<script setup>
// Props: Recebe dados E metadados de paginação
const props = defineProps({
  logs: { type: Array, required: true, default: () => [] },
  totalItems: { type: Number, default: 0 },
  totalPages: { type: Number, default: 1 },
  currentPage: { type: Number, default: 1 }
});

// Emits: Comunica com o pai para pedir novos dados
const emit = defineEmits(['changePage']);

// Computed: Calcula quais números de página mostrar (ex: 1 2 3 4 5)
const visiblePages = computed(() => {
  const current = props.currentPage;
  const total = props.totalPages;
  const delta = 2; // Mostrar 2 páginas antes e depois da atual
  
  let start = Math.max(1, current - delta);
  let end = Math.min(total, current + delta);

  const pages = [];
  for (let i = start; i <= end; i++) {
    pages.push(i);
  }
  return pages;
});

// Action: Dispara o evento
function onPageChange(newPage) {
  if (newPage >= 1 && newPage <= props.totalPages && newPage !== props.currentPage) {
    emit('changePage', newPage);
  }
}

// --- Helpers Visuais (Mantidos iguais) ---
function formatType(type) {
  if (!type) return "N/A";
  return type.replace(/_/g, ' '); 
}

function isDeletedContent(log) {
  return log.type && log.type.toUpperCase().includes('REMOCAO') && !log.publicacaoId;
}

function getBadgeClass(type) {
  const baseClass = "badge rounded-pill border px-3 py-2 fw-bold small ";
  if (!type) return baseClass + "bg-secondary bg-opacity-10 text-secondary border-secondary";
  const t = type.toUpperCase();
  if (t.includes('UPLOAD') || t.includes('CRIACAO')) return baseClass + "bg-success bg-opacity-10 text-success border-success";
  if (t.includes('EDICAO') || t.includes('UPDATE')) return baseClass + "bg-warning bg-opacity-10 text-warning border-warning";
  if (t.includes('REMOCAO') || t.includes('DELETE')) return baseClass + "bg-danger bg-opacity-10 text-danger border-danger";
  return baseClass + "bg-secondary bg-opacity-10 text-secondary border-secondary";
}
</script>

<style scoped>
.table > :not(caption) > * > * {
  padding: 1rem 0.5rem;
}
/* Garantir que o cursor é ponteiro nos botões */
.page-link {
  cursor: pointer;
}
</style>