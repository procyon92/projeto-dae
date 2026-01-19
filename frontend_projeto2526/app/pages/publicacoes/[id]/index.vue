<template>
  <div class="container mt-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <div>
        <h2 class="mb-0">
          <i class="bi bi-file-earmark-post me-2"></i>Detalhes da Publicação
        </h2>
        <span class="text-muted">ID: {{ publicacaoId }}</span>
      </div>
      <button @click="router.back()" class="btn btn-outline-secondary btn-sm">
        <i class="bi bi-arrow-left"></i> Voltar
      </button>
    </div>

    <div v-if="pending" class="text-center py-5">
      <div class="spinner-border text-primary" role="status"></div>
    </div>
    <div v-else-if="error || !publicacao" class="alert alert-danger">
      Erro ao carregar os dados da publicação: {{ error?.data || 'Não encontrada.' }}
    </div>

    <div v-else class="row">
      <div class="col-md-4 mb-4">
        <div class="card shadow-sm border-0 h-100">
          <div class="card-body pt-4 text-center">
            <div class="mb-3">
              <i class="bi bi-journal-richtext display-1 text-primary"></i>
            </div>

            <h5 class="text-muted mb-3">Autores</h5>
            <div class="d-flex flex-column gap-2 mb-4">
              <span v-for="autor in publicacao.autores" :key="autor" class="fw-bold">
                <i class="bi bi-person-circle me-2 text-secondary"></i>{{ autor }}
              </span>
              <span v-if="!publicacao.autores?.length" class="text-muted small">Sem autores.</span>
            </div>

            <div class="mb-4">
              <label class="small text-muted d-block mb-1">Visibilidade</label>
              <span :class="getStatusBadgeClass(publicacao.confidencial)" class="fs-6 px-3 py-1">
                {{ publicacao.confidencial ? 'Confidencial' : 'Não Confidencial' }}
              </span>
            </div>

            <div v-if="podeGerir" class="d-grid gap-2 mb-3">
              <nuxt-link :to="`/publicacoes/${publicacaoId}/editar`" class="btn btn-primary">
                <i class="bi bi-pencil-square me-2"></i>Editar
              </nuxt-link>

              <button @click="toggleConfidencialidade" class="btn btn-outline-dark btn-sm">
                <i class="bi" :class="publicacao.confidencial ? 'bi-unlock' : 'bi-lock'"></i>
                {{ publicacao.confidencial ? 'Tornar Pública' : 'Tornar Confidencial' }}
              </button>

              <button @click="confirmarEliminacao" class="btn btn-outline-danger btn-sm">
                <i class="bi bi-trash me-1"></i> Eliminar
              </button>
            </div>
          </div>

          <ul class="list-group list-group-flush border-top">
            <li class="list-group-item d-flex justify-content-between">
              <span class="text-muted small">Área Científica</span>
              <span class="small fw-bold">{{ publicacao.areaCientifica }}</span>
            </li>
            <li class="list-group-item d-flex justify-content-between">
              <span class="text-muted small">Data Publicação</span>
              <span class="small fw-bold">{{ formatarData(publicacao.dataPublicacao) }}</span>
            </li>
            <li class="list-group-item d-flex justify-content-between">
              <span class="text-muted small">Tipo</span>
              <span class="badge bg-light text-dark border">{{ publicacao.tipo }}</span>
            </li>
            <li class="list-group-item d-flex justify-content-between">
              <span class="text-muted small">Rating Médio</span>
              <span class="small text-warning">
                <i class="bi bi-star-fill me-1"></i>{{ publicacao.ratingMedia || 0.0 }}
              </span>
            </li>
          </ul>
        </div>
      </div>

      <div class="col-md-8">
        <div class="card shadow-sm border-0 mb-4">
          <div class="card-header bg-white py-3">
            <h5 class="mb-0"><i class="bi bi-card-text me-2"></i>{{ publicacao.titulo }}</h5>
          </div>
          <div class="card-body">
            <h6 class="text-muted small text-uppercase fw-bold">Resumo</h6>
            <div class="p-3 bg-light rounded border text-secondary mb-4" style="min-height: 150px; white-space: pre-wrap;">
              {{ publicacao.resumo }}
            </div>

            <div class="row">
              <div class="col-md-6 mb-3">
                <h6 class="text-muted small text-uppercase fw-bold">Palavras-Chave</h6>
                <div class="d-flex flex-wrap gap-2">
                  <span v-for="pk in publicacao.palavrasChave" :key="pk" class="badge bg-info text-dark">
                    {{ pk }}
                  </span>
                  <span v-if="!publicacao.palavrasChave?.length" class="text-muted small">Nenhuma.</span>
                </div>
              </div>
              <div class="col-md-6 mb-3">
                <h6 class="text-muted small text-uppercase fw-bold">Tags</h6>
                <div class="d-flex flex-wrap gap-2">
                  <span v-for="tag in publicacao.tags" :key="tag" class="badge bg-secondary">
                    #{{ tag }}
                  </span>
                  <span v-if="!publicacao.tags?.length" class="text-muted small">Nenhuma.</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="card shadow-sm border-0">
          <div class="card-header bg-white py-3 d-flex justify-content-between">
            <h5 class="mb-0"><i class="bi bi-chat-dots me-2"></i>Comentários</h5>
            <span class="badge bg-primary rounded-pill">{{ publicacao.numeroComentarios }}</span>
          </div>
          <div class="card-body">
            <div v-for="(comentario, index) in publicacao.comentarios" :key="index" class="mb-3 pb-2 border-bottom">
              <p class="mb-1">{{ comentario }}</p>
            </div>
            <p v-if="!publicacao.comentarios?.length" class="text-center text-muted py-3">
              Ainda não existem comentários.
            </p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useAuthStore } from "~/stores/auth-store";

