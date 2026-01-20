<template>
  <div class="container mt-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <div>
        <h2 class="mb-0">
          <i class="bi bi-pencil-square me-2"></i>Editar Publicação
          <span v-if="publicacao" class="text-muted fs-5">ID: #{{ publicacao.id }}</span>
        </h2>
      </div>
      <nuxt-link :to="`/publicacoes`" class="btn btn-outline-secondary btn-sm">
        <i class="bi bi-arrow-left"></i> Cancelar e Voltar
      </nuxt-link>
    </div>

    <hr />

    <div v-for="(msg, index) in messages" :key="index"
         :class="`alert alert-${msg.type} alert-dismissible fade show shadow-sm`" role="alert">
      <i class="bi" :class="msg.type === 'success' ? 'bi-check-circle' : 'bi-exclamation-triangle'"></i>
      {{ msg.text }}
      <button type="button" class="btn-close" @click="messages.splice(index, 1)"></button>
    </div>

    <div v-if="pending" class="text-center py-5">
      <div class="spinner-border text-primary" role="status"></div>
      <p class="mt-2 text-muted">A carregar dados da publicação...</p>
    </div>

    <div v-else-if="error || !publicacao" class="alert alert-danger shadow-sm">
      <i class="bi bi-exclamation-octagon me-2"></i>
      Erro ao carregar dados. Verifique se o ID está correto ou se o servidor está ativo.
    </div>

    <div v-else class="card shadow-sm border-0">
      <div class="card-header bg-dark text-white fw-bold py-3">
        <i class="bi bi-journal-text me-2"></i>Informação da Publicação
      </div>
      <div class="card-body p-4">
        <form @submit.prevent="onUpdatePublicacao">

          <div class="mb-3">
            <label class="form-label fw-bold">Título</label>
            <input v-model="form.titulo" type="text" class="form-control" required />
          </div>

          <div class="row">
            <div class="col-md-6 mb-3">
              <label class="form-label fw-bold">Área Científica</label>
              <input
                  v-model="form.areaCientifica"
                  type="text"
                  class="form-control"
                  placeholder="Ex: Ciência de Dados"
                  required
              />
            </div>

            <div class="col-md-6 mb-3">
              <label class="form-label fw-bold">Tipo de Publicação</label>
              <select v-model="form.tipo" class="form-select" required>
                <option value="" disabled>Selecione um tipo...</option>
                <option v-for="t in tiposPublicacao" :key="t.value" :value="t.value">
                  {{ t.label }}
                </option>
              </select>
            </div>
          </div>

          <div class="mb-3">
            <label class="form-label fw-bold">Resumo (Abstract)</label>
            <textarea v-model="form.resumo" class="form-control" rows="5" required></textarea>
          </div>

          <div class="mb-4">
            <div class="form-check form-switch">
              <input v-model="form.confidencial" class="form-check-input" type="checkbox" id="checkConf" />
              <label class="form-check-label fw-bold" for="checkConf">Confidencial</label>
            </div>
            <div class="form-text">As publicações confidenciais não são visíveis para utilizadores externos se tiverem role Colaborador.</div>
          </div>

          <div class="d-flex justify-content-end gap-2 border-top pt-3">
            <button type="submit" class="btn btn-success px-4" :disabled="saving">
              <span v-if="saving" class="spinner-border spinner-border-sm me-1"></span>
              <i v-else class="bi bi-save me-2"></i> Guardar Alterações
            </button>
          </div>
        </form>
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
const idParam = route.params.id;

const messages = ref([]);
const saving = ref(false);

const form = reactive({
  titulo: "",
  areaCientifica: "",
  tipo: "",
  resumo: "",
  confidencial: false,
});

// Lista fixa de tipos conforme a Enum do Backend
const tiposPublicacao = ref([
  { value: 'ARTIGO_CIENTIFICO', label: 'Artigo Científico' },
  { value: 'COMUNICACAO_CONFERENCIA', label: 'Comunicação em Conferência' },
  { value: 'LIVRO', label: 'Livro' },
  { value: 'RELATORIO_TECNICO', label: 'Relatório Técnico' },
  { value: 'PATENTE', label: 'Patente' },
  { value: 'DATASET', label: 'Dados Científicos (Dataset)' },
  { value: 'SOFTWARE', label: 'Software (Código Aberto)' },
  { value: 'MODELO_IA', label: 'Modelo de IA' },
  { value: 'BASE_DADOS', label: 'Base de Dados' },
  { value: 'TESE', label: 'Tese (Mestrado/Doutoramento)' },
  { value: 'ARTIGO_DIVULGACAO', label: 'Artigo de Divulgação' }
]);

// Carregar dados iniciais (GET /{id})
const { data: publicacao, pending, error } = await useFetch(
    `${config.public.apiBase}/publicacoes/${idParam}`,
    { headers: { Authorization: `Bearer ${authStore.token}` } }
);

// Preencher o formulário assim que os dados chegam
watch(publicacao, (val) => {
  if (val) {
    form.titulo = val.titulo;
    form.areaCientifica = val.areaCientifica;
    form.tipo = val.tipo;
    form.resumo = val.resumo;
    form.confidencial = val.confidencial;
  }
}, { immediate: true });

async function onUpdatePublicacao() {
  saving.value = true;
  messages.value = [];

  try {
    await $fetch(`${config.public.apiBase}/publicacoes/${idParam}`, {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${authStore.token}`
      },
      body: {
        id: idParam,
        titulo: form.titulo,
        areaCientifica: form.areaCientifica,
        tipo: form.tipo,
        resumo: form.resumo,
        confidencial: form.confidencial,
        version: publicacao.value.version // Necessário para Lock Optimista (Ficha 5)
      },
    });

    messages.value.push({ type: "success", text: "Publicação atualizada com sucesso!" });
    setTimeout(() => navigateTo(`/publicacoes`), 1000);
  } catch (e) {
    messages.value.push({ type: "danger", text: e.data || "Erro ao atualizar a publicação." });
  } finally {
    saving.value = false;
  }
}
</script>