<template>
  <div class="container mt-5 mb-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <div>
        <h3 class="fw-bold text-dark mb-0">
          <i class="bi bi-person-circle text-primary me-2"></i>O Meu Perfil
        </h3>
        <span class="text-muted small">Gerir conta e segurança</span>
      </div>
      <nuxt-link
        to="/"
        class="btn btn-outline-secondary rounded-pill px-4 shadow-sm"
      >
        <i class="bi bi-arrow-left me-1"></i> Voltar
      </nuxt-link>
    </div>

    <transition-group name="fade">
      <div
        v-for="(msg, index) in messages"
        :key="index"
        :class="`alert alert-${msg.type} d-flex align-items-center shadow-sm rounded-3`"
        role="alert"
      >
        <i
          v-if="msg.type === 'success'"
          class="bi bi-check-circle-fill me-2 fs-5"
        ></i>
        <i v-else class="bi bi-exclamation-triangle-fill me-2 fs-5"></i>
        <div>{{ msg.text }}</div>
        <button
          type="button"
          class="btn-close ms-auto"
          @click="removeMessage(index)"
          aria-label="Close"
        ></button>
      </div>
    </transition-group>

    <div class="row g-4">
      <div class="col-lg-6">
        <div class="card border-0 shadow-lg rounded-4 overflow-hidden h-100">
          <div class="card-header bg-primary bg-gradient text-white py-3">
            <div class="d-flex align-items-center gap-2">
              <div
                class="bg-white bg-opacity-25 rounded-circle p-2 d-flex align-items-center justify-content-center"
                style="width: 40px; height: 40px"
              >
                <i class="bi bi-person-vcard fs-5"></i>
              </div>
              <h5 class="mb-0 fw-bold">Dados Pessoais</h5>
            </div>
          </div>

          <div class="card-body p-4">
            <form @submit.prevent="onUpdateProfile">
              <div class="mb-3">
                <label class="form-label small fw-bold text-secondary"
                  >USERNAME</label
                >
                <div class="input-group">
                  <span
                    class="input-group-text bg-light border-end-0 text-muted"
                    ><i class="bi bi-person-badge"></i
                  ></span>
                  <input
                    type="text"
                    class="form-control bg-light text-muted border-start-0 ps-0"
                    :value="user?.username"
                    disabled
                    readonly
                  />
                  <span
                    class="input-group-text bg-light border-start-0 text-muted"
                    ><i class="bi bi-lock-fill small"></i
                  ></span>
                </div>
              </div>

              <div class="mb-3">
                <label class="form-label small fw-bold text-secondary"
                  >FUNÇÃO</label
                >
                <div class="input-group">
                  <span
                    class="input-group-text bg-light border-end-0 text-muted"
                    ><i class="bi bi-shield-check"></i
                  ></span>
                  <input
                    type="text"
                    class="form-control bg-light text-muted border-start-0 ps-0"
                    :value="user?.role"
                    disabled
                    readonly
                  />
                  <span
                    class="input-group-text bg-light border-start-0 text-muted"
                    ><i class="bi bi-lock-fill small"></i
                  ></span>
                </div>
              </div>

              <div class="mb-3">
                <label class="form-label small fw-bold text-secondary"
                  >NOME COMPLETO</label
                >
                <div class="input-group">
                  <span
                    class="input-group-text bg-white border-end-0 text-primary"
                    ><i class="bi bi-person-fill"></i
                  ></span>
                  <input
                    v-model="profileForm.name"
                    type="text"
                    class="form-control border-start-0 ps-0"
                    required
                  />
                </div>
              </div>

              <div class="mb-4">
                <label class="form-label small fw-bold text-secondary"
                  >EMAIL</label
                >
                <div class="input-group">
                  <span
                    class="input-group-text bg-white border-end-0 text-primary"
                    ><i class="bi bi-envelope-at-fill"></i
                  ></span>
                  <input
                    v-model="profileForm.email"
                    type="email"
                    class="form-control border-start-0 ps-0"
                    required
                  />
                </div>
              </div>

              <div class="d-grid mt-auto">
                <button
                  type="submit"
                  class="btn btn-primary btn-lg rounded-pill shadow-sm"
                  :disabled="loading"
                >
                  <span
                    v-if="loading"
                    class="spinner-border spinner-border-sm me-2"
                  ></span>
                  <span v-else
                    ><i class="bi bi-check-lg me-1"></i> Atualizar Dados</span
                  >
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>

      <div class="col-lg-6">
        <div class="card border-0 shadow-lg rounded-4 overflow-hidden h-100">
          <div class="card-header bg-danger bg-gradient text-white py-3">
            <div class="d-flex align-items-center gap-2">
              <div
                class="bg-white bg-opacity-25 rounded-circle p-2 d-flex align-items-center justify-content-center"
                style="width: 40px; height: 40px"
              >
                <i class="bi bi-key-fill fs-5"></i>
              </div>
              <h5 class="mb-0 fw-bold">Alterar Password</h5>
            </div>
          </div>

          <div class="card-body p-4">
            <form @submit.prevent="onChangePassword">
              <div class="mb-3">
                <label class="form-label small fw-bold text-secondary"
                  >PASSWORD ATUAL</label
                >
                <div class="input-group">
                  <span
                    class="input-group-text bg-white border-end-0 text-danger"
                    ><i class="bi bi-unlock-fill"></i
                  ></span>
                  <input
                    v-model="passwordForm.currentPassword"
                    type="password"
                    class="form-control border-start-0 ps-0"
                    required
                  />
                </div>
              </div>

              <hr class="border-secondary opacity-10 my-4" />

              <div class="mb-3">
                <label class="form-label small fw-bold text-secondary"
                  >NOVA PASSWORD</label
                >
                <div class="input-group">
                  <span
                    class="input-group-text bg-white border-end-0 text-danger"
                    ><i class="bi bi-lock-fill"></i
                  ></span>
                  <input
                    v-model="passwordForm.newPassword"
                    type="password"
                    class="form-control border-start-0 ps-0"
                    required
                    minlength="4"
                  />
                </div>
                <div class="form-text text-muted small ms-1">
                  Mínimo de 4 caracteres.
                </div>
              </div>

              <div class="mb-4">
                <label class="form-label small fw-bold text-secondary"
                  >CONFIRMAR NOVA PASSWORD</label
                >
                <div class="input-group has-validation">
                  <span
                    class="input-group-text bg-white border-end-0 text-danger"
                    ><i class="bi bi-check-circle-fill"></i
                  ></span>
                  <input
                    v-model="passwordForm.confirmationPassword"
                    type="password"
                    class="form-control border-start-0 ps-0"
                    :class="{ 'is-invalid': passwordMismatch }"
                    required
                  />
                  <div v-if="passwordMismatch" class="invalid-feedback ms-5">
                    As passwords não coincidem.
                  </div>
                </div>
              </div>

              <div class="d-grid mt-auto">
                <button
                  type="submit"
                  class="btn btn-outline-danger btn-lg rounded-pill"
                  :disabled="loading || passwordMismatch"
                >
                  <span
                    v-if="loading"
                    class="spinner-border spinner-border-sm me-2"
                  ></span>
                  <span v-else
                    ><i class="bi bi-shield-lock me-1"></i> Mudar Password</span
                  >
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

