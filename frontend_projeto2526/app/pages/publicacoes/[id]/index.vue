<template>
  <div class="container mt-5 mb-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <div>
        <h3 class="fw-bold text-dark mb-0">
          <i class="bi bi-file-earmark-post text-primary me-2"></i>Detalhes da
          Publicação
        </h3>
        <span v-if="publicacao" class="text-muted small"
          >Referência Científica ID: #{{ publicacaoId }}</span
        >
      </div>
      <button
        @click="router.back()"
        class="btn btn-outline-secondary rounded-pill px-4 shadow-sm"
      >
        <i class="bi bi-arrow-left me-1"></i> Voltar
      </button>
    </div>

    <div v-if="pending" class="text-center py-5">
      <div
        class="spinner-border text-primary"
        style="width: 3rem; height: 3rem"
        role="status"
      ></div>
      <p class="text-muted mt-3">A carregar dados científicos...</p>
    </div>

    <div
      v-else-if="error || !publicacao"
      class="alert alert-danger shadow-sm rounded-4 border-0 p-4"
    >
      <div class="d-flex align-items-center">
        <i class="bi bi-exclamation-octagon-fill fs-1 me-3"></i>
        <h5 class="mb-0">Erro ao carregar dados da publicação.</h5>
      </div>
    </div>

    <div v-else class="row g-4 align-items-start">

      <div class="col-lg-4">
        <div class="card border-0 shadow-lg rounded-4 overflow-hidden h-100">
          <div class="bg-primary bg-gradient p-4 text-center" style="height: 120px;"></div>

          <div class="card-body text-center pt-0 position-relative">
            <div class="position-absolute top-0 start-50 translate-middle">
              <div class="bg-white p-1 rounded-circle shadow-sm">
                <div class="bg-light rounded-circle d-flex align-items-center justify-content-center text-primary fw-bold display-4" style="width: 100px; height: 100px;">
                  <i :class="getIconByType(publicacao.tipo)"></i>
                </div>
              </div>

              <div class="mt-5 pt-3">
                <h4 class="fw-bold text-dark mb-1">{{ publicacao.titulo }}</h4>
                <span
                  class="badge bg-light text-primary border px-3 py-1 mb-3"
                  >{{ publicacao.tipo }}</span
                >

                <div
                  class="mt-2 d-flex justify-content-center gap-2 border-bottom pb-4"
                >
                  <div
                    v-if="!publicacao.confidencial"
                    class="d-flex align-items-center text-success fw-bold small bg-success bg-opacity-10 px-3 py-2 rounded-pill border border-success border-opacity-25"
                  >
                    <i class="bi bi-unlock-fill me-2"></i> PÚBLICA
                  </div>
                  <div
                    v-else
                    class="d-flex align-items-center text-warning fw-bold small bg-warning bg-opacity-10 px-3 py-2 rounded-pill border border-warning border-opacity-25"
                  >
                    <i class="bi bi-lock-fill me-2"></i> CONFIDENCIAL
                  </div>
                </div>

                <div class="text-start mt-4 px-3 py-3 bg-light rounded-4">
                  <p
                    class="small text-uppercase text-muted fw-bold mb-2 border-bottom pb-1"
                  >
                    Metadados
                  </p>
                  <div class="mb-2 small text-muted">
                    Área:
                    <strong class="text-dark">{{
                      publicacao.areaCientifica
                    }}</strong>
                  </div>
                  <div class="mb-2 small text-muted">
                    Data:
                    <strong class="text-dark">{{
                      formatarData(publicacao.dataPublicacao)
                    }}</strong>
                  </div>

                  <div class="mt-3 p-3 bg-white rounded-3 border shadow-sm">
                    <p
                      class="small text-muted fw-bold mb-2 d-flex justify-content-between"
                    >
                      <span>A sua avaliação:</span>
                      <span v-if="ratingSelecionado > 0" class="text-warning"
                        >{{ ratingSelecionado }}/5</span
                      >
                    </p>

                    <div
                      class="d-flex align-items-center justify-content-between mb-2"
                    >
                      <div class="d-flex align-items-center gap-1">
                        <i
                          v-for="n in 5"
                          :key="n"
                          class="bi fs-4"
                          :class="
                            n <= ratingSelecionado
                              ? 'bi-star-fill text-warning'
                              : 'bi-star text-muted'
                          "
                          style="cursor: pointer; transition: transform 0.2s"
                          @click="ratingSelecionado = n"
                        ></i>
                      </div>

                      <button
                        @click="submeterRatingAtual"
                        class="btn btn-sm btn-warning text-white rounded-pill px-3 fw-bold shadow-sm"
                        :disabled="ratingLoading || ratingSelecionado === 0"
                      >
                        <span
                          v-if="ratingLoading"
                          class="spinner-border spinner-border-sm me-1"
                        ></span>
                        <span v-else>Enviar</span>
                      </button>
                    </div>

                    <div
                      class="small text-muted border-top pt-2 d-flex justify-content-between align-items-center"
                    >
                      <span>Média Global:</span>
                      <div>
                        <strong class="text-dark fs-6">{{
                          publicacao.ratingMedio?.toFixed(1) || "0.0"
                        }}</strong>
                        <span class="text-muted ms-1" style="font-size: 0.8em"
                          >/ 5.0</span
                        >
                      </div>
                    </div>
                  </div>
                </div>

                <div class="text-start mt-4 px-3">
                  <p class="small text-uppercase text-muted fw-bold mb-2">
                    Autores
                  </p>
                  <div class="d-flex flex-wrap gap-2">
                    <span
                      v-for="autor in publicacao.autores"
                      :key="autor"
                      class="badge rounded-pill bg-white text-dark border shadow-sm px-3 py-2"
                    >
                      <i class="bi bi-person-circle me-1 text-primary"></i
                      >{{ autor }}
                    </span>
                  </div>
                </div>

                <div class="d-grid gap-2 mt-5" v-if="podeGerir(publicacao)">
                  <nuxt-link
                    :to="`/publicacoes/${publicacaoId}/editar`"
                    class="btn btn-primary rounded-pill shadow-sm py-2 fw-bold"
                  >
                    <i class="bi bi-pencil-square me-2"></i>Editar Publicação
                  </nuxt-link>

                  <button
                    @click="toggleConfidencialidade"
                    class="btn btn-outline-dark rounded-pill shadow-sm py-2"
                  >
                    <i
                      :class="
                        publicacao.confidencial
                          ? 'bi bi-unlock-fill me-2'
                          : 'bi bi-lock-fill me-2'
                      "
                    ></i>
                    {{
                      publicacao.confidencial
                        ? "Tornar Pública"
                        : "Tornar Confidencial"
                    }}
                  </button>

                  <button
                    @click="confirmarEliminacao"
                    class="btn btn-link text-danger btn-sm mt-2"
                    style="text-decoration: none"
                  >
                    <i class="bi bi-trash me-1"></i> Eliminar Publicação
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="col-lg-8">
          <div class="card border-0 shadow-sm rounded-4 mb-4">
            <div
              class="card-header bg-white py-3 d-flex justify-content-between align-items-center border-0"
            >
              <h5 class="mb-0 fw-bold text-primary">
                <i class="bi bi-card-text me-2"></i>Resumo Científico
              </h5>
              <div v-if="podeGerir(publicacao)">
                <button
                  v-if="!isEditingResumo"
                  @click="startEditResumo"
                  class="btn btn-sm btn-outline-primary rounded-pill px-3"
                >
                  <i class="bi bi-pencil me-1"></i> Editar Resumo
                </button>
                <div v-else class="btn-group">
                  <button
                    @click="cancelEditResumo"
                    class="btn btn-sm btn-outline-secondary rounded-pill px-3 me-2"
                  >
                    Cancelar
                  </button>
                  <button
                    @click="saveResumo"
                    class="btn btn-sm btn-primary rounded-pill px-3"
                    :disabled="savingResumo"
                  >
                    <span
                      v-if="savingResumo"
                      class="spinner-border spinner-border-sm me-1"
                    ></span>
                    Guardar
                  </button>
                </div>
              </div>
            </div>
            <div class="card-body p-4 pt-0">
              <div
                v-if="!isEditingResumo"
                class="p-4 bg-light rounded-4 text-secondary mb-4 shadow-inner"
                style="
                  min-height: 120px;
                  white-space: pre-wrap;
                  line-height: 1.6;
                "
              >
                {{ publicacao.resumo }}
              </div>
              <div v-else class="mb-4">
                <div
                  v-if="errorMessage"
                  class="alert alert-danger d-flex align-items-center mb-3 shadow-sm"
                  role="alert"
                >
                  <i
                    class="bi bi-exclamation-triangle-fill flex-shrink-0 me-2 fs-4"
                  ></i>
                  <div>{{ errorMessage }}</div>
                </div>
                <textarea
                  v-model="resumoEditado"
                  class="form-control rounded-4 p-3 border-primary"
                  rows="8"
                  style="line-height: 1.6"
                ></textarea>
              </div>
              <div class="row g-4">
                <div class="col-md-6">
                  <h6 class="text-muted small text-uppercase fw-bold mb-2">
                    Palavras-Chave
                  </h6>
                  <div class="d-flex flex-wrap gap-1">
                    <span
                      v-for="pk in publicacao.palavrasChave"
                      :key="pk"
                      class="badge bg-primary bg-opacity-10 text-primary border border-primary border-opacity-25 fw-normal px-3 py-2 rounded-3"
                      >{{ pk }}</span
                    >
                  </div>
                </div>
                <div class="col-md-6">
                  <h6 class="text-muted small text-uppercase fw-bold mb-2">
                    Tags
                  </h6>
                  <div class="d-flex flex-wrap gap-1">
                    <span
                      v-for="tag in publicacao.tags"
                      :key="tag"
                      class="badge bg-secondary bg-opacity-10 text-secondary border border-secondary border-opacity-25 fw-normal px-3 py-2 rounded-3"
                      >#{{ tag }}</span
                    >
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div class="card border-0 shadow-lg rounded-4 overflow-hidden mb-4">
            <div class="card-header bg-white py-3 border-0">
              <h5 class="mb-0 fw-bold">
                <i class="bi bi-paperclip text-primary me-2"></i>Documentos &
                Anexos
              </h5>
            </div>
            <div class="card-body p-4 pt-0">
              <div
                v-if="podeGerir(publicacao)"
                class="mb-4 p-4 border border-dashed rounded-4 bg-light text-center"
              >
                <label
                  class="form-label fw-bold small text-uppercase text-muted d-block mb-3"
                  >Adicionar Novo Ficheiro</label
                >
                <div class="input-group">
                  <input
                    type="file"
                    class="form-control rounded-start-pill"
                    @change="handleFileSelect"
                    ref="fileInputRef"
                  />
                  <button
                    class="btn btn-primary rounded-end-pill px-4 fw-bold"
                    @click="uploadFile"
                    :disabled="!selectedFile || uploading"
                  >
                    <span
                      v-if="uploading"
                      class="spinner-border spinner-border-sm me-2"
                    ></span>
                    Enviar
                  </button>
                </div>
              </div>
              <div
                v-if="publicacao.documentos?.length > 0"
                class="list-group list-group-flush border rounded-4 overflow-hidden shadow-sm"
              >
                <div
                  v-for="doc in publicacao.documentos"
                  :key="doc.id"
                  class="list-group-item d-flex justify-content-between align-items-center p-3"
                >
                  <div class="d-flex align-items-center">
                    <i class="bi bi-file-earmark-pdf text-danger fs-4 me-3"></i>
                    <span class="fw-bold small">{{ doc.filename }}</span>
                  </div>
                  <div
                    class="btn-group shadow-sm border rounded-pill overflow-hidden bg-white"
                  >
                    <button
                      @click="downloadDocument(doc.id, doc.filename)"
                      class="btn btn-sm btn-light text-primary border-0"
                      title="Download"
                    >
                      <i class="bi bi-download"></i>
                    </button>
                    <button
                      @click="generateSummary(doc.id)"
                      class="btn btn-sm btn-light text-success border-0"
                      title="Gerar Resumo IA"
                    >
                      <i class="bi bi-magic"></i>
                    </button>
                    <button
                      v-if="podeGerir(publicacao)"
                      @click="deleteDocument(doc.id)"
                      class="btn btn-sm btn-light text-danger border-0"
                      title="Eliminar"
                    >
                      <i class="bi bi-trash"></i>
                    </button>
                  </div>
                </div>
              </div>
              <div
                v-if="summaryResult"
                class="alert alert-info border-0 shadow-sm mt-4 rounded-4 small animate__animated animate__fadeIn"
              >
                <div
                  class="d-flex justify-content-between align-items-center mb-2"
                >
                  <strong><i class="bi bi-robot me-2"></i>Status IA:</strong>
                  <button
                    @click="summaryResult = null"
                    class="btn-close btn-sm"
                  ></button>
                </div>
                <p class="mb-0 text-dark">{{ summaryResult }}</p>
              </div>
            </div>
          </div>

        <div class="card border-0 shadow-lg rounded-4 overflow-hidden mb-4">
          <div class="card-header bg-white py-3 border-0">
            <h5 class="mb-0 fw-bold"><i class="bi bi-paperclip text-primary me-2"></i>Documentos & Anexos</h5>
          </div>
          <div class="card-body p-4 pt-0">

            <div v-if="podeGerir(publicacao)" class="mb-4 p-4 border border-dashed rounded-4 bg-light text-center">
              <label class="form-label fw-bold small text-uppercase text-muted d-block mb-3">Adicionar Novo Ficheiro</label>
              <div class="input-group">
                <input type="file" class="form-control rounded-start-pill" @change="handleFileSelect" ref="fileInputRef">
                <button class="btn btn-primary rounded-end-pill px-4 fw-bold" @click="uploadFile" :disabled="!selectedFile || uploading">
                  <span v-if="uploading" class="spinner-border spinner-border-sm me-2"></span> Enviar
                </button>
              </div>
              <div v-if="selectedFile" class="mt-2 text-muted small">
                <i class="bi bi-file-earmark-check text-success me-1"></i>
                Selecionado: <strong>{{ selectedFile.name }}</strong>
                ({{ (selectedFile.size / 1024).toFixed(2) }} KB)
                <button @click="clearSelection" class="btn btn-link btn-sm text-danger p-0 ms-2" style="text-decoration: none">
                  (Cancelar)
                </button>
              </div>
            </div>
            <div class="card-body p-4 pt-0">
              <div class="d-flex gap-3 mb-4">
                <div
                  class="bg-primary bg-opacity-10 rounded-circle d-flex align-items-center justify-content-center"
                  style="width: 45px; height: 45px; min-width: 45px"
                >
                  <i class="bi bi-person-fill text-primary fs-5"></i>
                </div>
                <div class="input-group">
                  <input
                    v-model="novoComentario"
                    type="text"
                    class="form-control rounded-start-4 border-light bg-light px-3"
                    placeholder="Escreva um comentário..."
                  />
                  <button
                    @click="addComentario"
                    class="btn btn-primary rounded-end-4 px-4"
                    :disabled="!novoComentario.trim() || addingComment"
                  >
                    <span
                      v-if="addingComment"
                      class="spinner-border spinner-border-sm"
                    ></span>
                    <i v-else class="bi bi-send-fill"></i>
                  </button>
                </div>
              </div>
              <div
                v-for="(com, idx) in publicacao.comentarios"
                :key="idx"
                class="d-flex mb-3"
              >
                <div
                  class="bg-light rounded-circle d-flex align-items-center justify-content-center me-3 shadow-sm"
                  style="width: 40px; height: 40px; min-width: 40px"
                >
                  <i class="bi bi-person text-secondary"></i>
                </div>
                <div
                  class="bg-light p-3 rounded-4 w-100 shadow-sm position-relative"
                >
                  <p class="mb-0 small text-dark">{{ com }}</p>
                </div>
              </div>
              <div
                v-if="!publicacao.comentarios?.length"
                class="text-center text-muted py-3 small"
              >
                Ainda não existem comentários.
              </div>
            </div>
          </div>
        </div>
      </div>

        <div class="card border-0 shadow-sm rounded-4 mb-4">
          <div class="card-header bg-white py-3 d-flex justify-content-between align-items-center border-0">
            <h5 class="mb-0 fw-bold"><i class="bi bi-chat-dots text-primary me-2"></i>Comentários</h5>
            <span class="badge bg-primary rounded-pill px-3">{{ publicacao.numeroComentarios }}</span>
          </div>
          <div class="card-body p-4 pt-0">
            <div class="d-flex gap-3 mb-4">
              <div class="bg-primary bg-opacity-10 rounded-circle d-flex align-items-center justify-content-center overflow-hidden shadow-sm" style="width: 45px; height: 45px; min-width: 45px;">
                <img v-if="authStore.userPhotoUrl" :src="authStore.userPhotoUrl" class="w-100 h-100 object-fit-cover" alt="Me">
                <i v-else class="bi bi-person-fill text-primary fs-5"></i>
              </div>
              <div class="input-group">
                <input v-model="novoComentario" type="text" class="form-control rounded-start-4 border-light bg-light px-3" placeholder="Escreva um comentário...">
                <button @click="addComentario" class="btn btn-primary rounded-end-4 px-4" :disabled="!novoComentario.trim() || addingComment">
                  <span v-if="addingComment" class="spinner-border spinner-border-sm"></span>
                  <i v-else class="bi bi-send-fill"></i>
                </button>
              </div>
            </div>

            <div v-for="(com, idx) in comentariosPaginados" :key="idx" class="d-flex mb-3">
              <div class="me-3 position-relative">
                <img v-if="com.hasFoto"
                     :src="`${config.public.apiBase}/utilizadores/${com.username}/foto?v=${Date.now()}`"
                     @error="com.hasFoto = false"
                     class="rounded-circle border shadow-sm object-fit-cover"
                     style="width: 40px; height: 40px; min-width: 40px;"
                     alt="Author">
                <div v-else
                     class="bg-info bg-opacity-25 text-info-emphasis border border-white rounded-circle d-flex align-items-center justify-content-center shadow-sm fw-bold"
                     style="width: 40px; height: 40px; min-width: 40px; font-size: 1.1rem;"
                     :title="com.username">
                  {{ com.username ? com.username.charAt(0).toUpperCase() : '?' }}
                </div>
              </div>
              <div class="bg-light p-3 rounded-4 w-100 shadow-sm border">
                <div class="d-flex justify-content-between align-items-center mb-1">
                  <strong class="text-dark small">{{ com.username }}</strong>
                  <small class="text-muted" style="font-size: 0.75rem;">
                    {{ com.data ? new Date(com.data).toLocaleString('pt-PT') : '' }}
                  </small>
                </div>
                <p class="mb-0 small text-secondary">{{ com.texto }}</p>
              </div>
            </div>
            <div v-if="!publicacao.comentarios?.length" class="text-center text-muted py-3 small">Ainda não existem comentários.</div>
            <div v-if="totalPages > 1" class="d-flex justify-content-center align-items-center gap-3 mt-4">
              <button
                  @click="currentPage--"
                  :disabled="currentPage === 1"
                  class="btn btn-sm btn-outline-primary rounded-circle shadow-sm"
                  style="width: 32px; height: 32px; padding: 0;">
                <i class="bi bi-chevron-left"></i>
              </button>

              <span class="small fw-bold text-muted">
                Página {{ currentPage }} de {{ totalPages }}
              </span>

              <button
                  @click="currentPage++"
                  :disabled="currentPage === totalPages"
                  class="btn btn-sm btn-outline-primary rounded-circle shadow-sm"
                  style="width: 32px; height: 32px; padding: 0;">
                <i class="bi bi-chevron-right"></i>
              </button>
            </div>
      <div class="row mt-4">
        <div class="col-12">
          <div class="card border-0 shadow-sm rounded-4">
            <div class="card-header bg-white py-3 border-0">
              <h5 class="mb-0 fw-bold">
                <i class="bi bi-clock-history text-primary me-2"></i>Histórico
                de Atividade
              </h5>
            </div>
            <div class="card-body p-0">
              <div class="table-responsive">
                <table class="table table-hover align-middle mb-0">
                  <thead class="bg-light text-uppercase small text-muted">
                    <tr>
                      <th scope="col" class="ps-4">Data</th>
                      <th scope="col">Utilizador</th>
                      <th scope="col">Tipo de Ação</th>
                      <th scope="col" class="pe-4">Descrição</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="log in publicacao.logs" :key="log.id">
                      <td class="ps-4 text-nowrap text-muted small">
                        <i class="bi bi-calendar3 me-2 opacity-50"></i
                        >{{ log.timestamp }}
                      </td>
                      <td class="fw-bold">
                        <i class="bi bi-person-circle me-1 text-primary"></i
                        >{{ log.username }}
                      </td>
                      <td>
                        <span :class="getBadgeClass(log.type)">
                          {{ formatType(log.type) }}
                        </span>
                      </td>
                      <td class="pe-4 text-secondary small">
                        {{ log.description }}
                      </td>
                    </tr>
                    <tr v-if="!publicacao.logs || publicacao.logs.length === 0">
                      <td colspan="4" class="text-center py-5 text-muted">
                        <i class="bi bi-inbox fs-2 d-block mb-2 opacity-25"></i>
                        <span
                          >Não existem registos históricos para esta
                          publicação.</span
                        >
                      </td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>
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
const router = useRouter();
const authStore = useAuthStore();
const config = useRuntimeConfig();
const publicacaoId = route.params.id;

