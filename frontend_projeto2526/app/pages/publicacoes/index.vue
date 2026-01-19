<template>
  <div class="container mt-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h2><i class="bi bi-journal-bookmark-fill me-2"></i>Publicações Científicas</h2>

      <nuxt-link to="/publicacoes" class="btn btn-primary shadow-sm">
        <i class="bi bi-plus-circle me-2"></i>Nova Publicação
      </nuxt-link>
    </div>

    <div
        v-if="message"
        :class="`alert alert-${messageType} alert-dismissible fade show shadow-sm`"
        role="alert"
    >
      <i v-if="messageType === 'success'" class="bi bi-check-circle-fill me-2"></i>
      <i v-else class="bi bi-exclamation-triangle-fill me-2"></i>
      {{ message }}
      <button type="button" class="btn-close" @click="message = ''"></button>
    </div>

    <div class="card shadow-sm border-0">
      <div class="card-body p-0">
        <table class="table table-hover align-middle mb-0">
          <thead class="table-light">
          <tr>
            <th class="ps-4">ID</th>
            <th>Título</th>
            <th>Área Científica</th>
            <th>Tipo</th>
            <th>Confidencialidade</th>
            <th>Autores</th>
            <th class="text-end pe-4">Ações</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="pub in publicacoes" :key="pub.id">
            <td class="ps-4 text-muted">#{{ pub.id }}</td>
            <td class="fw-bold">{{ pub.titulo }}</td>
            <td>{{ pub.areaCientifica }}</td>
            <td>
                <span class="badge bg-light text-dark border">
                  {{ pub.tipo }}
                </span>
            </td>
            <td>
                <span v-if="!pub.confidencial" class="badge rounded-pill bg-success">
                  <i class="bi bi-unlock me-1"></i>Não Confidencial
                </span>
              <span v-else class="badge rounded-pill bg-warning text-dark">
                  <i class="bi bi-lock-fill me-1"></i>Confidencial
                </span>
            </td>

            <td>
              <div class="d-flex flex-wrap gap-1">
                <span
                    v-for="autor in pub.autores"
                    :key="autor"
                    class="badge bg-info text-dark opacity-75"
                    style="font-size: 0.8rem;"
                >
                  <i class="bi bi-person-fill me-1"></i>{{ autor }}
                </span>
                <span v-if="!pub.autores || pub.autores.length === 0" class="text-muted small">
                  Sem autores
    </span>
              </div>
            </td>
            <td class="text-end pe-4">
              <div class="btn-group btn-group-sm">
                <nuxt-link
                    :to="`/publicacoes/${pub.id}`"
                    class="btn btn-outline-secondary"
                    title="Ver Detalhes"
                >
                  <i class="bi bi-eye"></i>
                </nuxt-link>

                <template v-if="podeGerir(pub)">
                  <nuxt-link
                      :to="`/publicacoes/${pub.id}/editar`"
                      class="btn btn-outline-primary"
                      title="Editar"
                  >
                    <i class="bi bi-pencil"></i>
                  </nuxt-link>

                  <button
                      @click="removerPublicacao(pub)"
                      class="btn btn-outline-danger"
                      title="Remover"
                  >
                    <i class="bi bi-trash"></i>
                  </button>
                </template>
              </div>
            </td>
          </tr>
          </tbody>
        </table>

        <div v-if="publicacoes.length === 0" class="text-center py-5 text-muted">
          <div v-if="loading" class="spinner-border text-primary mb-2" role="status"></div>
          <p class="mb-0">
            {{ loading ? "A carregar publicações..." : "Não existem publicações disponíveis." }}
          </p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import {useAuthStore} from "~/stores/auth-store";

const authStore = useAuthStore();
const config = useRuntimeConfig();

const publicacoes = ref([]);
const loading = ref(true);
const message = ref("");
const messageType = ref("info");

// Função para validar se o utilizador atual pode Editar/Remover
function podeGerir(pub) {
  // 1. Se não estiver logado, não pode fazer nada
  if (!authStore.user) return false;

  // 2. Se for Admin ou Responsável, tem permissão total
  if (authStore.isAdmin || authStore.isResponsavel) return true;

  // Como o PublicacaoDTO agora já tem 'autores', isto já não falha!
  return pub.autores?.includes(authStore.user.username);
}

// Função para procurar as publicações no Backend (Ficha 6/8)
async function fetchPublicacoes() {
  loading.value = true;
  try {
    const data = await $fetch(`${config.public.apiBase}/publicacoes`, {
      headers: {
        Authorization: `Bearer ${authStore.token}`
      }
    });
    publicacoes.value = data;
  } catch (e) {
    message.value = "Erro ao carregar publicações.";
    messageType.value = "danger";
  } finally {
    loading.value = false;
  }
}

async function removerPublicacao(pub) {
  if (!confirm(`Deseja remover a publicação: ${pub.titulo}?`)) return;

  try {
    await $fetch(`${config.public.apiBase}/publicacoes/${pub.id}`, {
      method: 'DELETE',
      headers: {Authorization: `Bearer ${authStore.token}`}
    });
    message.value = "Publicação removida com sucesso!";
    messageType.value = "success";
    fetchPublicacoes(); // Atualiza a lista
  } catch (e) {
    message.value = "Erro ao remover publicação.";
    messageType.value = "danger";
  }
}

onMounted(() => {
  fetchPublicacoes();
});
</script>