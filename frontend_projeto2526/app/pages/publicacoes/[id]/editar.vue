<template>
  <div class="container mt-5 mb-5">

    <div class="d-flex justify-content-between align-items-center mb-4">
      <div>
        <h3 class="fw-bold text-dark mb-0">
          <i class="bi bi-pencil-square text-primary me-2"></i>Editar Publicação
        </h3>
        <span v-if="publicacao" class="text-muted small">A atualizar a publicação ID: #{{ idParam }}</span>
      </div>

      <button @click="router.back()" class="btn btn-outline-secondary rounded-pill px-4 shadow-sm">
        <i class="bi bi-arrow-left me-1"></i> Voltar
      </button>
    </div>

    <div class="row justify-content-center">
      <div class="col-lg-8">

        <div v-if="pending" class="text-center py-5">
          <div class="spinner-border text-primary" role="status"></div>
          <p class="text-muted mt-2">A carregar dados da publicação...</p>
        </div>

        <div v-else-if="error || !publicacao" class="alert alert-danger shadow-sm rounded-4 border-0 p-4">
          <div class="d-flex align-items-center">
            <i class="bi bi-exclamation-octagon-fill fs-2 me-3"></i>
            <div>
              <h5 class="fw-bold mb-1">Erro ao carregar publicação</h5>
              <p class="mb-0">Não foi possível encontrar os dados. Verifique se o servidor está ativo.</p>
            </div>
          </div>
          <div class="mt-3">
            <nuxt-link to="/publicacoes" class="btn btn-sm btn-outline-danger">Voltar à lista</nuxt-link>
          </div>
        </div>

        <div v-else class="card border-0 shadow-lg rounded-4 overflow-hidden">

          <div class="card-header bg-primary bg-gradient text-white py-3">
            <div class="d-flex align-items-center gap-2">
              <div class="bg-white bg-opacity-25 rounded-circle p-2 d-flex align-items-center justify-content-center" style="width: 40px; height: 40px;">
                <i class="bi bi-journal-text fs-5"></i>
              </div>
              <div>
                <h5 class="mb-0 fw-bold">Conteúdo Científico</h5>
                <small class="text-white-50">Edição de metadados e conteúdo</small>
              </div>
            </div>
          </div>

          <div class="card-body p-4 p-md-5">

            <transition name="fade">
              <div v-if="errorMessage" class="alert alert-danger border-0 shadow-sm rounded-3 mb-4 d-flex flex-column flex-md-row align-items-start align-items-md-center gap-3">
                <i class="bi bi-exclamation-triangle-fill fs-3 text-danger"></i>
                <div class="flex-grow-1">
                  <strong>Atenção: Conflito de Versões!</strong>
                  <p class="mb-0 small">{{ errorMessage }}</p>
                </div>
                <button @click="forceReload" class="btn btn-sm btn-light text-danger fw-bold border shadow-sm text-nowrap">
                  <i class="bi bi-arrow-clockwise me-1"></i> Atualizar Dados
                </button>
              </div>
            </transition>

            <form @submit.prevent="onUpdatePublicacao">

              <h6 class="text-uppercase text-muted small fw-bold mb-3 border-bottom pb-2">
                <i class="bi bi-info-circle-fill me-1"></i> Identificação Geral
              </h6>

              <div class="mb-4">
                <label class="form-label small fw-bold text-secondary">TÍTULO DA PUBLICAÇÃO</label>
                <div class="input-group">
                  <span class="input-group-text bg-white border-end-0 text-primary">
                    <i class="bi bi-fonts"></i>
                  </span>
                  <input v-model="form.titulo" type="text" class="form-control border-start-0 ps-0" required />
                </div>
              </div>

              <div class="row g-4 mb-4">
                <div class="col-md-6">
                  <label class="form-label small fw-bold text-secondary">ÁREA CIENTÍFICA</label>
                  <div class="input-group">
                    <span class="input-group-text bg-white border-end-0 text-primary">
                      <i class="bi bi-microscope"></i>
                    </span>
                    <input v-model="form.areaCientifica" type="text" class="form-control border-start-0 ps-0" required />
                  </div>
                </div>

                <div class="col-md-6">
                  <label class="form-label small fw-bold text-secondary">TIPO DE PUBLICAÇÃO</label>
                  <div class="input-group">
                    <span class="input-group-text bg-white border-end-0 text-primary">
                      <i class="bi bi-tags-fill"></i>
                    </span>
                    <select v-model="form.tipo" class="form-select border-start-0 ps-0" required>
                      <option v-for="t in tiposPublicacao" :key="t.value" :value="t.value">{{ t.label }}</option>
                    </select>
                  </div>
                </div>
              </div>

              <div class="mb-4">
                <label class="form-label small fw-bold text-secondary d-flex justify-content-between">
                  AUTORES (USERNAMES)
                  <span v-if="addingAuthor" class="text-primary spinner-border spinner-border-sm"></span>
                </label>

                <div class="form-control d-flex flex-wrap align-items-center gap-2" :class="{'border-danger': authorError}" style="min-height: 45px;">
                  <span v-for="(autor, index) in form.autores" :key="index" class="badge bg-success bg-opacity-10 text-success border border-success border-opacity-25 rounded-pill px-3 py-2">
                    <i class="bi bi-person-fill me-1"></i> {{ autor }}
                    <i @click="removerAutor(autor)" class="bi bi-x ms-2 cursor-pointer hover-danger" title="Remover autor" style="cursor:pointer"></i>
                  </span>

                  <input
                      v-model="newAuthorUsername"
                      @keydown.enter.prevent="adicionarAutor"
                      @input="authorError = null"
                      type="text"
                      class="border-0 bg-transparent flex-grow-1"
                      placeholder="Adicionar username + Enter..."
                      style="outline: none; min-width: 150px;"
                      :disabled="addingAuthor"
                  />
                </div>

                <div v-if="authorError" class="text-danger small mt-1 animate__animated animate__fadeIn">
                  <i class="bi bi-exclamation-circle-fill me-1"></i> {{ authorError }}
                </div>

                <div class="form-text small">Escreva o username do utilizador e pressione Enter para adicionar.</div>
              </div>

              <h6 class="text-uppercase text-muted small fw-bold mb-3 border-bottom pb-2 mt-4">
                <i class="bi bi-file-earmark-text-fill me-1"></i> Detalhes
              </h6>

              <div class="mb-4">
                <label class="form-label small fw-bold text-secondary">RESUMO (ABSTRACT)</label>
                <textarea v-model="form.resumo" class="form-control" rows="6" required></textarea>
              </div>

              <div class="mb-4">
                <label class="form-label small fw-bold text-secondary">PALAVRAS-CHAVE</label>
                <div class="form-control d-flex flex-wrap align-items-center gap-2" style="min-height: 45px;">
                  <span v-for="(kw, index) in form.palavrasChave" :key="index" class="badge bg-primary bg-opacity-10 text-primary border border-primary border-opacity-25 rounded-pill px-3 py-2">
                    {{ kw }} <i @click="removeKeyword(index)" class="bi bi-x ms-1 cursor-pointer" style="cursor: pointer"></i>
                  </span>
                  <input
                      v-model="newKeyword"
                      @keydown.enter.prevent="addKeyword"
                      type="text"
                      class="border-0 bg-transparent flex-grow-1"
                      placeholder="Adicionar palavra-chave + Enter"
                      style="outline: none;"
                  />
                </div>
              </div>

              <div class="mb-4">
                <label class="form-label small fw-bold text-secondary">TAGS (#)</label>
                <div class="form-control d-flex flex-wrap align-items-center gap-2" style="min-height: 45px;">
                  <span v-for="(tag, index) in form.tags" :key="index" class="badge bg-secondary bg-opacity-10 text-secondary border border-secondary border-opacity-25 rounded-pill px-3 py-2">
                    #{{ tag }} <i @click="removeTag(index)" class="bi bi-x ms-1 cursor-pointer" style="cursor: pointer"></i>
                  </span>
                  <input
                      v-model="newTag"
                      @keydown.enter.prevent="addTag"
                      type="text"
                      class="border-0 bg-transparent flex-grow-1"
                      placeholder="Adicionar tag + Enter"
                      style="outline: none;"
                  />
                </div>
              </div>

              <h6 class="text-uppercase text-muted small fw-bold mb-3 border-bottom pb-2 mt-4">
                <i class="bi bi-shield-lock-fill me-1"></i> Segurança
              </h6>

              <div class="card bg-light border-0 p-3 mb-4">
                <div class="form-check form-switch p-0 ps-5">
                  <input v-model="form.confidencial" class="form-check-input" type="checkbox" id="checkConf" style="cursor: pointer; width: 3em; height: 1.5em; margin-left: -2.5em;" />
                  <label class="form-check-label fw-bold text-dark pt-1" for="checkConf" style="cursor: pointer;">Marcar como Confidencial</label>
                </div>
                <small class="text-muted mt-2 d-block">
                  <i class="bi bi-info-circle me-1"></i> Restrito a autores e responsáveis.
                </small>
              </div>

              <div class="d-flex justify-content-end gap-2 mt-5 pt-3 border-top">
                <button type="button" @click="router.back()" class="btn btn-light border btn-lg rounded-pill px-4">
                  Cancelar
                </button>

                <button
                    type="submit"
                    class="btn btn-primary btn-lg rounded-pill px-5 shadow-sm"
                    :disabled="saving"
                >
                  <span v-if="saving" class="spinner-border spinner-border-sm me-2"></span>
                  <span v-else><i class="bi bi-save-fill me-2"></i>Guardar Alterações</span>
                </button>
              </div>

            </form>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useAuthStore } from "~/stores/auth-store";

