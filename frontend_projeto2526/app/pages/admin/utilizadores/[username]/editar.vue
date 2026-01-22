<template>
  <div class="container mt-5 mb-5">
    
    <div class="d-flex justify-content-between align-items-center mb-4">
      <div>
        <h3 class="fw-bold text-dark mb-0">
          <i class="bi bi-pencil-square text-primary me-2"></i>Editar Utilizador
        </h3>
        <span v-if="user" class="text-muted small">Atualizar dados de @{{ user.username }}</span>
      </div>
      
      <nuxt-link to="/admin/utilizadores" class="btn btn-outline-secondary rounded-pill px-4 shadow-sm">
        <i class="bi bi-arrow-left me-1"></i> Voltar
      </nuxt-link>
    </div>

    <div class="row justify-content-center">
      <div class="col-lg-8">
        
        <div v-if="pending" class="text-center py-5">
          <div class="spinner-border text-primary" role="status"></div>
          <p class="text-muted mt-2">A carregar dados...</p>
        </div>

        <div v-else-if="error || !user" class="alert alert-danger shadow-sm rounded-4 border-0 p-4">
          <div class="d-flex align-items-center">
            <i class="bi bi-exclamation-triangle-fill fs-2 me-3"></i>
            <div>
              <h5 class="fw-bold mb-1">Erro ao carregar dados</h5>
              <p class="mb-0">Não foi possível encontrar o utilizador solicitado.</p>
            </div>
          </div>
          <div class="mt-3">
             <nuxt-link to="/admin/utilizadores" class="btn btn-sm btn-outline-danger">Voltar à lista</nuxt-link>
          </div>
        </div>

        <div v-else class="card border-0 shadow-lg rounded-4 overflow-hidden">
          
          <div class="card-header bg-primary bg-gradient text-white py-3">
            <div class="d-flex align-items-center gap-2">
              <div class="bg-white bg-opacity-25 rounded-circle p-2 d-flex align-items-center justify-content-center" style="width: 40px; height: 40px;">
                <i class="bi bi-person-gear fs-5"></i>
              </div>
              <div>
                <h5 class="mb-0 fw-bold">Dados da Conta</h5>
                <small class="text-white-50">Edição administrativa</small>
              </div>
            </div>
          </div>

          <div class="card-body p-4 p-md-5">

            <div class="d-flex align-items-center mb-5 pb-4 border-bottom">
                <div class="position-relative me-4">
                    <img
                        v-if="user.photo"
                        :src="photoUrl"
                        class="rounded-circle object-fit-cover shadow-sm"
                        style="width: 100px; height: 100px"
                        alt="Foto"
                        @error="handleImageError"
                    />
                    <div
                        v-else
                        class="bg-light rounded-circle d-flex align-items-center justify-content-center text-primary fw-bold fs-2 shadow-sm"
                        style="width: 100px; height: 100px"
                    >
                        {{ getInitials(user.name) }}
                    </div>

                    <button 
                        class="btn btn-sm btn-primary rounded-circle position-absolute bottom-0 end-0 border-white border-2 shadow"
                        style="width: 32px; height: 32px; padding: 0;"
                        @click="triggerFileInput"
                        title="Alterar foto deste utilizador"
                        type="button"
                    >
                        <i class="bi bi-camera-fill small"></i>
                    </button>
                    
                    <input 
                        type="file" 
                        ref="fileInput" 
                        class="d-none" 
                        accept="image/png, image/jpeg" 
                        @change="onUploadPhoto"
                    >
                </div>
                <div>
                    <h5 class="fw-bold mb-1">{{ user.name }}</h5>
                    <p class="text-muted small mb-0">
                        Role atual: <span class="badge bg-secondary">{{ user.role }}</span>
                        <br>
                        <span class="text-info fst-italic" v-if="uploading">A carregar nova foto...</span>
                    </p>
                </div>
            </div>

            <form @submit.prevent="onUpdateUser">
              
              <h6 class="text-uppercase text-muted small fw-bold mb-3 border-bottom pb-2">
                <i class="bi bi-lock-fill me-1"></i> Informação do Sistema
              </h6>

              <div class="row g-4 mb-4">
                <div class="col-md-6">
                  <label class="form-label small fw-bold text-secondary">USERNAME</label>
                  <div class="input-group">
                    <span class="input-group-text bg-light border-end-0 text-muted">
                      <i class="bi bi-person-badge-fill"></i>
                    </span>
                    <input
                      type="text"
                      class="form-control bg-light text-muted border-start-0 ps-0"
                      :value="user.username"
                      disabled
                      readonly
                    />
                    <span class="input-group-text bg-light border-start-0 text-muted">
                      <i class="bi bi-lock-fill small"></i>
                    </span>
                  </div>
                </div>

                <div class="col-md-6">
                  <label class="form-label small fw-bold text-secondary">FUNÇÃO (ROLE)</label>
                  <div class="input-group">
                    <span class="input-group-text bg-white border-end-0 text-primary">
                      <i class="bi bi-shield-fill"></i>
                    </span>
                    <select 
                        v-model="form.role" 
                        class="form-select border-start-0 ps-0"
                        :class="{'text-danger fw-bold': form.role !== user.role}"
                    >
                        <option value="Administrador">Administrador</option>
                        <option value="Colaborador">Colaborador</option>
                        <option value="Responsavel">Responsável</option>
                    </select>
                  </div>
                  <div v-if="form.role !== user.role" class="form-text text-warning">
                    <i class="bi bi-info-circle"></i> Atenção: Alterar a role modifica as permissões imediatamente.
                  </div>
                </div>
              </div>

              <h6 class="text-uppercase text-muted small fw-bold mb-3 border-bottom pb-2 mt-4">
                <i class="bi bi-pencil-fill me-1"></i> Dados Pessoais
              </h6>

              <div class="row g-4 mb-4">
                <div class="col-12">
                  <label for="name" class="form-label small fw-bold text-secondary">NOME COMPLETO</label>
                  <div class="input-group">
                    <span class="input-group-text bg-white border-end-0 text-primary">
                      <i class="bi bi-person-fill"></i>
                    </span>
                    <input
                      v-model="form.name"
                      type="text"
                      class="form-control border-start-0 ps-0"
                      id="name"
                      required
                    />
                  </div>
                </div>

                <div class="col-12">
                  <label for="email" class="form-label small fw-bold text-secondary">EMAIL</label>
                  <div class="input-group">
                    <span class="input-group-text bg-white border-end-0 text-primary">
                      <i class="bi bi-envelope-at-fill"></i>
                    </span>
                    <input
                      v-model="form.email"
                      type="email"
                      class="form-control border-start-0 ps-0"
                      id="email"
                      required
                    />
                  </div>
                </div>
              </div>

              <transition-group name="fade">
                <div
                  v-for="(msg, index) in messages"
                  :key="index"
                  :class="`alert alert-${msg.type} d-flex align-items-center mt-3`"
                  role="alert"
                >
                  <i v-if="msg.type === 'success'" class="bi bi-check-circle-fill me-2 fs-5"></i>
                  <i v-else class="bi bi-exclamation-triangle-fill me-2 fs-5"></i>
                  <div>{{ msg.text }}</div>
                  <button type="button" class="btn-close ms-auto" @click="removeMessage(index)"></button>
                </div>
              </transition-group>

              <div class="d-flex justify-content-end gap-2 mt-5 pt-3 border-top">
                <nuxt-link to="/admin/utilizadores" class="btn btn-light border btn-lg rounded-pill px-4">
                  Cancelar
                </nuxt-link>
                
                <button
                  type="submit"
                  class="btn btn-primary btn-lg rounded-pill px-4 shadow-sm"
                  :disabled="saving"
                >
                  <span v-if="saving" class="spinner-border spinner-border-sm me-2"></span>
                  <span v-else><i class="bi bi-save-fill me-1"></i> Guardar Alterações</span>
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
import { useUsersStore } from "~/stores/users-store";

