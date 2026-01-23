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
              <h5 class="mb-0 fw-bold">Catálogo de Tags</h5>
              <small class="text-white-50">Gere as tuas subscrições</small>
            </div>
          </div>

          <div v-if="canManageTags" class="col-md-6 mt-3 mt-md-0">
            <form @submit.prevent="createTag" class="d-flex gap-2 justify-content-md-end">
              <input v-model="newTagName" type="text" class="form-control form-control-sm w-auto"
                     placeholder="Nome da nova tag..." required />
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
          <p class="text-muted">A carregar dados...</p>
        </div>

        <div v-else-if="tags.length === 0" class="text-center py-5">
          <p class="text-muted">Não existem tags no sistema.</p>
        </div>

        <div v-else class="table-responsive">
          <table class="table table-hover align-middle mb-0">
            <thead class="bg-light text-muted small text-uppercase">
            <tr>
              <th class="ps-4">Nome da Tag</th>
              <th class="text-center">Notificações</th> <th v-if="canManageTags" class="text-end pe-4">Administração</th>
            </tr>
            </thead>
            <tbody class="border-top-0">
            <tr v-for="tag in tags" :key="tag.id">
              <td class="ps-4">
                <span class="fw-bold text-dark">{{ tag.nome }}</span>
              </td>

              <td class="text-center">
                <button
                    @click="toggleSubscription(tag)"
                    class="btn btn-sm rounded-pill transition-all"
                    :class="isSubscribed(tag.id) ? 'btn-warning text-white' : 'btn-outline-secondary'"
                >
                  <i :class="isSubscribed(tag.id) ? 'bi bi-bell-fill' : 'bi bi-bell'"></i>
                  {{ isSubscribed(tag.id) ? 'Subscrito' : 'Subscrever' }}
                </button>
              </td>

              <td v-if="canManageTags" class="text-end pe-4">
                <button @click="deleteTag(tag)" class="btn btn-outline-danger btn-sm border-0"
                        title="Apagar Tag">
                  <i class="bi bi-trash"></i>
                </button>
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
import { useAuthStore } from "~/stores/auth-store";
import { storeToRefs } from "pinia";

const authStore = useAuthStore();
const { user } = storeToRefs(authStore);
const config = useRuntimeConfig();
const api = config.public.apiBase;

const tags = ref([]);
const mySubscribedTagIds = ref([]); // Lista de IDs que o user segue
const newTagName = ref("");
const loading = ref(true);
const message = ref("");
const messageType = ref("info");

// --- PERMISSÕES ---
const canManageTags = computed(() => {
  if (!user.value) return false;
  const role = String(user.value.role || '').toUpperCase();
  return role === 'ADMINISTRADOR' || role === 'RESPONSAVEL';
});

// --- VERIFICAÇÃO AUXILIAR ---
function isSubscribed(tagId) {
  return mySubscribedTagIds.value.includes(tagId);
}

// --- LOAD DATA ---
async function loadData() {
  loading.value = true;
  try {
    // 1. Carregar Todas as Tags
    const tagsData = await $fetch(`${api}/tags`, {
      headers: { Authorization: `Bearer ${authStore.token}` }
    });
    tags.value = tagsData;

    // 2. Carregar o Perfil do User (Para saber as subscrições)
    // O username vem do AuthStore. Certifica-te que está lá.
    if (user.value && user.value.username) {
      const userData = await $fetch(`${api}/utilizadores/${user.value.username}`, {
        headers: { Authorization: `Bearer ${authStore.token}` }
      });

      // Extrair apenas os IDs das tags subscritas para o array local
      if (userData.subscribedTags) {
        mySubscribedTagIds.value = userData.subscribedTags.map(t => t.id);
      }
    }

  } catch (e) {
    console.error(e);
    showMessage("Erro ao carregar dados.", "danger");
  } finally {
    loading.value = false;
  }
}

// --- AÇÃO DE SUBSCREVER/CANCELAR ---
async function toggleSubscription(tag) {
  const isSub = isSubscribed(tag.id);
  const method = isSub ? 'DELETE' : 'POST'; // Se já segue, apaga. Se não, cria.

  try {
    await $fetch(`${api}/utilizadores/subscricoes/${tag.id}`, {
      method: method,
      headers: { Authorization: `Bearer ${authStore.token}` }
    });

    // Atualizar UI localmente (Otimista)
    if (isSub) {
      mySubscribedTagIds.value = mySubscribedTagIds.value.filter(id => id !== tag.id);
      showMessage(`Deixaste de seguir a tag "${tag.nome}".`, "success");
    } else {
      mySubscribedTagIds.value.push(tag.id);
      showMessage(`Subscreveste a tag "${tag.nome}".`, "success");
    }

  } catch (e) {
    showMessage("Erro ao alterar subscrição.", "danger");
  }
}

// --- CREATE TAG ---
async function createTag() {
  if (!newTagName.value.trim()) return;
  try {
    await $fetch(`${api}/tags`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${authStore.token}` },
      body: { nome: newTagName.value }
    });
    showMessage("Tag criada com sucesso!", "success");
    newTagName.value = "";
    loadData(); // Recarrega tudo
  } catch (error) {
    if (error.response && error.response.status === 409) showMessage("Tag já existe!", "danger");
    else showMessage("Erro ao criar tag.", "danger");
  }
}

// --- DELETE TAG ---
async function deleteTag(tag) {
  if (!confirm(`Apagar tag "${tag.nome}"?`)) return;
  try {
    await $fetch(`${api}/tags/${tag.id}`, {
      method: 'DELETE',
      headers: { Authorization: `Bearer ${authStore.token}` }
    });
    showMessage("Tag removida.", "success");
    loadData();
  } catch (error) {
    if (error.response && error.response.status === 409) showMessage("Tag em uso! Não pode ser apagada.", "danger");
    else showMessage("Erro ao remover tag.", "danger");
  }
}

function showMessage(msg, type) {
  message.value = msg;
  messageType.value = type;
  setTimeout(() => message.value = "", 4000);
}

onMounted(() => {
  loadData();
});
</script>

<style scoped>
.transition-all { transition: all 0.3s ease; }
.btn-warning { background-color: #ffc107; border: none; }
.btn-warning:hover { background-color: #e0a800; transform: scale(1.05); }
.table-hover tbody tr:hover { background-color: rgba(0,0,0,0.015); }
</style>