// Sincronizar dados do utilizador com o formulário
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
    messages.value.push({
      type: "success",
      text: "Dados pessoais atualizados com sucesso!",
    });
  } catch (error) {
    messages.value.push({
      type: "danger",
      text: "Erro ao atualizar perfil. Verifique os dados.",
    });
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
    messages.value.push({
      type: "success",
      text: "Password alterada com segurança.",
    });

    // Reset do form de password
    passwordForm.currentPassword = "";
    passwordForm.newPassword = "";
    passwordForm.confirmationPassword = "";
  } catch (error) {
    // Tenta obter mensagem específica do backend, senão usa genérica
    const errorText = error.data
      ? error.data
      : "A password atual está incorreta.";
    messages.value.push({ type: "danger", text: errorText });
  } finally {
    loading.value = false;
  }
}
</script>

<style scoped>
/* Reutilização do Design System */
.input-group-text {
  background-color: transparent;
}
.form-control:focus {
  box-shadow: none;
  border-color: #dee2e6;
}
.input-group:focus-within {
  box-shadow: 0 0 0 0.25rem rgba(13, 110, 253, 0.25);
  border-radius: 0.375rem;
}
.input-group:focus-within .form-control,
.input-group:focus-within .input-group-text {
  border-color: #86b7fe;
}

/* Variação para Inputs de Perigo (Password) */
.card-header.bg-danger + .card-body .input-group:focus-within {
  box-shadow: 0 0 0 0.25rem rgba(220, 53, 69, 0.25);
}
.card-header.bg-danger + .card-body .input-group:focus-within .form-control,
.card-header.bg-danger
  + .card-body
  .input-group:focus-within
  .input-group-text {
  border-color: #f8d7da;
}

/* Transições */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