// UI States
const summaryResult = ref(null);
const isEditingResumo = ref(false);
const resumoEditado = ref("");
const savingResumo = ref(false);
const errorMessage = ref(null);
const selectedFile = ref(null);
const uploading = ref(false);
const fileInputRef = ref(null);
const novoComentario = ref("");
const addingComment = ref(false);
const ratingSelecionado = ref(0);
const ratingLoading = ref(false);

// 1. Fetch Inicial de Dados
const { data: publicacao, pending, error, refresh } = await useFetch(
    `${config.public.apiBase}/publicacoes/${publicacaoId}`,
    {
      headers: { Authorization: `Bearer ${authStore.token}` },
      // Adiciona este transform para inicializar a flag de foto em cada comentário
      transform: (data) => {
        if (data.comentarios) {
          data.comentarios = data.comentarios.map(c => ({ ...c, hasFoto: true }));
        }
        return data;
      }
    }
);

// --- ADICIONAR ESTAS VARIÁVEIS ---
const itemsPerPage = 5;
const currentPage = ref(1);

// Computed para filtrar os comentários da página atual
const comentariosPaginados = computed(() => {
  if (!publicacao.value || !publicacao.value.comentarios) return [];
  const start = (currentPage.value - 1) * itemsPerPage;
  const end = start + itemsPerPage;
  return publicacao.value.comentarios.slice(start, end);
});

