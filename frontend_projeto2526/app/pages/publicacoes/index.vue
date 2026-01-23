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
            <div class="bg-white bg-opacity-25 rounded-circle p-2 d-flex align-items-center justify-content-center"
              style="width: 40px; height: 40px;">
              <i class="bi bi-journal-bookmark-fill fs-5"></i>
            </div>
            <div>
              <h5 class="mb-0 fw-bold">Publicações Científicas</h5>
              <small class="text-white-50">Catálogo e arquivo do Centro de Investigação</small>
            </div>
          </div>

          <nuxt-link to="/publicacoes/criar" class="btn btn-light text-primary fw-bold shadow-sm rounded-pill px-4">
            <i class="bi bi-plus-circle-fill me-2"></i>Nova
          </nuxt-link>
        </div>
      </div>

      <div class="card-body p-0">

        <div class="p-4 border-bottom bg-light">

          <!-- LINHA 1: TEXTO -->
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
              <input v-model="filtros.tags" type="text" class="form-control" placeholder="Tag" />
            </div>
          </div>

          <!-- LINHA 2: DATAS -->
          <div class="row g-3 mb-3">
            <div class="col-md-3">
              <input v-model="filtros.dataInicio" type="date" class="form-control" placeholder="Data Início" />
            </div>

            <div class="col-md-3">
              <input v-model="filtros.dataFim" type="date" class="form-control" placeholder="Data Fim" />
            </div>

            <div class="col-md-6">
              <input v-model="filtros.keywords" type="text" class="form-control"
                placeholder="Palavras-chave (ex: Java, Jakarta, Docker)" />
            </div>
          </div>

          <!-- LINHA 3: BOTÕES -->
          <div class="row g-3">
            <div class="col-md-3">
              <button @click="pesquisar" class="btn btn-primary w-100">
                <i class="bi bi-search me-1"></i> Pesquisar
              </button>
            </div>

            <div class="col-md-3">
              <button @click="limparFiltros" class="btn btn-outline-secondary w-100">
                Limpar
              </button>
            </div>
          </div>

        </div>


        <div v-if="loading" class="text-center py-5">
          <div class="spinner-border text-primary mb-3" role="status"></div>
          <p class="text-muted">A carregar catálogo de publicações...</p>
        </div>

        <div v-else-if="publicacoes.length === 0" class="text-center py-5">
          <i class="bi bi-folder-x fs-1 text-muted opacity-50"></i>
          <p class="text-muted mt-2">Não existem publicações disponíveis.</p>
        </div>

        <div v-else class="table-responsive">
          <table class="table table-hover align-middle mb-0">
            <thead class="bg-light text-muted small text-uppercase">
              <tr>
                <th class="ps-4" style="width: 50px;">#</th>
                <th>Título & Área</th>
                <th>Tipo</th>
                <th>Visibilidade</th>
                <th>Autores</th>
                <th class="text-end pe-4">Ações</th>
              </tr>
            </thead>
            <tbody class="border-top-0">
              <tr v-for="pub in publicacoes" :key="pub.id">

                <td class="ps-4">
                  <div
                    class="avatar-circle bg-primary bg-opacity-10 text-primary fw-bold d-flex align-items-center justify-content-center rounded-circle">
                    {{ pub.id }}
                  </div>
                </td>

                <td>
                  <div class="fw-bold text-dark">{{ pub.titulo }}</div>
                  <small class="text-muted"><i class="bi bi-microscope me-1"></i>{{ pub.areaCientifica }}</small>
                </td>

                <td>
                  <span class="badge bg-light text-dark border fw-normal">
                    {{ pub.tipo }}
                  </span>
                </td>

                <td>
                  <span v-if="!pub.confidencial"
                    class="badge rounded-pill bg-success bg-opacity-10 text-success border border-success border-opacity-25">
                    <i class="bi bi-unlock-fill me-1"></i>Pública
                  </span>
                  <span v-else
                    class="badge rounded-pill bg-warning bg-opacity-10 text-dark border border-warning border-opacity-25">
                    <i class="bi bi-lock-fill me-1"></i>Confidencial
                  </span>
                </td>

                <td>
                  <div class="d-flex -space-x-2">
                    <div v-for="autor in pub.autores?.slice(0, 3)" :key="autor"
                      class="avatar-circle-sm bg-info bg-opacity-25 text-info-emphasis border border-white d-flex align-items-center justify-content-center rounded-circle fw-bold"
                      style="width: 30px; height: 30px; font-size: 0.7rem; margin-left: -8px;" :title="autor">
                      {{ autor.charAt(0).toUpperCase() }}
                    </div>
                    <div v-if="pub.autores?.length > 3"
                      class="avatar-circle-sm bg-light text-muted border border-white d-flex align-items-center justify-content-center rounded-circle fw-bold"
                      style="width: 30px; height: 30px; font-size: 0.7rem; margin-left: -8px;">
                      +{{ pub.autores.length - 3 }}
                    </div>
                  </div>
                </td>

                <td class="text-end pe-4">
                  <div class="btn-group">
                    <nuxt-link :to="`/publicacoes/${pub.id}`" class="btn btn-sm btn-outline-secondary border-0"
                      title="Ver Detalhes">
                      <i class="bi bi-eye"></i>
                    </nuxt-link>

                    <template v-if="podeGerir(pub)">
                      <nuxt-link :to="`/publicacoes/${pub.id}/editar`" class="btn btn-sm btn-outline-primary border-0"
                        title="Editar">
                        <i class="bi bi-pencil-square"></i>
                      </nuxt-link>

                      <button @click="removerPublicacao(pub)" class="btn btn-sm btn-outline-danger border-0"
                        title="Remover">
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

      <div class="card-footer bg-light border-top text-end py-2">
        <small class="text-muted">Total: <strong>{{ publicacoes.length }}</strong> publicações encontradas</small>
      </div>

    </div>
  </div>
