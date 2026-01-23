<template>
  <div class="container mt-5 mb-5">
    
    <transition name="fade">
      <div v-if="message" :class="`alert alert-${messageType} alert-dismissible fade show shadow-sm mb-4`"
           role="alert">
        <div class="d-flex align-items-center">
          <i v-if="messageType === 'success'" class="bi bi-check-circle-fill me-2 fs-5"></i>
          <i v-else class="bi bi-exclamation-triangle-fill me-2 fs-5"></i>
          <div><strong>{{ messageType === 'danger' ? 'Erro:' : 'Sucesso:' }}</strong> {{ message }}</div>
        </div>
        <button type="button" class="btn-close" @click="message = ''"></button>
      </div>
    </transition>

    <div class="card border-0 shadow-lg rounded-4 overflow-hidden">

      <div class="card-header bg-primary bg-gradient text-white py-3">
        <div class="row align-items-center">
          <div class="col-md-6 d-flex align-items-center gap-2">
            <div class="bg-white bg-opacity-25 rounded-circle p-2 d-flex align-items-center justify-content-center"
                 style="width: 40px; height: 40px;">
              <i class="bi bi-tags-fill fs-5"></i>
            </div>
            <div>
              <h5 class="mb-0 fw-bold">Gestão de Tags</h5>
              <small class="text-white-50">Configuração do Sistema</small>
            </div>
          </div>

          <div v-if="canManageTags" class="col-md-6 mt-3 mt-md-0">
            <form @submit.prevent="createTag" class="d-flex gap-2 justify-content-md-end">
              <input
                  v-model="newTagName"
                  type="text"
                  class="form-control form-control-sm w-auto"
                  placeholder="Nome da nova tag..."
                  required
              />
              <button type="submit" class="btn btn-light btn-sm text-primary fw-bold shadow-sm px-3">
                <i class="bi bi-plus-lg"></i> Criar
              </button>
            </form>
          </div>
        </div>
      </div>

      <div class="card-body p-0">

        <div v-if="loading" class="text-center py-5">
          <div class="spinner-border text-primary mb-3" role="status"></div>
          <p class="text-muted">A carregar catálogo de tags...</p>
        </div>

        <div v-else-if="tags.length === 0" class="text-center py-5">
          <i class="bi bi-folder-x fs-1 text-muted opacity-50"></i>
          <p class="text-muted mt-2">Não existem tags disponíveis.</p>
        </div>

        <div v-else class="table-responsive">
          <table class="table table-hover align-middle mb-0">
            <thead class="bg-light text-muted small text-uppercase">
            <tr>
              <th class="ps-4" style="width: 50px;">ID</th>
              <th>Nome</th>
              <th v-if="canManageTags" class="text-end pe-4">Ações</th>
            </tr>
            </thead>
            <tbody class="border-top-0">
            <tr v-for="tag in tags" :key="tag.id">
              <td class="ps-4">
                <span class="badge bg-light text-dark border">{{ tag.id }}</span>
              </td>

              <td>
                <div class="fw-bold text-dark">{{ tag.nome }}</div>
              </td>

              <td v-if="canManageTags" class="text-end pe-4">
                <button
                    @click="deleteTag(tag)"
                    class="btn btn-outline-danger btn-sm rounded-pill"
                    title="Remover Tag"
                >
                  <i class="bi bi-trash"></i> Remover
                </button>
              </td>
            </tr>
            </tbody>
          </table>
        </div>
      </div>

      <div class="card-footer bg-light border-top text-end py-2">
        <small class="text-muted">Total: <strong>{{ tags.length }}</strong> tags registadas</small>
      </div>

    </div>
  </div>
</template>

<script setup>
import { useAuthStore } from "~/stores/auth-store";
import { storeToRefs } from "pinia"; // IMPORTANTE: Falta muitas vezes este import!

const authStore = useAuthStore();
// Usar storeToRefs garante que se o user mudar (login/logout), a variável atualiza
const { user } = storeToRefs(authStore);

const config = useRuntimeConfig();
const api = config.public.apiBase;

const tags = ref([]);
const newTagName = ref("");
const loading = ref(true);
const message = ref("");
const messageType = ref("info");

// --- SEGURANÇA ROBUSTA ---
const canManageTags = computed(() => {
  // 1. Se não houver user, bloqueia
  if (!user.value) return false;

  // 2. Normalizar a role para evitar problemas de "Admin" vs "admin" vs "ADMIN"
  // Verifica se a propriedade existe. Se não for 'role', vê no JSON de debug qual é o nome certo (ex: 'groups', 'permissions')
  const role = String(user.value.role || '').toUpperCase();

  console.log("Role do utilizador:", role); // Olha para a consola do browser (F12)

  return role === 'ADMINISTRADOR' || role === 'RESPONSAVEL' || role === 'RESPONSÁVEL';
});

// --- READ (Listar) ---
async function fetchTags() {
  loading.value = true;
  try {
    const data = await $fetch(`${api}/tags`, {
      headers: { Authorization: `Bearer ${authStore.token}` }
    });
    tags.value = data;
  } catch (e) {
    showMessage("Erro ao carregar tags.", "danger");
  } finally {
    loading.value = false;
  }
}

// --- CREATE (EP24) ---
async function createTag() {
  if (!newTagName.value.trim()) return;

  try {
    await $fetch(`${api}/tags`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${authStore.token}`
      },
      body: { nome: newTagName.value }
    });

    showMessage("Tag criada com sucesso!", "success");
    newTagName.value = "";
    fetchTags();

  } catch (error) {
    if (error.response && error.response.status === 409) {
      showMessage("Já existe uma tag com esse nome!", "danger");
    } else if (error.response && error.response.status === 403) {
      showMessage("Não tens permissão para criar tags.", "danger");
    } else {
      showMessage("Erro ao criar tag.", "danger");
    }
  }
}

// --- DELETE (EP26) ---
async function deleteTag(tag) {
  if (!confirm(`Tens a certeza que queres apagar a tag "${tag.nome}"?`)) return;

  try {
    await $fetch(`${api}/tags/${tag.id}`, {
      method: 'DELETE',
      headers: { Authorization: `Bearer ${authStore.token}` }
    });

    showMessage("Tag removida com sucesso!", "success");
    fetchTags();

  } catch (error) {
    if (error.response && error.response.status === 409) {
      showMessage("Não é possível apagar: A tag está em uso numa publicação!", "danger");
    } else if (error.response && error.response.status === 403) {
      showMessage("Não tens permissão para apagar tags.", "danger");
    } else {
      showMessage("Erro ao remover tag.", "danger");
    }
  }
}

function showMessage(msg, type) {
  message.value = msg;
  messageType.value = type;
  setTimeout(() => message.value = "", 5000);
}

onMounted(() => {
  fetchTags();
});
</script>

<style scoped>
.fade-enter-active, .fade-leave-active { transition: opacity 0.5s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
.table-hover tbody tr:hover { background-color: rgba(0, 0, 0, 0.02); }
</style>