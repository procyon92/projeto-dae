<template>
  <div class="container mt-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <div>
        <h2 class="mb-0">
          <i class="bi bi-file-earmark-post me-2"></i>Detalhes da Publicação
        </h2>
        <span class="text-muted">ID: {{ route.params.id }} </span>
      </div>
      <nuxt-link to="/publicacoes" class="btn btn-outline-secondary btn-sm">
        <i class="bi bi-arrow-left"></i> Voltar à Lista
      </nuxt-link>
    </div>

    <div v-if="pending" class="text-center py-5">
      <div class="spinner-border text-primary" role="status"></div>
    </div>

    <div v-else-if="error || !publicacao" class="alert alert-danger">
      Publicação não encontrada ou erro ao carregar os dados.
    </div>

    <div v-else class="row">
      <div class="col-md-4 mb-4">
        <div class="card shadow-sm border-0 h-100">
          <div class="card-body pt-4">
            <div class="text-center mb-4">
              <div class="mb-3">
                <i class="bi bi-file-post display-1 text-primary"></i>
              </div>
              <h5 class="text-muted mb-1">Autor</h5>
              <p class="fw-bold">@{{ publicacao.autor_username }}</p>
            </div>

            <div class="mb-4">
              <label class="small text-muted d-block mb-1">Estado</label>
              <div class="d-flex align-items-center">
                <span :class="getStatusBadgeClass(publicacao.status)" class="fs-6 px-3 py-1">
                  {{ publicacao.status }}
                </span>
              </div>
            </div>

            <div class="d-grid gap-2">
              <nuxt-link
                  :to="`/admin/publicacoes/${publicacao.id}/editar`"
                  class="btn btn-primary"
              >
                <i class="bi bi-pencil-square me-2"></i>Editar Conteúdo
              </nuxt-link>

              <button @click="toggleVisibilidade" class="btn btn-outline-dark btn-sm">
                <i class="bi" :class="publicacao.status === 'Publicado' ? 'bi-eye-slash' : 'bi-eye'"></i>
                {{ publicacao.status === 'Publicado' ? 'Ocultar' : 'Publicar' }}
              </button>

              <button @click="confirmarEliminacao" class="btn btn-outline-danger btn-sm">
                <i class="bi bi-trash me-1"></i> Eliminar
              </button>
            </div>
          </div>

          <ul class="list-group list-group-flush border-top">
            <li class="list-group-item d-flex justify-content-between">
              <span class="text-muted small">Criado em</span>
              <span class="small fw-bold">{{ formatarData(publicacao.created_at) }}</span>
            </li>
            <li class="list-group-item d-flex justify-content-between">
              <span class="text-muted small">Última Modificação</span>
              <span class="small fw-bold">{{ formatarData(publicacao.updated_at) }}</span>
            </li>
            <li class="list-group-item d-flex justify-content-between">
              <span class="text-muted small">Visualizações</span>
              <span class="badge bg-secondary rounded-pill">{{ publicacao.views || 0 }}</span>
            </li>
          </ul>
        </div>
      </div>

      <div class="col-md-8">
        <div class="card shadow-sm border-0 mb-4">
          <div class="card-header bg-white py-3">
            <h5 class="mb-0"><i class="bi bi-card-text me-2"></i>Conteúdo</h5>
          </div>
          <div class="card-body">
            <h3 class="mb-3">{{ publicacao.titulo }}</h3>
            <div class="p-3 bg-light rounded border text-secondary" style="min-height: 200px; white-space: pre-wrap;">
              {{ publicacao.corpo }}
            </div>
          </div>
        </div>

        <div class="card shadow-sm border-0">
          <div class="card-header bg-white py-3">
            <h5 class="mb-0"><i class="bi bi-clock-history me-2"></i>Histórico de Revisões</h5>
          </div>
          <div class="card-body p-0">
            <table class="table table-hover mb-0">
              <thead class="table-light">
              <tr>
                <th>Data</th>
                <th>Utilizador</th>
                <th>Ação</th>
              </tr>
              </thead>
              <tbody>
              <tr v-for="log in publicacao.historico" :key="log.id">
                <td class="text-muted small">{{ formatarData(log.data) }}</td>
                <td class="small">{{ log.utilizador }}</td>
                <td><span class="badge bg-light text-dark border">{{ log.acao }}</span></td>
              </tr>
              <tr v-if="!publicacao.historico?.length">
                <td colspan="3" class="text-center py-4 text-muted small">
                  Nenhuma alteração registada até ao momento.
                </td>
              </tr>
              </tbody>
            </table>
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
const authStore = useAuthStore();
const config = useRuntimeConfig();

const publicacaoId = route.params.id;

// Fetch dos dados da publicação
const { data: publicacao, pending, error, refresh } = await useFetch(
    `${config.public.apiBase}/publicacoes/${publicacaoId}`,
    {
      headers: { Authorization: `Bearer ${authStore.token}` }
    }
);

// Cores dos Badges conforme o estado da publicação
function getStatusBadgeClass(status) {
  switch (status) {
    case "Publicado": return "badge bg-success";
    case "Rascunho": return "badge bg-secondary";
    case "Arquivado": return "badge bg-dark";
    case "Pendente": return "badge bg-warning text-dark";
    default: return "badge bg-info text-dark";
  }
}

// Funções de Ação
async function toggleVisibilidade() {
  // Exemplo de lógica para alterar status
  const novoStatus = publicacao.value.status === 'Publicado' ? 'Arquivado' : 'Publicado';
  try {
    await $fetch(`${config.public.apiBase}/publicacoes/${publicacaoId}/status`, {
      method: 'PATCH',
      headers: { Authorization: `Bearer ${authStore.token}` },
      body: { status: novoStatus }
    });
    refresh();
  } catch (err) {
    alert("Erro ao alterar visibilidade");
  }
}

function confirmarEliminacao() {
  if (confirm("Tem a certeza que deseja eliminar esta publicação permanentemente?")) {
    // Lógica para DELETE aqui
    console.log("Eliminar ID:", publicacaoId);
  }
}

function formatarData(dataString) {
  if (!dataString) return "N/A";
  return new Date(dataString).toLocaleString('pt-PT', {
    year: 'numeric', month: '2-digit', day: '2-digit',
    hour: '2-digit', minute: '2-digit'
  });
}
</script>