// Computed para saber o total de páginas
const totalPages = computed(() => {
  if (!publicacao.value || !publicacao.value.comentarios) return 0;
  return Math.ceil(publicacao.value.comentarios.length / itemsPerPage);
});

// Função para atualizar os dados manualmente (usada após ratings, etc.)
async function fetchPublicacao() {
  try {
    await refresh();
    if (publicacao.value?.ratingUtilizador)
      ratingSelecionado.value = publicacao.value.ratingUtilizador;
  } catch (err) {
    console.error("Erro reload", err);
  }
}

watch(
  publicacao,
  (newVal) => {
    if (newVal && newVal.ratingUtilizador)
      ratingSelecionado.value = newVal.ratingUtilizador;
  },
  { immediate: true },
);

function podeGerir(pub) {
  const dados = pub && pub.value ? pub.value : pub;
  if (!dados || !dados.autores || !authStore.user) return false;
  if (authStore.isAdmin || authStore.isResponsavel) return true;
  const limpar = (str) =>
    str
      .toLowerCase()
      .normalize("NFD")
      .replace(/[\u0300-\u036f]/g, "")
      .trim();
  const meuUsername = limpar(authStore.user.username);
  return dados.autores.some((autor) => {
    const nomeAutor = limpar(autor);
    return nomeAutor.includes(meuUsername) || meuUsername.includes(nomeAutor);
  });
}

