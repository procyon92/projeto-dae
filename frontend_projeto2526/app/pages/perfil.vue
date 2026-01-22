<template>
  <div class="container mt-5 mb-5">
    
    <div class="d-flex justify-content-between align-items-center mb-4">
      <div>
        <h3 class="fw-bold text-dark mb-0">
          <i class="bi bi-person-circle text-primary me-2"></i>O Meu Perfil
        </h3>
        <span class="text-muted small">Gerir conta, dados pessoais e segurança</span>
      </div>
      <nuxt-link
        to="/"
        class="btn btn-outline-secondary rounded-pill px-4 shadow-sm"
      >
        <i class="bi bi-arrow-left me-1"></i> Voltar ao Início
      </nuxt-link>
    </div>

    <transition-group name="fade">
      <div
        v-for="(msg, index) in messages"
        :key="index"
        :class="`alert alert-${msg.type} d-flex align-items-center shadow-sm rounded-4 border-0 mb-3`"
        role="alert"
      >
        <div :class="`bg-${msg.type} bg-opacity-10 text-${msg.type} p-2 rounded-circle me-3`">
            <i v-if="msg.type === 'success'" class="bi bi-check-lg fs-5"></i>
            <i v-else class="bi bi-exclamation-triangle-fill fs-5"></i>
        </div>
        <div class="fw-medium">{{ msg.text }}</div>
        <button
          type="button"
          class="btn-close ms-auto"
          @click="removeMessage(index)"
          aria-label="Close"
        ></button>
      </div>
    </transition-group>

    <div class="row g-4">
      
      <div class="col-lg-4">
        <div class="card border-0 shadow-lg rounded-4 overflow-hidden">
          
          <div class="bg-primary bg-gradient p-4 text-center" style="height: 120px;"></div>
          
          <div class="card-body text-center pt-0 position-relative">
            
            <div class="position-absolute top-0 start-50 translate-middle">
              <div class="bg-white p-1 rounded-circle shadow-sm">
                <div class="bg-light rounded-circle d-flex align-items-center justify-content-center text-primary fw-bold display-4" 
                     style="width: 100px; height: 100px;">
                  {{ getInitials(user?.name) }}
                </div>
              </div>
            </div>

            <div class="mt-5 pt-3">
              <h4 class="fw-bold text-dark mb-0">{{ user?.name || 'Utilizador' }}</h4>
              <p class="text-muted mb-2">@{{ user?.username }}</p>
              
              <span :class="getRoleBadgeClass(user?.role)" class="px-3 py-1 mb-3">
                {{ user?.role || 'Membro' }}
              </span>

              <div class="text-start mt-4 border-top pt-3">
                <p class="small text-uppercase text-muted fw-bold mb-2">Informação de Conta</p>
                
                <div class="d-flex align-items-center mb-3">
                  <div class="icon-square bg-light text-primary rounded-3 me-3 p-2">
                    <i class="bi bi-envelope-fill"></i>
                  </div>
                  <div>
                    <span class="d-block small text-muted">Email</span>
                    <span class="text-dark fw-medium">{{ user?.email }}</span>
                  </div>
                </div>

                <div class="d-flex align-items-center">
                  <div class="icon-square bg-light text-primary rounded-3 me-3 p-2">
                     <i class="bi bi-shield-lock-fill"></i>
                  </div>
                  <div>
                    <span class="d-block small text-muted">Estado</span>
                    <span class="badge bg-success bg-opacity-10 text-success rounded-pill">Ativo</span>
                  </div>
                </div>
              </div>
              
              <div class="d-grid gap-2 mt-4">
                 <nuxt-link to="/historico" class="btn btn-outline-primary rounded-pill">
                    <i class="bi bi-clock-history me-2"></i>Ver o meu Histórico
                 </nuxt-link>
              </div>

            </div>
          </div>
        </div>
      </div>

      <div class="col-lg-8">
        
        <div class="card border-0 shadow-sm rounded-4 mb-4">
          <div class="card-header bg-white py-3 border-bottom-0">
             <div class="d-flex align-items-center gap-2">
               <div class="bg-primary bg-opacity-10 text-primary p-2 rounded-circle">
                  <i class="bi bi-pencil-fill"></i>
               </div>
               <h5 class="mb-0 fw-bold">Editar Dados Pessoais</h5>
             </div>
          </div>
          
          <div class="card-body pt-0">
            <form @submit.prevent="onUpdateProfile">
              <div class="row">
                 <div class="col-md-6 mb-3">
                    <label class="form-label small fw-bold text-secondary">NOME COMPLETO</label>
                    <div class="input-group">
                       <span class="input-group-text bg-light border-end-0 text-muted"><i class="bi bi-person"></i></span>
                       <input v-model="profileForm.name" type="text" class="form-control bg-light border-start-0" required />
                    </div>
                 </div>
                 <div class="col-md-6 mb-3">
                    <label class="form-label small fw-bold text-secondary">EMAIL</label>
                    <div class="input-group">
                       <span class="input-group-text bg-light border-end-0 text-muted"><i class="bi bi-envelope"></i></span>
                       <input v-model="profileForm.email" type="email" class="form-control bg-light border-start-0" required />
                    </div>
                 </div>
              </div>
              
              <div class="d-flex justify-content-end mt-2">
                 <button type="submit" class="btn btn-primary rounded-pill px-4" :disabled="loading">
                    <span v-if="loading" class="spinner-border spinner-border-sm me-2"></span>
                    Guardar Alterações
                 </button>
              </div>
            </form>
          </div>
        </div>

        <div class="card border-0 shadow-sm rounded-4 overflow-hidden">
          <div class="card-header bg-white py-3 border-bottom-0">
             <div class="d-flex align-items-center gap-2">
               <div class="bg-danger bg-opacity-10 text-danger p-2 rounded-circle">
                  <i class="bi bi-shield-lock-fill"></i>
               </div>
               <h5 class="mb-0 fw-bold">Segurança</h5>
             </div>
          </div>

          <div class="card-body pt-0">
            <form @submit.prevent="onChangePassword">
              <div class="mb-4">
                <label class="form-label small fw-bold text-secondary">PASSWORD ATUAL</label>
                <input v-model="passwordForm.currentPassword" type="password" class="form-control" required />
              </div>

              <div class="row">
                 <div class="col-md-6 mb-3">
                    <label class="form-label small fw-bold text-secondary">NOVA PASSWORD</label>
                    <input v-model="passwordForm.newPassword" type="password" class="form-control" required minlength="4" />
                    <div class="form-text small">Mínimo 4 caracteres.</div>
                 </div>
                 <div class="col-md-6 mb-3">
                    <label class="form-label small fw-bold text-secondary">CONFIRMAR</label>
                    <input v-model="passwordForm.confirmationPassword" type="password" class="form-control" :class="{ 'is-invalid': passwordMismatch }" required />
                    <div v-if="passwordMismatch" class="invalid-feedback">As passwords não coincidem.</div>
                 </div>
              </div>

              <div class="d-flex justify-content-end mt-2">
                 <button type="submit" class="btn btn-outline-danger rounded-pill px-4" :disabled="loading || passwordMismatch">
                    <span v-if="loading" class="spinner-border spinner-border-sm me-2"></span>
                    Alterar Password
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
import { storeToRefs } from "pinia";