definePageMeta({ middleware: "auth" });
useHead({ title: 'Editar Utilizador' });

const route = useRoute();
const router = useRouter();
const authStore = useAuthStore();
const usersStore = useUsersStore();
const config = useRuntimeConfig();

if (!authStore.isAdmin) {
  router.push("/");
}

const usernameParam = route.params.username;

// --- PROTEÇÃO DE ROTA (NOVO) ---
// Se tentar editar o próprio user por esta rota, redireciona para a lista.
if (authStore.user && authStore.user.username === usernameParam) {
    router.push('/admin/utilizadores');
}
// -------------------------------

const messages = ref([]);
const saving = ref(false);
const uploading = ref(false);
const fileInput = ref(null);

const form = reactive({ name: "", email: "", role: "" });

// O fetch só será executado se o redirecionamento acima não ocorrer
const { data: user, pending, error, refresh } = await useFetch(`${config.public.apiBase}/utilizadores/${usernameParam}`, {
  headers: { Authorization: `Bearer ${authStore.token}` },
  key: `edit-user-${usernameParam}`
});

const photoUrl = computed(() => {
    if(!user.value || !user.value.photo) return null;
    return `${config.public.apiBase}/utilizadores/${usernameParam}/foto?v=${user.value.photo}&t=${Date.now()}`;
});

