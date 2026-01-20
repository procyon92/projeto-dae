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

        <div class="card shadow-sm border-0 mb-4">
          <div class="card-header bg-white py-3 d-flex justify-content-between align-items-center">
            <h5 class="mb-0"><i class="bi bi-paperclip me-2"></i>Documentos & Anexos</h5>
          </div>
          <div class="card-body">
            <div v-if="podeGerir" class="mb-4 p-3 border border-dashed rounded bg-light">
              <label class="form-label fw-bold small text-uppercase text-muted">Adicionar Novo Ficheiro</label>

              <div class="input-group">
                <input
                    type="file"
                    class="form-control"
                    id="inputGroupFile"
                    @change="handleFileSelect"
                    ref="fileInputRef"
                >
                <button
                    class="btn btn-primary"
                    type="button"
                    :disabled="!selectedFile || uploading"
                    @click="uploadFile"
                >
                  <span v-if="uploading" class="spinner-border spinner-border-sm me-2"></span>
                  <i v-else class="bi bi-cloud-upload me-2"></i>
                  Enviar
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

              <div v-if="uploadMessage" :class="`mt-2 alert alert-${uploadStatus === 'success' ? 'success' : 'danger'} py-1 small mb-0`">
                {{ uploadMessage }}
              </div>
            </div>

            <div v-if="publicacao.documentos && publicacao.documentos.length > 0">
              <ul class="list-group list-group-flush mt-2">
                <li v-for="doc in publicacao.documentos" :key="doc.id" class="list-group-item d-flex justify-content-between align-items-center flex-wrap">
                  <div class="text-truncate me-2" style="max-width: 200px;">
                    <i class="bi bi-file-earmark-pdf text-danger me-2"></i>
                    <span :title="doc.filename">{{ doc.filename }}</span>
                  </div>

                  <div class="btn-group btn-group-sm">
                    <button @click="downloadDocument(doc.id, doc.filename)" class="btn btn-outline-primary" title="Download">
                      <i class="bi bi-download"></i>
                    </button>

                    <button @click="generateSummary(doc.id)" class="btn btn-outline-success" title="Gerar Resumo IA">
                      <i class="bi bi-magic"></i> IA
                    </button>

                    <button v-if="podeGerir" @click="deleteDocument(doc.id)" class="btn btn-outline-danger" title="Apagar">
                      <i class="bi bi-trash"></i>
                    </button>
                  </div>
                </li>
              </ul>
            </div>
            <div v-else class="text-center text-muted py-2 small">
              Esta publicação ainda não tem documentos anexados.
            </div>

            <div v-if="summaryResult" class="alert alert-info mt-3 small">
              <div class="d-flex justify-content-between mb-2">
                <strong><i class="bi bi-robot me-2"></i>Resumo da IA:</strong>
                <button @click="summaryResult = null" class="btn-close btn-sm"></button>
              </div>
              <p class="mb-0" style="white-space: pre-wrap;">{{ summaryResult }}</p>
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

      </div> </div> </div> </template>

<script setup>
import { useAuthStore } from "~/stores/auth-store";

definePageMeta({ middleware: "auth" });

const route = useRoute();
const router = useRouter();
const authStore = useAuthStore();
const config = useRuntimeConfig();
const publicacaoId = route.params.id;
const summaryResult = ref(null);

// Dados da Publicação
const { data: publicacao, pending, error, refresh } = await useFetch(
    `${config.public.apiBase}/publicacoes/${publicacaoId}`,
    { headers: { Authorization: `Bearer ${authStore.token}` } }
);

// --- LÓGICA DE UPLOAD (Mantida do teu código) ---
const selectedFile = ref(null);
const uploading = ref(false);
const uploadMessage = ref("");
const uploadStatus = ref("");
const fileInputRef = ref(null);

function handleFileSelect(event) {
  const file = event.target.files[0];
  if (file) {
    selectedFile.value = file;
    uploadMessage.value = "";
  }
}

function clearSelection() {
  selectedFile.value = null;
  if (fileInputRef.value) fileInputRef.value.value = "";
}

async function uploadFile() {
  if (!selectedFile.value) return;

  uploading.value = true;
  uploadMessage.value = "";

  const formData = new FormData();
  formData.append('file', selectedFile.value);
  formData.append('publicationId', publicacaoId);

  try {
    // Pedido POST multipart/form-data automático
    await $fetch(`${config.public.apiBase}/documents/upload`, {
      method: 'POST',
      body: formData,
      headers: {
        Authorization: `Bearer ${authStore.token}`
      }
    });

    uploadStatus.value = 'success';
    uploadMessage.value = "Upload concluído com sucesso!";
    clearSelection();
    refresh(); // Atualiza para mostrar o novo documento na lista

  } catch (err) {
    console.error(err);
    uploadStatus.value = 'error';
    uploadMessage.value = "Erro no upload: " + (err.data || err.message);
  } finally {
    uploading.value = false;
  }
}

// --- OUTRAS LÓGICAS (Permissões, etc) ---
const podeGerir = computed(() => {
  if (!authStore.user || !publicacao.value) return false;

  const username = authStore.user.name;
  const autores = publicacao.value.autores;

  if (authStore.user.role === 'Administrador') return true;

  // Compatibilidade caso autores seja array ou string
  if (Array.isArray(autores)) {
    return autores.includes(username);
  }
  return autores === username;
});

function getStatusBadgeClass(isConfidencial) {
  return isConfidencial ? "badge bg-warning text-dark" : "badge bg-success";
}

async function toggleConfidencialidade() {
  try {
    await $fetch(`${config.public.apiBase}/publicacoes/${publicacaoId}/visibilidade`, {
      method: 'PATCH',
      headers: { Authorization: `Bearer ${authStore.token}` }
    });
    refresh();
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

// 1. Download Seguro (Envia o Token JWT)
async function downloadDocument(docId, filename) {
  try {
    const blob = await $fetch(`${config.public.apiBase}/documents/${docId}/download`, {
      method: 'GET',
      responseType: 'blob', // Importante para ficheiros binários
      headers: { Authorization: `Bearer ${authStore.token}` }
    });

    // Cria um link temporário para forçar o download no browser
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', filename);
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    window.URL.revokeObjectURL(url);
  } catch (err) {
    alert("Erro ao fazer download. Verifique se tem permissão.");
  }
}

// 2. Gerar Resumo com IA
async function generateSummary(docId) {
  summaryResult.value = "A gerar resumo inteligente... Por favor aguarde...";
  try {
    const text = await $fetch(`${config.public.apiBase}/documents/${docId}/summary`, {
      method: 'POST',
      headers: { Authorization: `Bearer ${authStore.token}` }
    });
    summaryResult.value = text;
  } catch (err) {
    summaryResult.value = null;
    alert("Erro ao gerar resumo: O serviço de IA pode estar indisponível.");
  }
}

// 3. Apagar Documento
async function deleteDocument(docId) {
  if (!confirm("Tem a certeza que quer apagar este ficheiro?")) return;
  try {
    await $fetch(`${config.public.apiBase}/documents/${docId}`, {
      method: 'DELETE',
      headers: { Authorization: `Bearer ${authStore.token}` }
    });
    refresh(); // Atualiza a lista automaticamente
  } catch (err) {
    alert("Erro ao apagar o documento.");
  }
}
</script>