definePageMeta({ middleware: "auth" });
useHead({ title: 'Editar Publicação' });

const route = useRoute();
const router = useRouter();
const authStore = useAuthStore();
const config = useRuntimeConfig();
const idParam = route.params.id;

// Estados Globais
const saving = ref(false);
const errorMessage = ref(null);
const authorError = ref(null); // <--- ESTADO DO ERRO DE AUTOR

// Inputs Temporários
const newKeyword = ref("");
const newTag = ref("");
const newAuthorUsername = ref("");
const addingAuthor = ref(false);

// Lista de Tipos (Completa)
const tiposPublicacao = [
  { value: 'ARTIGO_CIENTIFICO', label: 'Artigo Científico' },
  { value: 'COMUNICACAO_CONFERENCIA', label: 'Comunicação em Conferência' },
  { value: 'LIVRO', label: 'Livro' },
  { value: 'CAPITULO_LIVRO', label: 'Capítulo de Livro' },
  { value: 'RELATORIO_TECNICO', label: 'Relatório Técnico' },
  { value: 'PATENTE', label: 'Patente' },
  { value: 'DATASET', label: 'Dados Científicos (Dataset)' },
  { value: 'SOFTWARE', label: 'Software (Código Aberto)' },
  { value: 'MODELO_IA', label: 'Modelo de IA' },
  { value: 'BASE_DADOS', label: 'Base de Dados' },
  { value: 'TESE', label: 'Tese (Mestrado/Doutoramento)' },
  { value: 'ARTIGO_DIVULGACAO', label: 'Artigo de Divulgação' },
  { value: 'OUTRO', label: 'Outro' }
];