definePageMeta({ middleware: "auth" });
useHead({ title: "O Meu Perfil" });

const authStore = useAuthStore();
const { user } = storeToRefs(authStore);

const loading = ref(false);
const messages = ref([]);

const profileForm = reactive({ name: "", email: "" });
const passwordForm = reactive({
  currentPassword: "",
  newPassword: "",
  confirmationPassword: "",
});

// Helper para iniciais
function getInitials(name) {
  if (!name) return "?";
  const parts = name.split(" ");
  if (parts.length === 1) return parts[0].charAt(0).toUpperCase();
  return (parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
}

// Helper para Badge de Role
function getRoleBadgeClass(role) {
  const r = role ? role.toLowerCase() : '';
  if (r.includes('admin')) return "badge rounded-pill bg-primary";
  if (r.includes('respons')) return "badge rounded-pill bg-warning text-dark";
  return "badge rounded-pill bg-secondary";
}

// Sincronizar dados
watch(
  user,
  (newUser) => {
    if (newUser) {
      profileForm.name = newUser.name || "";
      profileForm.email = newUser.email || "";
    }
  },
  { immediate: true },
);

const passwordMismatch = computed(() => {
  return (
    passwordForm.newPassword &&
    passwordForm.confirmationPassword &&
    passwordForm.newPassword !== passwordForm.confirmationPassword
  );
});

function removeMessage(index) {
  messages.value.splice(index, 1);
}

async function onUpdateProfile() {
  loading.value = true;
  messages.value = [];
  try {
    await authStore.updateProfile({
      username: user.value.username,
      name: profileForm.name,
      email: profileForm.email,
    });
    messages.value.push({ type: "success", text: "Dados pessoais atualizados com sucesso!" });
  } catch (error) {
    messages.value.push({ type: "danger", text: "Erro ao atualizar perfil." });
  } finally {
    loading.value = false;
  }
}

async function onChangePassword() {
  if (passwordMismatch.value) return;

  loading.value = true;
  messages.value = [];
  try {
    await authStore.changePassword({
      currentPassword: passwordForm.currentPassword,
      newPassword: passwordForm.newPassword,
      confirmationPassword: passwordForm.confirmationPassword,
    });
    messages.value.push({ type: "success", text: "Password alterada com segurança." });
    
    passwordForm.currentPassword = "";
    passwordForm.newPassword = "";
    passwordForm.confirmationPassword = "";
  } catch (error) {
    const errorText = error.data ? error.data : "A password atual está incorreta.";
    messages.value.push({ type: "danger", text: errorText });
  } finally {
    loading.value = false;
  }
}
</script>

<style scoped>
.icon-square {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.form-control:focus {
  border-color: #86b7fe;
  box-shadow: 0 0 0 0.25rem rgba(13, 110, 253, 0.25);
}

/* Transições de Alerta */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>