function clearSelection() {
  selectedFile.value = null;
  if (fileInputRef.value) fileInputRef.value.value = "";
}

// --- RATING (LÓGICA NOVA COM BOTÃO) ---
// Helpers para a Tabela de Logs (Consistência com Histórico Global)
function formatType(type) {
  if (!type) return "N/A";
  return type.replace(/_/g, " ");
}

function getBadgeClass(type) {
  const baseClass = "badge rounded-pill border px-3 py-1 fw-bold small ";
  if (!type)
    return (
      baseClass + "bg-secondary bg-opacity-10 text-secondary border-secondary"
    );
  const t = type.toUpperCase();
  if (t.includes("UPLOAD") || t.includes("CRIACAO"))
    return baseClass + "bg-success bg-opacity-10 text-success border-success";
  if (t.includes("EDICAO") || t.includes("UPDATE"))
    return baseClass + "bg-warning bg-opacity-10 text-warning border-warning";
  if (t.includes("REMOCAO") || t.includes("DELETE"))
    return baseClass + "bg-danger bg-opacity-10 text-danger border-danger";
  return (
    baseClass + "bg-secondary bg-opacity-10 text-secondary border-secondary"
  );
}

// --- RESTO DAS AÇÕES (Rating, Comentários, etc.) ---
async function submeterRatingAtual() {
  if (ratingSelecionado.value === 0) return;
  ratingLoading.value = true;
  try {
    await $fetch(
      `${config.public.apiBase}/publicacoes/${publicacaoId}/ratings`,
      {
        method: "POST",
        headers: {
          Authorization: `Bearer ${authStore.token}`,
          "Content-Type": "application/json",
        },
        body: { value: ratingSelecionado.value },
      },
    );
    await fetchPublicacao();
    alert("Obrigado! A sua classificação foi registada.");
  } catch (e) {
    console.error(e);
    alert("Erro ao submeter rating. Tente novamente.");
  } finally {
    ratingLoading.value = false;
  }
}

