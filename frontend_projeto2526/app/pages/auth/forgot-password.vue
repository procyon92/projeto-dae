<template>
  <div class="min-vh-100 d-flex align-items-center justify-content-center">
    <div class="container">
      <div class="row justify-content-center">
        <div class="col-md-5 col-lg-4">
          
          <div class="card border-0 shadow-lg rounded-4 overflow-hidden">
            
            <div class="card-header bg-primary bg-gradient text-white text-center py-4">
              <div class="mb-2">
                <i class="bi bi-shield-lock-fill fs-1"></i>
              </div>
              <h4 class="mb-0 fw-bold">Recuperar Conta</h4>
              <small class="text-white-50">Vamos definir uma nova password</small>
            </div>

            <div class="card-body p-4 p-md-5">
              
              <p class="text-center text-muted small mb-4">
                Introduza o seu email associado à conta. Enviaremos um link seguro para a redefinição.
              </p>

              <form @submit.prevent="handleForgot">
                
                <div class="mb-4">
                  <label for="email" class="form-label small text-muted fw-bold">EMAIL</label>
                  <div class="input-group">
                    <span class="input-group-text bg-white border-end-0 text-primary">
                      <i class="bi bi-envelope-at-fill"></i>
                    </span>
                    <input
                      v-model="email"
                      @input="clearMessages"
                      type="email"
                      class="form-control border-start-0 ps-0"
                      id="email"
                      placeholder="email@academics.pt"
                      required
                      autofocus
                    />
                  </div>
                </div>

                <transition name="fade" mode="out-in">
                  <div 
                    v-if="successMessage" 
                    class="alert alert-success d-flex align-items-center small py-2 mb-0" 
                    role="alert"
                    key="success"
                  >
                    <i class="bi bi-check-circle-fill me-2 fs-5"></i>
                    <div>{{ successMessage }}</div>
                  </div>

                  <div 
                    v-else-if="errorMessage" 
                    class="alert alert-danger d-flex align-items-center small py-2 mb-0" 
                    role="alert"
                    key="error"
                  >
                    <i class="bi bi-exclamation-triangle-fill me-2 fs-5"></i>
                    <div>{{ errorMessage }}</div>
                  </div>

                  <div v-else key="empty"></div>
                </transition>

                <div class="d-grid gap-2 mt-4">
                  <button 
                    type="submit" 
                    class="btn btn-primary btn-lg rounded-pill shadow-sm" 
                    :disabled="loading"
                  >
                    <span v-if="loading" class="spinner-border spinner-border-sm me-2"></span>
                    <span v-else class="fw-bold">ENVIAR LINK <i class="bi bi-send-fill ms-1"></i></span>
                  </button>
                </div>
              </form>
            </div>

            <div class="card-footer bg-white border-0 text-center py-3">
              <nuxt-link to="/auth/login" class="small text-decoration-none text-muted hover-link">
                <i class="bi bi-arrow-left me-1"></i> Voltar ao Login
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

const authStore = useAuthStore();
const email = ref("");
const loading = ref(false);
const errorMessage = ref("");
const successMessage = ref("");

// 3. CORREÇÃO: Injeção do fundo cinzento no <body>
useHead({ 
  title: 'Recuperar Password - Plataforma Científica',
  bodyAttrs: {
    class: 'bg-light'
  }
});

function clearMessages() {
  errorMessage.value = "";
  successMessage.value = "";
}

async function handleForgot() {
  loading.value = true;
  clearMessages();

  try {
    await authStore.forgotPassword(email.value);
    
    successMessage.value = "Se o email existir, verifique a sua caixa de entrada.";
    email.value = ""; 
    
  } catch (error) {
    console.error("Erro forgot-password:", error);
    errorMessage.value = "Não foi possível processar o pedido. Tente mais tarde.";
  } finally {
    loading.value = false;
  }
}
</script>

<style scoped>
/* Estilos mantidos */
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