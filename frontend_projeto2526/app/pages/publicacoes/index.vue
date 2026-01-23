<template>
  <div class="container mt-5 mb-5">
    <transition name="fade">
      <div v-if="message" :class="`alert alert-${messageType} alert-dismissible fade show shadow-sm mb-4`" role="alert">
        <div class="d-flex align-items-center">
          <i v-if="messageType === 'success'" class="bi bi-check-circle-fill me-2 fs-5"></i>
          <i v-else class="bi bi-exclamation-triangle-fill me-2 fs-5"></i>
          <div><strong>Atenção:</strong> {{ message }}</div>
        </div>
        <button type="button" class="btn-close" @click="message = ''"></button>
      </div>
    </transition>

    <div class="card border-0 shadow-lg rounded-4 overflow-hidden">
      <div class="card-header bg-primary bg-gradient text-white py-3">
        <div class="d-flex justify-content-between align-items-center">
          <div class="d-flex align-items-center gap-2">
            <div class="bg-white bg-opacity-25 rounded-circle p-2 d-flex align-items-center justify-content-center" style="width: 40px; height: 40px;">
              <i class="bi bi-journal-bookmark-fill fs-5"></i>
            </div>
            <div>
              <h5 class="mb-0 fw-bold">Publicações Científicas</h5>
              <small class="text-white-50">Catálogo do Centro de Investigação</small>
            </div>
          </div>
          <nuxt-link to="/publicacoes/criar" class="btn btn-light text-primary fw-bold shadow-sm rounded-pill px-4">
            <i class="bi bi-plus-circle-fill me-2"></i>Nova
          </nuxt-link>
        </div>
      </div>

      <div class="card-body p-0">
        <div class="p-4 border-bottom bg-light">

          <div class="row g-3 mb-3">
            <div class="col-md-3">
              <input v-model="filtros.titulo" type="text" class="form-control" placeholder="Título" />
            </div>

            <div class="col-md-3">
              <input v-model="filtros.autor" type="text" class="form-control" placeholder="Autor" />
            </div>

            <div class="col-md-3">
              <input v-model="filtros.areaCientifica" type="text" class="form-control" placeholder="Área Científica" />
            </div>

            <div class="col-md-3">
              <input v-model="filtros.tags" type="text" class="form-control" placeholder="Tag (ex: AI, Java)" />
            </div>
          </div>

          <div class="row g-3 mb-3">
            <div class="col-md-3">
              <label class="form-label small text-muted mb-1">Data Início</label>
              <input v-model="filtros.dataInicio" type="date" class="form-control" />
            </div>

            <div class="col-md-3">
              <label class="form-label small text-muted mb-1">Data Fim</label>
              <input v-model="filtros.dataFim" type="date" class="form-control" />
            </div>

            <div class="col-md-6">
              <label class="form-label small text-muted mb-1">Palavras-chave</label>
              <input v-model="filtros.keywords" type="text" class="form-control"
                placeholder="Conteúdo exato (ex: Docker Compose)" />
            </div>
          </div>

          <div class="row g-3 align-items-end">
            <div class="col-md-4">
               <label class="form-label small text-muted mb-1">Ordenação</label>
               <select v-model="filtros.orderBy" class="form-select" @change="pesquisar">
                  <option value="">📅 Mais Recentes</option>
                  <option value="antigas">📅 Mais Antigas</option>
                  <option value="rating">⭐ Melhor Rating</option>
                  <option value="comentarios">💬 Mais Comentadas</option>
                  <option value="votos">🗳️ Mais Avaliadas<</option>
               </select>
            </div>

            <div class="col-md-4">
              <button @click="pesquisar" class="btn btn-primary w-100">
                <i class="bi bi-search me-1"></i> Pesquisar
              </button>
            </div>

            <div class="col-md-4">
              <button @click="limparFiltros" class="btn btn-outline-secondary w-100">
                <i class="bi bi-x-circle me-1"></i> Limpar Filtros
              </button>
            </div>
          </div>

        </div>

        <div v-if="loading" class="text-center py-5">
          <div class="spinner-border text-primary" role="status"></div>
          <p class="text-muted mt-2">A carregar catálogo...</p>
        </div>

        <div v-else-if="publicacoes.length === 0" class="text-center py-5 text-muted">
           <i class="bi bi-inbox fs-1 d-block mb-2"></i>
           Nenhuma publicação encontrada com estes filtros.
        </div>

        <div v-else class="table-responsive">
          <table class="table table-hover align-middle mb-0">
            <thead class="bg-light text-muted small text-uppercase">
            <tr>
              <th class="ps-4" style="width: 60px;">#</th>
              <th>Título & Área</th>
              <th>Métricas</th> <th>Estado</th>
              <th>Autores</th>
              <th class="text-end pe-4">Ações</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="pub in publicacoes" :key="pub.id">
              <td class="ps-4">
                <div class="id-badge">{{ pub.id }}</div>
              </td>
              <td>
                <div class="fw-bold text-dark text-truncate" style="max-width: 250px;" :title="pub.titulo">
                  {{ pub.titulo }}
                </div>
                <small class="text-muted">{{ pub.areaCientifica }}</small>
              </td>
              
              <td>
                 <div class="d-flex gap-2 small">
                    <span class="badge bg-warning text-dark" title="Rating Médio"><i class="bi bi-star-fill"></i> {{ pub.ratingMedio ? pub.ratingMedio.toFixed(1) : 'N/A' }}</span>
                    <span class="badge bg-info text-dark" title="Comentários"><i class="bi bi-chat-dots-fill"></i> {{ pub.numeroComentarios }}</span>
                 </div>
              </td>

              <td>
                <span v-if="!pub.confidencial" class="badge rounded-pill bg-success-subtle text-success border border-success-subtle">Pública</span>
                <span v-else class="badge rounded-pill bg-warning-subtle text-dark border border-warning-subtle">Confidencial</span>
              </td>

              <td>
                <div class="avatar-stack">
                  <div v-for="(autor, idx) in pub.autoresData?.slice(0, 3)" :key="autor.nome"
                       class="avatar-item" :style="{ zIndex: 10 - idx }">

                    <img v-if="autor.hasFoto"
                         :src="`${config.public.apiBase}/utilizadores/${autor.nome}/foto?v=${Date.now()}`"
                         @error="autor.hasFoto = false"
                         class="avatar-img shadow-sm"
                         :title="autor.nome">

                    <div v-else class="avatar-fallback shadow-sm" :title="autor.nome">
                      {{ autor.nome.charAt(0).toUpperCase() }}
                    </div>
                  </div>
                  <div v-if="pub.autoresData?.length > 3" class="avatar-more shadow-sm">
                    +{{ pub.autoresData.length - 3 }}
                  </div>
                </div>
              </td>

              <td class="text-end pe-4">
                <div class="btn-group">
                  <nuxt-link :to="`/publicacoes/${pub.id}`" class="btn btn-sm btn-outline-secondary border-0" title="Ver Detalhes">
                    <i class="bi bi-eye"></i>
                  </nuxt-link>

                  <template v-if="podeGerir(pub)">
                    <nuxt-link :to="`/publicacoes/${pub.id}/editar`" class="btn btn-sm btn-outline-primary border-0" title="Editar">
                      <i class="bi bi-pencil"></i>
                    </nuxt-link>

                    <button @click="removerPublicacao(pub)" class="btn btn-sm btn-outline-danger border-0" title="Apagar">
                      <i class="bi bi-trash"></i>
                    </button>
                  </template>
                </div>
              </td>
            </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