// Objeto do Formulário
const form = ref({
  titulo: "",
  areaCientifica: "",
  tipo: "",
  resumo: "",
  confidencial: false,
  palavrasChave: [],
  tags: [],
  autores: [],
  version: 0
});

// 1. Fetch de Dados
const { data: publicacao, pending, error, refresh } = await useFetch(
    `${config.public.apiBase}/publicacoes/${idParam}`,
    { headers: { Authorization: `Bearer ${authStore.token}` } }
);

// 2. Preencher formulário
watchEffect(() => {
  if (publicacao.value) {
    const p = publicacao.value;
    form.value = {
      titulo: p.titulo,
      areaCientifica: p.areaCientifica,
      tipo: p.tipo,
      resumo: p.resumo,
      confidencial: p.confidencial,
      palavrasChave: [...p.palavrasChave],
      tags: [...p.tags],
      autores: [...p.autores],
      version: p.version
    };
  }
});

// --- LÓGICA DE AUTORES CORRIGIDA ---
async function adicionarAutor() {
  const username = newAuthorUsername.value.trim();
  if (!username) return;

  // Limpa erros anteriores
  authorError.value = null;

  // Verificação local rápida
  if (form.value.autores.includes(username)) {
    authorError.value = "Este utilizador já é autor desta publicação.";
    return;
  }

  addingAuthor.value = true;
  try {
    // 1. Chama o Backend
    await $fetch(`${config.public.apiBase}/publicacoes/${idParam}/autores/${username}`, {
      method: 'POST',
      headers: { Authorization: `Bearer ${authStore.token}` }
    });

    // 2. Atualiza a lista
    await refresh();
    newAuthorUsername.value = "";

  } catch (err) {
    console.error("Erro ao adicionar autor:", err); // <--- ABRE A CONSOLA (F12) PARA VER ISTO

    if (err.response) {
      // Tenta ler a mensagem de várias formas possíveis
      // Às vezes vem em _data, outras vezes em data, ou data.message
      const msg = err.response._data || err.response.data;

      if (err.response.status === 404) {
        // Se o Backend (Passo 1) funcionar, entra aqui
        authorError.value = (typeof msg === 'string') ? msg : "Utilizador não encontrado.";
      } else {
        authorError.value = (typeof msg === 'string') ? msg : "Erro desconhecido do servidor.";
      }
    } else {
      authorError.value = "Erro de ligação. Verifique a internet.";
    }
  } finally {
    addingAuthor.value = false;
  }
}

