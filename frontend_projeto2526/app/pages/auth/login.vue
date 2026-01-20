<template>
  <div class="min-vh-100 d-flex align-items-center justify-content-center">
    <div class="container">
      <div class="row justify-content-center">
        <div class="col-md-5 col-lg-4">
          
          <div class="card border-0 shadow-lg rounded-4 overflow-hidden">
            
            <div class="card-header bg-primary bg-gradient text-white text-center py-4">
              <div class="mb-2">
                <i class="bi bi-layers-half fs-1"></i>
              </div>
              <h4 class="mb-0 fw-bold">Bem-vindo</h4>
              <small class="text-white-50">Plataforma de Gestão Científica</small>
            </div>

            <div class="card-body p-4 p-md-5">
              <h5 class="text-center text-muted mb-4">Iniciar Sessão</h5>

              <form @submit.prevent="handleLogin">
                
                <div class="mb-3">
                  <label for="username" class="form-label small text-muted fw-bold">USERNAME</label>
                  <div class="input-group">
                    <span class="input-group-text bg-white border-end-0 text-primary">
                      <i class="bi bi-person-fill"></i>
                    </span>
                    <input
                      v-model="username"
                      type="text"
                      class="form-control border-start-0 ps-0"
                      id="username"
                      placeholder="ex: admin"
                      required
                      autofocus
                    />
                  </div>
                </div>

                <div class="mb-4">
                  <label for="password" class="form-label small text-muted fw-bold">PASSWORD</label>
                  <div class="input-group">
                    <span class="input-group-text bg-white border-end-0 text-primary">
                      <i class="bi bi-lock-fill"></i>
                    </span>
                    <input
                      v-model="password"
                      type="password"
                      class="form-control border-start-0 ps-0"
                      id="password"
                      placeholder="••••••••"
                      required
                    />
                  </div>
                </div>

                <transition name="fade">
                  <div
                    v-if="errorMessage"
                    class="alert alert-danger d-flex align-items-center small py-2"
                    role="alert"
                  >
                    <i class="bi bi-exclamation-octagon-fill me-2 fs-5"></i>
                    <div>{{ errorMessage }}</div>
                  </div>
                </transition>

                <div class="d-grid gap-2 mt-4">
                  <button
                    type="submit"
                    class="btn btn-primary btn-lg rounded-pill shadow-sm"
                    :disabled="loading"
                  >
                    <span
                      v-if="loading"
                      class="spinner-border spinner-border-sm me-2"
                      role="status"
                      aria-hidden="true"
                    ></span>
                    <span v-else class="fw-bold">ENTRAR <i class="bi bi-arrow-right ms-1"></i></span>
                  </button>
                </div>
              </form>
            </div>

            <div class="card-footer bg-white border-0 text-center py-3">
              <div class="d-flex flex-column gap-2">
                <small class="text-muted">
                  Não tem conta? <span class="text-dark fw-semibold">Contacte o Admin.</span>
                </small>
                <nuxt-link
                  to="/auth/forgot-password"
                  class="small text-decoration-none text-primary hover-link"
                >
                  Esqueci-me da password
                </nuxt-link>
              </div>
            </div>
            
          </div>

        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useAuthStore } from "~/stores/auth-store";

const authStore = useAuthStore();
const router = useRouter();

// 2. AQUI: O segredo para o fundo perfeito
// Injetamos a classe bg-light diretamente na tag <body>
useHead({
  title: 'Login - Plataforma Científica',
  bodyAttrs: {
    class: 'bg-light'
  }
});

// Variáveis reativas
const username = ref("");
const password = ref("");
const loading = ref(false);
const errorMessage = ref("");

async function handleLogin() {
  loading.value = true;
  errorMessage.value = "";

  try {
    await authStore.login(username.value, password.value);
    
    // Redirecionamento baseado no papel
    if (authStore.isAdmin) {
        await navigateTo("/admin/users");
    } else {
        await navigateTo("/");
    }
    
  } catch (error) {
    console.error("Erro no login:", error);
    
    if (error.response?.status === 401) {
      errorMessage.value = "Credenciais inválidas. Verifique o username e a password.";
    } else if (error.response?.status === 403) {
      errorMessage.value = "Conta bloqueada ou sem permissões de acesso.";
    } else {
      errorMessage.value = "Ocorreu um erro de comunicação com o servidor.";
    }
  } finally {
    loading.value = false;
  }
}
</script>

<style scoped>
/* --- ESTILOS ESPECÍFICOS DESTA PÁGINA --- */

.input-group-text {
  background-color: transparent;
}

.form-control:focus {
  box-shadow: none;
  border-color: #dee2e6;
}

/* Quando focamos no input, acendemos a borda do grupo inteiro */
.input-group:focus-within {
  box-shadow: 0 0 0 0.25rem rgba(13, 110, 253, 0.25);
  border-radius: 0.375rem;
}

.input-group:focus-within .form-control,
.input-group:focus-within .input-group-text {
  border-color: #86b7fe;
}

/* Animação suave */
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
}
</style>