definePageMeta({
  middleware: 'auth' // O nome deve coincidir com o nome do ficheiro (auth.global.ts ou auth.ts)
})

import { useAuthStore } from "~/stores/auth-store";

const authStore = useAuthStore();
const config = useRuntimeConfig();

const publicacoes = ref([]);
const loading = ref(true);
const message = ref("");
const messageType = ref("info");

const filtros = ref({
  titulo: "",
  autor: "",
  areaCientifica: "",
  tags: "",
  keywords: "",
  dataInicio: "",
  dataFim: "",
  orderBy: "" // Campo Novo para Ordenação
});


function podeGerir(pub) {
  if (!authStore.user) return false;
  return authStore.isAdmin || authStore.isResponsavel || pub.autores?.includes(authStore.user.username);
}

// Carregamento inicial (usa o endpoint de pesquisa diretamente pois suporta filtros vazios e ordenação default)
async function fetchPublicacoes() {
    await pesquisar(); 
}

async function pesquisar() {
  loading.value = true;
  message.value = ""; 
  
  try {
    const query = buildQueryParams();
    console.log("Searching with:", query); // Log para debug

    // Chama o endpoint de pesquisa
    const data = await $fetch(`${config.public.apiBase}/publicacoes/pesquisa?${query}`, {
      headers: { Authorization: `Bearer ${authStore.token}` }
    });
    
    // Processamento dos dados recebidos para garantir que autoresData existe
    publicacoes.value = data.map(pub => ({
      ...pub,
      autoresData: pub.autores ? pub.autores.map(nome => ({ nome, hasFoto: true })) : []
    }));

  } catch (e) {
    console.error(e);
    message.value = "Erro ao carregar publicações. Verifique a consola.";
    messageType.value = "danger";
  } finally {
    loading.value = false;
  }
}

