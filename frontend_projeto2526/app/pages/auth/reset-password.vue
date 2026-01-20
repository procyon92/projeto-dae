<template>
  <div class="min-vh-100 d-flex align-items-center justify-content-center">
    <div class="container">
      <div class="row justify-content-center">
        <div class="col-md-5 col-lg-4">
          <div class="card border-0 shadow-lg rounded-4 overflow-hidden">
            <div
              class="card-header bg-primary bg-gradient text-white text-center py-4"
            >
              <div class="mb-2">
                <i class="bi bi-key-fill fs-1"></i>
              </div>
              <h4 class="mb-0 fw-bold">Nova Password</h4>
              <small class="text-white-50"
                >Defina as suas novas credenciais</small
              >
            </div>

            <div class="card-body p-4 p-md-5">
              <div
                v-if="!token"
                class="alert alert-warning d-flex align-items-center small"
                role="alert"
              >
                <i class="bi bi-exclamation-circle-fill me-2 fs-4"></i>
                <div>
                  <strong>Link Inválido.</strong><br />
                  O token de recuperação está em falta.
                </div>
              </div>

              <form v-else @submit.prevent="handleReset">
                <div class="mb-3">
                  <label
                    for="newPassword"
                    class="form-label small text-muted fw-bold"
                    >NOVA PASSWORD</label
                  >
                  <div class="input-group">
                    <span
                      class="input-group-text bg-white border-end-0 text-primary"
                    >
                      <i class="bi bi-lock-fill"></i>
                    </span>
                    <input
                      v-model="formData.newPassword"
                      type="password"
                      class="form-control border-start-0 ps-0"
                      id="newPassword"
                      placeholder="Mínimo 4 caracteres"
                      required
                    />
                  </div>
                </div>

                <div class="mb-4">
                  <label
                    for="confirmPassword"
                    class="form-label small text-muted fw-bold"
                    >CONFIRMAR</label
                  >
                  <div class="input-group has-validation">
                    <span
                      class="input-group-text bg-white border-end-0 text-primary"
                    >
                      <i class="bi bi-check-lg"></i>
                    </span>
                    <input
                      v-model="formData.confirmationPassword"
                      type="password"
                      class="form-control border-start-0 ps-0"
                      :class="{ 'is-invalid': passwordMismatch }"
                      id="confirmPassword"
                      placeholder="Repita a password"
                      required
                    />
                    <div v-if="passwordMismatch" class="invalid-feedback ms-5">
                      As passwords não coincidem.
                    </div>
                  </div>
                </div>

                <transition name="fade" mode="out-in">
                  <div
                    v-if="errorMessage"
                    class="alert alert-danger d-flex align-items-center small py-2 mb-0"
                    role="alert"
                    key="error"
                  >
                    <i class="bi bi-exclamation-triangle-fill me-2 fs-5"></i>
                    <div>{{ errorMessage }}</div>
                  </div>

                  <div
                    v-else-if="successMessage"
                    class="alert alert-success text-center small py-3 mb-0"
                    role="alert"
                    key="success"
                  >
                    <div class="mb-2">
                      <i class="bi bi-check-circle-fill fs-3 text-success"></i>
                    </div>
                    <div class="fw-bold mb-2">{{ successMessage }}</div>
                    <small>A redirecionar...</small>
                  </div>

                  <div v-else key="empty"></div>
                </transition>

                <div class="d-grid gap-2 mt-4" v-if="!successMessage">
                  <button
                    type="submit"
                    class="btn btn-primary btn-lg rounded-pill shadow-sm"
                    :disabled="
                      loading || passwordMismatch || !formData.newPassword
                    "
                  >
                    <span
                      v-if="loading"
                      class="spinner-border spinner-border-sm me-2"
                    ></span>
                    <span v-else class="fw-bold">ALTERAR PASSWORD</span>
                  </button>
                </div>
              </form>
            </div>

            <div class="card-footer bg-white border-0 text-center py-3">
              <nuxt-link
                to="/auth/login"
                class="small text-decoration-none text-muted hover-link"
              >
                <i class="bi bi-arrow-left me-1"></i> Cancelar e voltar ao Login
              </nuxt-link>
            </div>
          </div>

          <div class="text-center mt-4 text-muted small">
            &copy; 2025 Centro de Investigação XYZ
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useAuthStore } from "~/stores/auth-store";

// 2. AQUI ESTÁ O SEGREDO: bodyAttrs
// Isto aplica a classe bg-light diretamente à tag <body> do HTML
useHead({
  title: "Redefinir Password",
  bodyAttrs: {
    class: "bg-light",
  },
});

const route = useRoute();
const router = useRouter();
const authStore = useAuthStore();
const token = route.query.token;

const formData = reactive({
  newPassword: "",
  confirmationPassword: "",
});

const loading = ref(false);
const errorMessage = ref("");
const successMessage = ref("");

const passwordMismatch = computed(() => {
  return (
    formData.newPassword &&
    formData.confirmationPassword &&
    formData.newPassword !== formData.confirmationPassword
  );
});

async function handleReset() {
  if (passwordMismatch.value) return;

  loading.value = true;
  errorMessage.value = "";

  try {
    await authStore.resetPassword({
      token: token,
      newPassword: formData.newPassword,
      confirmationPassword: formData.confirmationPassword,
    });

    successMessage.value = "Password atualizada com sucesso!";
    setTimeout(() => {
      router.push("/auth/login");
    }, 3000);
  } catch (error) {
    if (error.response?.status === 400 || error.response?.status === 404) {
      errorMessage.value = "Link expirado ou inválido.";
    } else {
      errorMessage.value = "Erro de servidor.";
    }
  } finally {
    loading.value = false;
  }
}
</script>

<style scoped>
/* Estilos mantidos iguais aos anteriores */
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
.is-invalid:focus {
  box-shadow: none;
}
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
.hover-link:hover {
  text-decoration: underline !important;
  color: var(--bs-primary) !important;
}
</style>