</template>

<script setup>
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
  dataFim: ""
});


function podeGerir(pub) {
  if (!authStore.user) return false;
  if (authStore.isAdmin || authStore.isResponsavel) return true;
  return pub.autores?.includes(authStore.user.username);
}

async function fetchPublicacoes() {
  loading.value = true;
  try {
    const data = await $fetch(`${config.public.apiBase}/publicacoes`, {
      headers: { Authorization: `Bearer ${authStore.token}` }
    });
    publicacoes.value = data;
  } catch (e) {
    message.value = "Erro ao carregar a lista de publicações.";
    messageType.value = "danger";
  } finally {
    loading.value = false;
  }
}

async function pesquisar() {
  loading.value = true;
  try {
    const query = buildQueryParams();

    const data = await $fetch(`${config.public.apiBase}/publicacoes/pesquisa?${query}`, {
      headers: { Authorization: `Bearer ${authStore.token}` }
    }
    );
    publicacoes.value = data;
  } catch (e) {
    message.value = "Erro ao pesquisar publicações.";
    messageType.value = "danger";
  } finally {
    loading.value = false;
  }
}

async function removerPublicacao(pub) {
  if (!confirm(`Atenção: Vai remover permanentemente a publicação "${pub.titulo}".\n\nDeseja continuar?`)) return;

  try {
    await $fetch(`${config.public.apiBase}/publicacoes/${pub.id}`, {
      method: 'DELETE',
      headers: { Authorization: `Bearer ${authStore.token}` }
    });
    message.value = "Publicação removida com sucesso.";
    messageType.value = "success";
    fetchPublicacoes();
  } catch (e) {
    message.value = "Erro ao remover publicação.";
    messageType.value = "danger";
  }
}

function buildQueryParams() {
  const params = new URLSearchParams();

  // Texto
  if (filtros.value.titulo)
    params.append("titulo", filtros.value.titulo);

  if (filtros.value.autor)
    params.append("autor", filtros.value.autor);

  if (filtros.value.areaCientifica)
    params.append("areaCientifica", filtros.value.areaCientifica);

  if (filtros.value.tags)
    params.append("tags", filtros.value.tags);

  if (filtros.value.keywords)
    params.append("keywords", palavrasChaveTexto.value);

  if (filtros.value.dataInicio)
    params.append("dataInicio", filtros.value.dataInicio);

  if (filtros.value.dataFim)
    params.append("dataFim", filtros.value.dataFim);

  return params.toString();
}


function limparFiltros() {
  filtros.value = {
    titulo: "",
    autor: "",
    areaCientifica: ""
  };
  fetchPublicacoes();
}

onMounted(() => {
  fetchPublicacoes();
});
</script>

<style scoped>
/* Círculo de ID/Avatar */
.avatar-circle {
  width: 35px;
  height: 35px;
  font-size: 0.8rem;
}

/* Efeito de sobreposição dos autores (Stack) */
.-space-x-2>* {
  box-shadow: 0 0 0 2px #fff;
}

/* Transição de Fade para Alertas */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.5s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* Hover suave na tabela */
.table-hover tbody tr:hover {
  background-color: rgba(0, 0, 0, 0.02);
}
</style>