async function removerPublicacao(pub) {
  if (!confirm(`Deseja apagar permanentemente: "${pub.titulo}"?`)) return;
  try {
    await $fetch(`${config.public.apiBase}/publicacoes/${pub.id}`, {
      method: 'DELETE',
      headers: { Authorization: `Bearer ${authStore.token}` }
    });
    message.value = "Publicação removida com sucesso!";
    messageType.value = "success";
    pesquisar(); // Recarrega a lista
  } catch (e) {
    message.value = "Erro ao apagar publicação.";
    messageType.value = "danger";
  }
}

function buildQueryParams() {
  const params = new URLSearchParams();

  if (filtros.value.titulo) params.append("titulo", filtros.value.titulo);
  if (filtros.value.autor) params.append("autor", filtros.value.autor);
  if (filtros.value.areaCientifica) params.append("areaCientifica", filtros.value.areaCientifica);
  if (filtros.value.tags) params.append("tags", filtros.value.tags);
  
  // CORREÇÃO: Usar a variável correta 'filtros.value.keywords'
  if (filtros.value.keywords) params.append("keywords", filtros.value.keywords);

  if (filtros.value.dataInicio) params.append("dataInicio", filtros.value.dataInicio);
  if (filtros.value.dataFim) params.append("dataFim", filtros.value.dataFim);
  
  // NOVO: Adiciona a ordenação
  if (filtros.value.orderBy) params.append("orderBy", filtros.value.orderBy);

  return params.toString();
}

function limparFiltros() {
  // Reset de todos os campos
  filtros.value = {
    titulo: "",
    autor: "",
    areaCientifica: "",
    tags: "",
    keywords: "",
    dataInicio: "",
    dataFim: "",
    orderBy: ""
  };
  pesquisar();
}

onMounted(() => {
  fetchPublicacoes();
});
</script>

<style scoped>
.avatar-stack { display: flex; align-items: center; }
.avatar-item { width: 32px; height: 32px; margin-left: -10px; position: relative; }
.avatar-item:first-child { margin-left: 0; }

.avatar-img {
  width: 32px; height: 32px;
  border-radius: 50% !important;
  border: 2px solid #fff;
  object-fit: cover;
  display: block;
}

.avatar-fallback {
  width: 32px; height: 32px;
  border-radius: 50% !important;
  border: 2px solid #fff;
  background-color: #e0f2fe;
  color: #0369a1;
  display: flex; align-items: center; justify-content: center;
  font-size: 0.75rem; font-weight: bold;
}

.avatar-more {
  width: 32px; height: 32px;
  margin-left: -10px;
  border-radius: 50%;
  border: 2px solid #fff;
  background-color: #f8f9fa;
  color: #6c757d;
  display: flex; align-items: center; justify-content: center;
  font-size: 0.7rem; font-weight: bold;
}

.id-badge {
  width: 32px; height: 32px;
  background: rgba(13, 110, 253, 0.1);
  color: #0d6efd;
  border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  font-size: 0.75rem; font-weight: bold;
}

.fade-enter-active, .fade-leave-active { transition: opacity 0.4s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>