async function addComentario() {
  if (!novoComentario.value.trim()) return;
  addingComment.value = true;
  try {
    await $fetch(
      `${config.public.apiBase}/publicacoes/${publicacaoId}/comentarios`,
      {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${authStore.token}`,
        },
        body: { texto: novoComentario.value },
      },
    );
    novoComentario.value = "";
    refresh();
  } catch (err) {
    alert("Erro ao comentar.");
  } finally {
    addingComment.value = false;
  }
}

async function toggleConfidencialidade() {
  try {
    const novoEstado = !publicacao.value.confidencial;
    await $fetch(
      `${config.public.apiBase}/publicacoes/${publicacaoId}/visibilidade`,
      {
        method: "PATCH",
        headers: { Authorization: `Bearer ${authStore.token}` },
        query: { confidencial: novoEstado },
      },
    );
    refresh();
  } catch (err) {
    alert("Erro ao mudar visibilidade.");
  }
}

function startEditResumo() {
  resumoEditado.value = publicacao.value.resumo;
  errorMessage.value = null;
  isEditingResumo.value = true;
}
function cancelEditResumo() {
  isEditingResumo.value = false;
  errorMessage.value = null;
}

async function saveResumo() {
  savingResumo.value = true;
  errorMessage.value = null;
  try {
    await $fetch(`${config.public.apiBase}/publicacoes/${publicacaoId}`, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${authStore.token}`,
      },
      body: {
        ...publicacao.value,
        resumo: resumoEditado.value,
        version: publicacao.value.version,
      },
    });
    publicacao.value.resumo = resumoEditado.value;
    isEditingResumo.value = false;
    refresh();
  } catch (err) {
    if (
      err.response &&
      (err.response.status === 409 || err.response.status === 412)
    ) {
      errorMessage.value =
        "⚠️ CONFLITO: Outro utilizador modificou esta publicação. Copia o teu texto, atualiza a página e tenta novamente.";
    } else {
      errorMessage.value = "Erro ao guardar. Verifique a ligação.";
    }
  } finally {
    savingResumo.value = false;
  }
}

