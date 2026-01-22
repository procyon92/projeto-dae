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
  </div>
</template>

<script setup>
// Props: Recebe a lista de logs
const props = defineProps({
  logs: {
    type: Array,
    required: true,
    default: () => []
  }
});

// Helper: Formata o texto do tipo (Ex: UPLOAD_FILE -> UPLOAD FILE)
function formatType(type) {
  if (!type) return "N/A";
  return type.replace(/_/g, ' '); 
}

// Helper: Verifica se é conteúdo apagado (Sem ID de publicação)
function isDeletedContent(log) {
  return log.type && log.type.toUpperCase().includes('REMOCAO') && !log.publicacaoId;
}

// Helper: Define a cor do Badge (Focado APENAS em Publicações)
function getBadgeClass(type) {
  const baseClass = "badge rounded-pill border px-3 py-2 fw-bold small ";
  
  if (!type) return baseClass + "bg-secondary bg-opacity-10 text-secondary border-secondary";

  const t = type.toUpperCase();

  // Verde: Criação de conteúdo (Uploads)
  if (t.includes('UPLOAD') || t.includes('CRIACAO')) {
    return baseClass + "bg-success bg-opacity-10 text-success border-success";
  }
  
  // Amarelo: Alteração de conteúdo (Edições, Visibilidade)
  if (t.includes('EDICAO') || t.includes('UPDATE')) {
    return baseClass + "bg-warning bg-opacity-10 text-warning border-warning";
  }
  
  // Vermelho: Destruição de conteúdo (Remoções)
  if (t.includes('REMOCAO') || t.includes('DELETE')) {
    return baseClass + "bg-danger bg-opacity-10 text-danger border-danger";
  }

  // Default (Cinzento): Tudo o resto (Login, Sistema, etc.) fica sem destaque visual
  return baseClass + "bg-secondary bg-opacity-10 text-secondary border-secondary";
}
</script>

<style scoped>
.table > :not(caption) > * > * {
  padding: 1rem 0.5rem;
}
</style>