async function removerAutor(username) {
  if (!confirm(`Remover "${username}" dos autores?`)) return;

  try {
    await $fetch(`${config.public.apiBase}/publicacoes/${idParam}/autores/${username}`, {
      method: 'DELETE',
      headers: { Authorization: `Bearer ${authStore.token}` }
    });
    await refresh();
  } catch (err) {
    alert(err.data?.message || "Erro ao remover autor.");
  }
}

// --- OUTROS ARRAYS ---
function addKeyword() {
  if (newKeyword.value.trim() && !form.value.palavrasChave.includes(newKeyword.value.trim())) {
    form.value.palavrasChave.push(newKeyword.value.trim());
    newKeyword.value = "";
  }
}
function removeKeyword(index) { form.value.palavrasChave.splice(index, 1); }

function addTag() {
  if (newTag.value.trim() && !form.value.tags.includes(newTag.value.trim())) {
    form.value.tags.push(newTag.value.trim());
    newTag.value = "";
  }
}
function removeTag(index) { form.value.tags.splice(index, 1); }

// --- ATUALIZAR (PUT) ---
async function onUpdatePublicacao() {
  saving.value = true;
  errorMessage.value = null;

  try {
    await $fetch(`${config.public.apiBase}/publicacoes/${idParam}`, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${authStore.token}`
      },
      body: {
        ...form.value,
        id: idParam
      },
    });

    alert("Publicação atualizada com sucesso!");
    router.push('/publicacoes');

  } catch (e) {
    if (e.response && (e.response.status === 409 || e.response.status === 412)) {
      errorMessage.value = "Outro utilizador modificou esta publicação enquanto a editavas. Por favor atualize os dados.";
    }
    else if (e.response && e.response.status === 403) {
      errorMessage.value = "Não tem permissão para editar esta publicação.";
    }
    else {
      errorMessage.value = "Erro ao guardar alterações. Verifique a sua ligação.";
    }
  } finally {
    saving.value = false;
  }
}

async function forceReload() {
  await refresh();
  errorMessage.value = null;
  alert("Dados atualizados com a versão mais recente do servidor.");
}
</script>

<style scoped>
.input-group-text { background-color: transparent; }
.form-control:focus, .form-select:focus { box-shadow: none; border-color: #dee2e6; }
.input-group:focus-within { box-shadow: 0 0 0 0.25rem rgba(13, 110, 253, 0.25); border-radius: 0.375rem; }
.input-group:focus-within .form-control, .input-group:focus-within .input-group-text, .input-group:focus-within .form-select { border-color: #86b7fe; }
.cursor-pointer:hover { color: #dc3545; }
.hover-danger:hover { color: #dc3545 !important; }

/* Switch de Confidencialidade */
.form-check-input:checked { background-color: #0d6efd; border-color: #0d6efd; }

.fade-enter-active, .fade-leave-active { transition: opacity 0.3s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>