function handleFileSelect(event) {
  selectedFile.value = event.target.files[0];
}

async function uploadFile() {
  if (!selectedFile.value) return;
  uploading.value = true;
  const formData = new FormData();
  formData.append("file", selectedFile.value);
  formData.append("publicationId", publicacaoId);
  try {
    await $fetch(`${config.public.apiBase}/documents/upload`, {
      method: "POST",
      body: formData,
      headers: { Authorization: `Bearer ${authStore.token}` },
    });
    selectedFile.value = null;
    if (fileInputRef.value) fileInputRef.value.value = "";
    refresh();
  } catch (err) {
    console.error(err);
  } finally {
    uploading.value = false;
  }
}

async function downloadDocument(docId, filename) {
  try {
    const blob = await $fetch(
      `${config.public.apiBase}/documents/${docId}/download`,
      {
        headers: { Authorization: `Bearer ${authStore.token}` },
        responseType: "blob",
      },
    );
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.setAttribute("download", filename);
    link.click();
    window.URL.revokeObjectURL(url);
  } catch (err) {
    alert("Erro no download.");
  }
}

async function generateSummary(docId) {
  summaryResult.value = "A gerar resumo com IA...";
  try {
    const text = await $fetch(
      `${config.public.apiBase}/documents/${docId}/summary`,
      {
        method: "POST",
        headers: { Authorization: `Bearer ${authStore.token}` },
      },
    );
    await refresh();
    publicacao.value.resumo = text;
    resumoEditado.value = text;
    summaryResult.value = "Resumo gerado com sucesso. Podes editar agora.";
  } catch (err) {
    summaryResult.value = null;
    alert("Erro na IA.");
  }
}

