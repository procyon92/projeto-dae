<template>
  <div class="container mt-5 mb-5">

    <div class="d-flex justify-content-between align-items-center mb-4">
      <h3 class="fw-bold text-dark mb-0">
        <i class="bi bi-journal-plus text-primary me-2"></i>Nova Publicação
      </h3>
      <nuxt-link to="/publicacoes" class="btn btn-outline-secondary rounded-pill px-4 shadow-sm">
        <i class="bi bi-arrow-left me-1"></i> Voltar
      </nuxt-link>
    </div>

    <div class="row justify-content-center">
      <div class="col-lg-8">

        <div class="card border-0 shadow-lg rounded-4 overflow-hidden">

          <div class="card-header bg-primary bg-gradient text-white py-3">
            <div class="d-flex align-items-center gap-2">
              <div class="bg-white bg-opacity-25 rounded-circle p-2 d-flex align-items-center justify-content-center" style="width: 40px; height: 40px;">
                <i class="bi bi-pencil-square fs-6"></i>
              </div>
              <div>
                <h5 class="mb-0 fw-bold">Submissão de Obra</h5>
                <small class="text-white-50">Preencha os dados obrigatórios (*)</small>
              </div>
            </div>
          </div>

          <div class="card-body p-4 p-md-5">
            <form @submit.prevent="createPublication">

              <h6 class="text-uppercase text-muted small fw-bold mb-3 border-bottom pb-2">
                <i class="bi bi-info-circle-fill me-1"></i> Identificação Geral
              </h6>

              <div class="mb-4">
                <label class="form-label small fw-bold text-secondary">TÍTULO DA PUBLICAÇÃO *</label>
                <div class="input-group">
                  <span class="input-group-text bg-white border-end-0 text-primary">
                    <i class="bi bi-fonts"></i>
                  </span>
                  <input
                      v-model="form.titulo"
                      type="text"
                      class="form-control border-start-0 ps-0"
                      required
                      placeholder="Ex: Análise de Algoritmos Quânticos"
                  />
                </div>
              </div>

              <div class="row g-4 mb-4">
                <div class="col-md-6">
                  <label class="form-label small fw-bold text-secondary">ÁREA CIENTÍFICA *</label>
                  <div class="input-group">
                    <span class="input-group-text bg-white border-end-0 text-primary">
                      <i class="bi bi-microscope"></i>
                    </span>
                    <input
                        v-model="form.areaCientifica"
                        type="text"
                        class="form-control border-start-0 ps-0"
                        required
                        placeholder="Ex: Engenharia Informática"
                    />
                  </div>
                </div>

                <div class="col-md-6">
                  <label class="form-label small fw-bold text-secondary">TIPO DE PUBLICAÇÃO *</label>
                  <div class="input-group">
                    <span class="input-group-text bg-white border-end-0 text-primary">
                      <i class="bi bi-tags-fill"></i>
                    </span>
                    <select v-model="form.tipo" class="form-select border-start-0 ps-0" required>
                      <option value="" disabled selected>Selecione...</option>
                      <option v-for="t in tiposPublicacao" :key="t.value" :value="t.value">{{ t.label }}</option>
                    </select>
                  </div>
                </div>

                <div class="col-md-6">
                  <label class="form-label small fw-bold text-secondary">DATA DE PUBLICAÇÃO</label>
                  <div class="input-group">
                    <span class="input-group-text bg-light border-end-0 text-muted">
                      <i class="bi bi-calendar-check"></i>
                    </span>
                    <input
                        v-model="form.dataPublicacao"
                        type="date"
                        class="form-control border-start-0 ps-0 bg-light text-muted"
                        readonly
                    />
                  </div>
                  <div class="form-text small">
                    <i class="bi bi-lock-fill me-1"></i>Definida automaticamente para hoje.
                  </div>
                </div>
              </div>

              <h6 class="text-uppercase text-muted small fw-bold mb-3 border-bottom pb-2 mt-4">
                <i class="bi bi-file-earmark-text-fill me-1"></i> Conteúdo
              </h6>

              <div class="mb-4">
                <label class="form-label small fw-bold text-secondary">RESUMO (ABSTRACT) *</label>
                <textarea
                    v-model="form.resumo"
                    class="form-control rounded-3 p-3"
                    rows="5"
                    required
                    placeholder="Escreva um breve resumo..."
                ></textarea>
              </div>

              <div class="row g-4 mb-4">
                <div class="col-12">
                  <label class="form-label small fw-bold text-secondary">PALAVRAS-CHAVE</label>
                  <div class="form-control d-flex flex-wrap align-items-center gap-2" style="min-height: 45px;">
                    <span v-for="(kw, index) in form.palavrasChave" :key="index" class="badge bg-primary bg-opacity-10 text-primary border border-primary border-opacity-25 rounded-pill px-3 py-2">
                      {{ kw }} <i @click="removeKeyword(index)" class="bi bi-x ms-1 cursor-pointer" style="cursor: pointer;"></i>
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

                <div class="col-12">
                  <label class="form-label small fw-bold text-secondary">TAGS (#)</label>
                  <div class="form-control d-flex flex-wrap align-items-center gap-2" style="min-height: 45px;">
                    <span v-for="(tag, index) in form.tags" :key="index" class="badge bg-secondary bg-opacity-10 text-secondary border border-secondary border-opacity-25 rounded-pill px-3 py-2">
                      #{{ tag }} <i @click="removeTag(index)" class="bi bi-x ms-1 cursor-pointer" style="cursor: pointer;"></i>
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
              </div>

              <h6 class="text-uppercase text-muted small fw-bold mb-3 border-bottom pb-2 mt-4">
                <i class="bi bi-shield-lock-fill me-1"></i> Visibilidade
              </h6>

              <div class="card bg-light border-0 p-3 mb-4">
                <div class="form-check form-switch p-0 ps-5">
                  <input v-model="form.confidencial" class="form-check-input" type="checkbox" id="checkConf" style="cursor: pointer; width: 3em; height: 1.5em; margin-left: -2.5em;" />
                  <label class="form-check-label fw-bold text-dark pt-1" for="checkConf" style="cursor: pointer;">Marcar como Confidencial</label>
                </div>
                <small class="text-muted mt-2 d-block">
                  <i class="bi bi-info-circle me-1"></i> Se ativo, a publicação será visível apenas para os autores e a administração.
                </small>
              </div>

              <transition name="fade">
                <div v-if="message" class="alert alert-danger d-flex align-items-center mt-4" role="alert">
                  <i class="bi bi-exclamation-triangle-fill me-2 fs-5"></i>
                  <div>{{ message }}</div>
                </div>
              </transition>

              <div class="d-flex justify-content-end gap-2 mt-5 pt-3 border-top">
                <nuxt-link to="/publicacoes" class="btn btn-light border btn-lg rounded-pill px-4">
                  Cancelar
                </nuxt-link>

                <button
                    type="submit"
                    class="btn btn-primary btn-lg rounded-pill px-5 shadow-sm"
                    :disabled="loading"
                >
                  <span v-if="loading" class="spinner-border spinner-border-sm me-2"></span>
                  <span v-else><i class="bi bi-check-lg me-1"></i> Criar Publicação</span>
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
useHead({ title: 'Criar Publicação' });

const authStore = useAuthStore();
const router = useRouter();
const config = useRuntimeConfig();

const message = ref("");
const loading = ref(false);

const newKeyword = ref("");
const newTag = ref("");

const form = reactive({
  titulo: "",
  areaCientifica: "",
  tipo: "",
  resumo: "",
  // DATA FIXA: HOJE
  dataPublicacao: new Date().toISOString().split('T')[0],
  confidencial: false,
  palavrasChave: [],
  tags: []
});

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

function addKeyword() {
  if (newKeyword.value.trim() && !form.palavrasChave.includes(newKeyword.value.trim())) {
    form.palavrasChave.push(newKeyword.value.trim());
    newKeyword.value = "";
  }
}
function removeKeyword(index) { form.palavrasChave.splice(index, 1); }

function addTag() {
  if (newTag.value.trim() && !form.tags.includes(newTag.value.trim())) {
    form.tags.push(newTag.value.trim());
    newTag.value = "";
  }
}
function removeTag(index) { form.tags.splice(index, 1); }

async function createPublication() {
  message.value = "";
  loading.value = true;

  try {
    await $fetch(`${config.public.apiBase}/publicacoes`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${authStore.token}`
      },
      body: form
    });

    router.push("/publicacoes");

  } catch (error) {
    if (error.response?.status === 400) {
      message.value = "Dados inválidos. Verifique os campos obrigatórios.";
    } else if (error.response?.status === 403) {
      message.value = "Não tem permissão para criar publicações.";
    } else {
      message.value = "Erro ao criar publicação. Tente novamente mais tarde.";
    }
  } finally {
    loading.value = false;
  }
}
</script>

<style scoped>
.input-group-text { background-color: transparent; }
.form-control:focus, .form-select:focus, textarea:focus { box-shadow: none; border-color: #dee2e6; }
.input-group:focus-within { box-shadow: 0 0 0 0.25rem rgba(13, 110, 253, 0.25); border-radius: 0.375rem; }
.input-group:focus-within .form-control, .input-group:focus-within .form-select, .input-group:focus-within .input-group-text { border-color: #86b7fe; }
.form-check-input:checked { background-color: #0d6efd; border-color: #0d6efd; }
.cursor-pointer:hover { color: #dc3545; }
.fade-enter-active, .fade-leave-active { transition: opacity 0.3s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>