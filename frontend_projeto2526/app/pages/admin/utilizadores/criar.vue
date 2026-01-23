<template>
  <div class="container mt-5 mb-5">
    
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h3 class="fw-bold text-dark mb-0">
        <i class="bi bi-person-plus-fill text-primary me-2"></i>Novo Utilizador
      </h3>
      <nuxt-link to="/admin/utilizadores" class="btn btn-outline-secondary rounded-pill px-4 shadow-sm">
        <i class="bi bi-arrow-left me-1"></i> Voltar
      </nuxt-link>
    </div>

    <div class="row justify-content-center">
      <div class="col-lg-8">
        
        <div class="card border-0 shadow-lg rounded-4 overflow-hidden">
          
          <div class="card-header bg-primary bg-gradient text-white py-3">
            <div class="d-flex align-items-center gap-2">
              <div class="bg-white bg-opacity-25 rounded-circle p-2 d-flex align-items-center justify-content-center" style="width: 40px; height: 40px;">
                <i class="bi bi-pencil-fill fs-6"></i>
              </div>
              <div>
                <h5 class="mb-0 fw-bold">Ficha de Registo</h5>
                <small class="text-white-50">Preencha os dados obrigatórios (*)</small>
              </div>
            </div>
          </div>

          <div class="card-body p-4 p-md-5">
            <form @submit.prevent="create">
              
              <h6 class="text-uppercase text-muted small fw-bold mb-3 border-bottom pb-2">
                <i class="bi bi-shield-lock me-1"></i> Acesso e Segurança
              </h6>

              <div class="row g-4 mb-4">
                <div class="col-md-6">
                  <label for="username" class="form-label small fw-bold text-secondary">USERNAME *</label>
                  <div class="input-group">
                    <span class="input-group-text bg-white border-end-0 text-primary">
                      <i class="bi bi-person-badge-fill"></i>
                    </span>
                    <input
                      v-model="userForm.username"
                      type="text"
                      class="form-control border-start-0 ps-0"
                      id="username"
                      required
                      placeholder="ex: a2123045"
                    />
                  </div>
                </div>

                <div class="col-md-6">
                  <label for="password" class="form-label small fw-bold text-secondary">PASSWORD *</label>
                  <div class="input-group">
                    <span class="input-group-text bg-white border-end-0 text-primary">
                      <i class="bi bi-key-fill"></i>
                    </span>
                    <input
                      v-model="userForm.password"
                      type="password"
                      class="form-control border-start-0 ps-0"
                      id="password"
                      required
                      placeholder="••••••••"
                    />
                  </div>
                </div>
              </div>

              <h6 class="text-uppercase text-muted small fw-bold mb-3 border-bottom pb-2 mt-4">
                <i class="bi bi-person-vcard me-1"></i> Identificação
              </h6>

              <div class="row g-4 mb-4">
                <div class="col-12">
                  <label for="name" class="form-label small fw-bold text-secondary">NOME COMPLETO *</label>
                  <div class="input-group">
                    <span class="input-group-text bg-white border-end-0 text-primary">
                      <i class="bi bi-person-fill"></i>
                    </span>
                    <input
                      v-model="userForm.name"
                      type="text"
                      class="form-control border-start-0 ps-0"
                      id="name"
                      required
                      placeholder="Nome e Apelido"
                    />
                  </div>
                </div>

                <div class="col-md-7">
                  <label for="email" class="form-label small fw-bold text-secondary">EMAIL INSTITUCIONAL *</label>
                  <div class="input-group">
                    <span class="input-group-text bg-white border-end-0 text-primary">
                      <i class="bi bi-envelope-at-fill"></i>
                    </span>
                    <input
                      v-model="userForm.email"
                      type="email"
                      class="form-control border-start-0 ps-0"
                      id="email"
                      required
                      placeholder="nome@instituto.pt"
                    />
                  </div>
                </div>

                <div class="col-md-5">
                  <label for="role" class="form-label small fw-bold text-secondary">PERFIL (ROLE) *</label>
                  <div class="input-group">
                    <span class="input-group-text bg-white border-end-0 text-primary">
                      <i class="bi bi-diagram-3-fill"></i>
                    </span>
                    <select
                      v-model="userForm.role"
                      class="form-select border-start-0 ps-0"
                      id="role"
                      required
                    >
                      <option value="" disabled selected>Selecione...</option>
                      <option value="Colaborador">Colaborador</option>
                      <option value="Responsavel">Responsável</option>
                      <option value="Administrador">Administrador</option>
                    </select>
                  </div>
                </div>
              </div>

              <transition name="fade">
                <div v-if="message" class="alert alert-danger d-flex align-items-center mt-4" role="alert">
                  <i class="bi bi-exclamation-triangle-fill me-2 fs-5"></i>
                  <div>{{ message }}</div>
                </div>
              </transition>

              <div class="d-flex justify-content-end gap-2 mt-5 pt-3 border-top">
                <nuxt-link to="/admin/utilizadores" class="btn btn-light border btn-lg rounded-pill px-4">
                  Cancelar
                </nuxt-link>
                
                <button
                  type="submit"
                  class="btn btn-primary btn-lg rounded-pill px-4 shadow-sm"
                  :disabled="loading"
                >
                  <span v-if="loading" class="spinner-border spinner-border-sm me-2"></span>
                  <span v-else><i class="bi bi-check-lg me-1"></i> Criar Registo</span>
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
import { useUsersStore } from "~/stores/users-store";
import { useAuthStore } from "~/stores/auth-store";

definePageMeta({ middleware: "auth" });
useHead({ title: 'Criar Utilizador' });

const usersStore = useUsersStore();
const authStore = useAuthStore();
const router = useRouter();

const message = ref("");
const loading = ref(false);

const userForm = reactive({
  username: "",
  password: "",
  name: "",
  email: "",
  role: "", 
  active: true,
});

onMounted(() => {
  if (!authStore.isAdmin) {
    router.push("/");
  }
});

async function create() {
  message.value = "";
  loading.value = true;

  try {
    await usersStore.createUser(userForm);
    router.push("/admin/utilizadores");
  } catch (error) {
    if (error.response?.status === 409) {
      message.value = `O username "${userForm.username}" já está a ser utilizado.`;
    } else if (error.response?.status === 400) {
      message.value = "Dados incorretos. Verifique o email ou se faltam campos.";
    } else {
      message.value = "Erro de servidor. Tente novamente mais tarde.";
    }
  } finally {
    loading.value = false;
  }
}
</script>

<style scoped>
/* Reutilização do estilo "Clean Inputs" */

.input-group-text {
  background-color: transparent;
}

.form-control:focus, .form-select:focus {
  box-shadow: none;
  border-color: #dee2e6;
}

/* Foco no grupo inteiro */
.input-group:focus-within {
  box-shadow: 0 0 0 0.25rem rgba(13, 110, 253, 0.25);
  border-radius: 0.375rem;
}

.input-group:focus-within .form-control,
.input-group:focus-within .form-select,
.input-group:focus-within .input-group-text {
  border-color: #86b7fe;
}

/* Transição de erro */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>