watch(user, (newUser) => {
  if (newUser) {
    form.name = newUser.name;
    form.email = newUser.email;
    form.role = newUser.role;
  }
}, { immediate: true });

function removeMessage(index) {
  messages.value.splice(index, 1);
}

function triggerFileInput() {
    fileInput.value.click();
}

async function onUploadPhoto(event) {
    const file = event.target.files[0];
    if (!file) return;

    if (file.size > 2 * 1024 * 1024) {
        messages.value.push({ type: "danger", text: "A imagem é demasiado grande (Máx 2MB)." });
        return;
    }

    uploading.value = true;
    messages.value = [];

    try {
        await usersStore.uploadUserPhoto(usernameParam, file);
        await refresh(); 
        messages.value.push({ type: "success", text: "Foto atualizada com sucesso!" });
    } catch (e) {
        console.error(e);
        messages.value.push({ type: "danger", text: "Erro ao atualizar a foto." });
    } finally {
        uploading.value = false;
        event.target.value = null; 
    }
}

function handleImageError(e) {
    e.target.style.display = 'none';
}

function getInitials(name) {
    if (!name) return "?";
    const parts = name.split(" ");
    if (parts.length === 1) return parts[0].charAt(0).toUpperCase();
    return (parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
}

async function onUpdateUser() {
  saving.value = true;
  messages.value = [];

  try {
    let successMsg = "";

    // 1. Atualizar Perfil
    if (form.name !== user.value.name || form.email !== user.value.email) {
        await usersStore.updateUser({
            username: usernameParam,
            name: form.name,
            email: form.email,
        });
        successMsg += "Perfil atualizado. ";
    }

    // 2. Atualizar Role
    if (form.role !== user.value.role) {
        await usersStore.changeRole(usernameParam, form.role);
        successMsg += "Role alterada com sucesso. ";
    }

    if (successMsg === "") {
        successMsg = "Não foram detetadas alterações.";
    }

    messages.value.push({
      type: "success",
      text: successMsg
    });
    
    await refresh();

  } catch (e) {
    console.error(e);
    messages.value.push({
      type: "danger",
      text: "Erro ao atualizar. Verifique os dados ou permissões."
    });
  } finally {
    saving.value = false;
  }
}
</script>

<style scoped>
.object-fit-cover { object-fit: cover; }
.input-group-text { background-color: transparent; }
.form-control:focus, .form-select:focus { box-shadow: none; border-color: #dee2e6; }
.input-group:focus-within { box-shadow: 0 0 0 0.25rem rgba(13, 110, 253, 0.25); border-radius: 0.375rem; }
.input-group:focus-within .form-control, .input-group:focus-within .input-group-text, .input-group:focus-within .form-select { border-color: #86b7fe; }
.fade-enter-active, .fade-leave-active { transition: opacity 0.3s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>