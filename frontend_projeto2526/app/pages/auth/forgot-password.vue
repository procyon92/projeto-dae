<template>
  <div class="container mt-5">
    <div class="row justify-content-center">
      <div class="col-md-6 col-lg-4">
        <div class="card shadow-sm">
          <div class="card-header bg-primary text-white text-center py-3">
            <h4 class="mb-0"><i class="bi bi-envelope-check"></i> Recuperar Conta</h4>
          </div>

          <div class="card-body p-4">
            <p class="text-muted small mb-4">
              Introduza o seu email. Se a conta existir, enviaremos um link para redefinir a password.
            </p>

            <form @submit.prevent="handleForgot">
              <div class="mb-3">
                <label for="email" class="form-label">Email</label>
                <input
                  v-model="email"
                  @input="clearMessages" 
                  type="email"
                  class="form-control"
                  id="email"
                  placeholder="email@academics.pt"
                  required
                  autofocus
                />
              </div>

              <div v-if="successMessage" class="alert alert-success d-flex align-items-center" role="alert">
                <i class="bi bi-check-circle-fill me-2"></i>
                <div>{{ successMessage }}</div>
              </div>

              <div v-if="errorMessage" class="alert alert-danger d-flex align-items-center" role="alert">
                <i class="bi bi-exclamation-triangle-fill me-2"></i>
                <div>{{ errorMessage }}</div>
              </div>

              <div class="d-grid gap-2">
                <button type="submit" class="btn btn-primary" :disabled="loading">
                  <span v-if="loading" class="spinner-border spinner-border-sm me-2"></span>
                  {{ loading ? "A enviar..." : "Enviar Link de Recuperação" }}
                </button>
              </div>
            </form>
          </div>

          <div class="card-footer text-center py-3 text-muted">
            <nuxt-link to="/auth/login" class="small text-decoration-none">
              <i class="bi bi-arrow-left"></i> Voltar ao Login
            </nuxt-link>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
// Imports explícitos para garantir que funcionam
import { ref } from 'vue'; 
import { useAuthStore } from "~/stores/auth-store";

const authStore = useAuthStore();
const email = ref("");
const loading = ref(false);
const errorMessage = ref("");
const successMessage = ref("");

// Função para limpar mensagens quando o utilizador tenta corrigir o email
function clearMessages() {
  errorMessage.value = "";
  successMessage.value = "";
}

async function handleForgot() {
  // Reset de estado
  loading.value = true;
  clearMessages();

  try {
    await authStore.forgotPassword(email.value);
    
    successMessage.value = "Se o email estiver registado, receberá instruções em breve.";
    email.value = ""; // Limpa o campo para evitar duplo envio acidental
    
  } catch (error) {
    console.error("Erro forgot-password:", error);
    errorMessage.value = "Ocorreu um erro ao processar o pedido. Tente novamente.";
  } finally {
    loading.value = false;
  }
}
</script>