definePageMeta({ middleware: "auth" });

const route = useRoute();
const router = useRouter(); // Importa o router para controlar o histórico
const authStore = useAuthStore();
const config = useRuntimeConfig();
const publicacaoId = route.params.id;

// Pedido único para obter o DTO completo
const { data: publicacao, pending, error, refresh } = await useFetch(
    `${config.public.apiBase}/publicacoes/${publicacaoId}`,
    { headers: { Authorization: `Bearer ${authStore.token}` } }
);

// Lógica de Permissões
const podeGerir = computed(() => {
  if (!authStore.user || !publicacao.value) return false;
  // Admin ou Dono (usernameDono deve estar no DTO)
  return authStore.user.role === 'Administrador' ||
      authStore.user.username === publicacao.value.autores;
});

// Lógica de Badge para o booleano confidencial
function getStatusBadgeClass(isConfidencial) {
  return isConfidencial ? "badge bg-warning text-dark" : "badge bg-success";
}

// Alternar entre Confidencial e Público
async function toggleConfidencialidade() {
  try {
    await $fetch(`${config.public.apiBase}/publicacoes/${publicacaoId}/visibilidade`, {
      method: 'PATCH',
      headers: { Authorization: `Bearer ${authStore.token}` }
    });
    refresh(); // Atualiza os dados no ecrã
  } catch (err) {
    alert("Erro ao alterar visibilidade.");
  }
}

async function confirmarEliminacao() {
  if (confirm("Deseja eliminar permanentemente esta publicação?")) {
    try {
      await $fetch(`${config.public.apiBase}/publicacoes/${publicacaoId}`, {
        method: 'DELETE',
        headers: { Authorization: `Bearer ${authStore.token}` }
      });
      navigateTo('/publicacoes');
    } catch (err) {
      alert("Erro ao eliminar.");
    }
  }
}

function formatarData(data) {
  if (!data) return "N/A";
  return new Date(data).toLocaleDateString('pt-PT');
}
</script>