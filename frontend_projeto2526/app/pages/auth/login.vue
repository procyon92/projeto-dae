<template>
  <div class="container mt-5">
    <div class="row justify-content-center">
      <div class="col-md-6 col-lg-4">
        <div class="card shadow-sm">
          <div class="card-header bg-primary text-white text-center py-3">
            <h4 class="mb-0"><i class="bi bi-shield-lock"></i> Entrar</h4>
          </div>

          <div class="card-body p-4">
            <form @submit.prevent="handleLogin">
              <div class="mb-3">
                <label for="username" class="form-label">Username</label>
                <input
                  v-model="username"
                  type="text"
                  class="form-control"
                  id="username"
                  placeholder="O seu username"
                  required
                  autofocus
                />
              </div>

              <div class="mb-3">
                <label for="password" class="form-label">Password</label>
                <input
                  v-model="password"
                  type="password"
                  class="form-control"
                  id="password"
                  placeholder="A sua password"
                  required
                />
              </div>

              <div
                v-if="errorMessage"
                class="alert alert-danger d-flex align-items-center"
                role="alert"
              >
                <i class="bi bi-exclamation-triangle-fill me-2"></i>
                <div>{{ errorMessage }}</div>
              </div>

              <div class="d-grid gap-2">
                <button
                  type="submit"
                  class="btn btn-primary"
                  :disabled="loading"
                >
                  <span
                    v-if="loading"
                    class="spinner-border spinner-border-sm me-2"
                    role="status"
                    aria-hidden="true"
                  ></span>
                  {{ loading ? "A autenticar..." : "Entrar" }}
                </button>
              </div>
            </form>
          </div>

          <div class="card-footer text-center py-3 text-muted">
            <div class="d-flex justify-content-between align-items-center px-3">
              <small>Não tem conta? Contacte o Admin.</small>
              <nuxt-link
                to="/auth/forgot-password"
                class="small text-primary text-decoration-none"
              >
                Esqueci-me da password
              </nuxt-link>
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

// Variáveis reativas (funcionam igual em JS)
const username = ref("");
const password = ref("");
const loading = ref(false);
const errorMessage = ref("");

async function handleLogin() {
  // Limpar estados anteriores
  loading.value = true;
  errorMessage.value = "";

  try {
    // 1. Tentar Login via Store (que comunica com Backend JAX-RS)
    await authStore.login(username.value, password.value);

    // 2. Se for Admin, redireciona para o Backoffice, senão para a Homepage
    // Esta lógica melhora a UX baseada no Papel
    await navigateTo(authStore.isAdmin ? "/admin/utilizadores" : "/");
  } catch (error) {
    // 3. Tratamento de Erros conforme Ficha 5/Geral
    console.error("Erro de Login:", error);

    // Verifica se é erro 401 (Credenciais Erradas) ou outro (Servidor em baixo)
    // O optional chaining (?.) funciona nativamente em JS moderno
    if (error.response?.status === 401) {
      errorMessage.value = "Username ou password incorretos.";
    } else if (error.response?.status === 403) {
      errorMessage.value = "A sua conta encontra-se suspensa.";
    } else {
      errorMessage.value =
        "Erro de comunicação com o servidor. Tente mais tarde.";
    }
  } finally {
    loading.value = false;
  }
}
</script>