async function deleteDocument(docId) {
  if (!confirm("Apagar ficheiro?")) return;
  try {
    await $fetch(`${config.public.apiBase}/documents/${docId}`, {
      method: "DELETE",
      headers: { Authorization: `Bearer ${authStore.token}` },
    });
    refresh();
  } catch (err) {
    alert("Erro.");
  }
}

async function confirmarEliminacao() {
  if (!confirm("Eliminar permanentemente?")) return;
  try {
    await $fetch(`${config.public.apiBase}/publicacoes/${publicacaoId}`, {
      method: "DELETE",
      headers: { Authorization: `Bearer ${authStore.token}` },
    });
    router.push("/publicacoes");
  } catch (err) {
    alert("Erro ao eliminar.");
  }
}

function formatarData(data) {
  return data ? new Date(data).toLocaleDateString("pt-PT") : "N/A";
}
function getIconByType(tipo) {
  const icons = {
    ARTIGO_CIENTIFICO: "bi-journal-text",
    LIVRO: "bi-book-fill",
    SOFTWARE: "bi-code-slash",
    TESE: "bi-mortarboard-fill",
  };
  return icons[tipo] || "bi-file-earmark-richtext";
}
</script>

<style scoped>
.border-dashed {
  border-style: dashed !important;
  border-width: 2px !important;
}
textarea:focus {
  border-color: #0d6efd;
  box-shadow: 0 0 0 0.25rem rgba(13, 110, 253, 0.1);
}
.shadow-inner {
  box-shadow: inset 0 2px 4px 0 rgba(0, 0, 0, 0.05);
}
.display-4 i {
  font-size: 3rem;
}
.table th {
  border-top: none;
}
</style>
