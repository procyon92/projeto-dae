<template>
  <div class="container mt-5">
    <div class="row justify-content-center">
      <div class="col-md-6 col-lg-4">
        <div class="card shadow-sm">
          <div class="card-header bg-primary text-white text-center py-3">
            <h4 class="mb-0"><i class="bi bi-key"></i> Nova Password</h4>
          </div>

          <div class="card-body p-4">
            
            <div v-if="!token" class="alert alert-danger">
              <i class="bi bi-x-circle-fill me-2"></i>
              Token de recuperação inválido ou em falta.
            </div>

            <form v-else @submit.prevent="handleReset">
              <div class="mb-3">
                <label for="newPassword" class="form-label">Nova Password</label>
                <input
                  v-model="formData.newPassword"
                  type="password"
                  class="form-control"
                  id="newPassword"
                  placeholder="Mínimo 4 caracteres"
                  required
                />
              </div>

              <div class="mb-3">
                <label for="confirmPassword" class="form-label">Confirmar Password</label>
                <input
                  v-model="formData.confirmationPassword"
                  type="password"
                  class="form-control"
                  id="confirmPassword"
                  :class="{'is-invalid': passwordMismatch}"
                  placeholder="Repita a password"
                  required
                />
                <div v-if="passwordMismatch" class="invalid-feedback">
                  As passwords não coincidem.
                </div>
              </div>

              <div v-if="errorMessage" class="alert alert-danger d-flex align-items-center" role="alert">
                <i class="bi bi-exclamation-triangle-fill me-2"></i>
                <div>{{ errorMessage }}</div>
              </div>

              <div v-if="successMessage" class="alert alert-success d-flex align-items-center" role="alert">
                <i class="bi bi-check-circle-fill me-2"></i>
                <div>
                   {{ successMessage }}
                   <div class="mt-2">
                      <nuxt-link to="/auth/login" class="btn btn-sm btn-success text-white">Ir para Login</nuxt-link>
                   </div>
                </div>
              </div>

              <div class="d-grid gap-2" v-if="!successMessage">
                <button type="submit" class="btn btn-primary" :disabled="loading || passwordMismatch || !formData.newPassword">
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
// 1. Importar a Store
import { useAuthStore } from "~/stores/auth-store";

const route = useRoute();
const router = useRouter();
const authStore = useAuthStore(); // 2. Inicializar a Store

// Ler o token do URL (?token=XYZ) vindo do email
const token = route.query.token;

const formData = reactive({
  newPassword: "",
  confirmationPassword: ""
});

const loading = ref(false);
const errorMessage = ref("");
const successMessage = ref("");

// Computed property para validação em tempo real
const passwordMismatch = computed(() => {
  return formData.newPassword && 
         formData.confirmationPassword && 
         formData.newPassword !== formData.confirmationPassword;
});

async function handleReset() {
  if (passwordMismatch.value) return;

  loading.value = true;
  errorMessage.value = "";

  try {
    // 3. Usar a Action da Store em vez de $fetch direto
    // Isto mantém a lógica de comunicação centralizada
    await authStore.resetPassword({
        token: token,
        newPassword: formData.newPassword,
        confirmationPassword: formData.confirmationPassword
    });

    successMessage.value = "Password alterada com sucesso!";
    
    // Redireciona após 3 segundos
    setTimeout(() => {
        router.push('/auth/login');
    }, 3000);

  } catch (error) {
    // Tratamento de erros vindo da Store/Backend
    if (error.response?.status === 400 || error.response?.status === 404) {
      errorMessage.value = "O link expirou ou é inválido. Por favor peça um novo.";
    } else {
      errorMessage.value = "Erro ao comunicar com o servidor.";
    }
  } finally {
    loading.value = false;
  }
}
</script>