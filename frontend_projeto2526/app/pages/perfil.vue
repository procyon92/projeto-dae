<template>
  <div class="container mt-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h2><i class="bi bi-person-gear me-2"></i>O Meu Perfil</h2>
      <nuxt-link to="/" class="btn btn-outline-secondary btn-sm">
        <i class="bi bi-arrow-left"></i> Voltar
      </nuxt-link>
    </div>

    <hr />

    <div
      v-for="(msg, index) in messages"
      :key="index"
      :class="`alert alert-${msg.type} alert-dismissible fade show`"
      role="alert"
    >
      {{ msg.text }}
      <button
        type="button"
        class="btn-close"
        @click="removeMessage(index)"
        aria-label="Close"
      ></button>
    </div>

    <div class="row">
      <div class="col-md-6 mb-4">
        <div class="card shadow-sm h-100">
          <div class="card-header bg-primary text-white fw-bold">
            <i class="bi bi-person-vcard me-2"></i>Dados Pessoais
          </div>
          <div class="card-body">
            <form @submit.prevent="onUpdateProfile">
              <div class="mb-3">
                <label class="form-label text-muted small">Username</label>
                <div class="input-group">
                  <span class="input-group-text bg-light"
                    ><i class="bi bi-person"></i
                  ></span>
                  <input
                    type="text"
                    class="form-control bg-light"
                    :value="user?.username"
                    disabled
                    readonly
                  />
                </div>
              </div>

              <div class="mb-3">
                <label class="form-label text-muted small">Função / Role</label>
                <div class="input-group">
                  <span class="input-group-text bg-light"
                    ><i class="bi bi-shield-check"></i
                  ></span>
                  <input
                    type="text"
                    class="form-control bg-light"
                    :value="user?.role"
                    disabled
                    readonly
                  />
                </div>
              </div>

              <div class="mb-3">
                <label class="form-label">Nome Completo</label>
                <input
                  v-model="profileForm.name"
                  type="text"
                  class="form-control"
                  required
                />
              </div>

              <div class="mb-3">
                <label class="form-label">Email</label>
                <input
                  v-model="profileForm.email"
                  type="email"
                  class="form-control"
                  required
                />
              </div>

              <div class="d-grid">
                <button
                  type="submit"
                  class="btn btn-primary"
                  :disabled="loading"
                >
                  <span
                    v-if="loading"
                    class="spinner-border spinner-border-sm me-2"
                  ></span>
                  Atualizar Dados
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>

      <div class="col-md-6 mb-4">
        <div class="card shadow-sm h-100 border-danger">
          <div class="card-header bg-danger text-white fw-bold">
            <i class="bi bi-key me-2"></i>Alterar Password
          </div>
          <div class="card-body">
            <form @submit.prevent="onChangePassword">
              <div class="mb-3">
                <label class="form-label">Password Atual</label>
                <input
                  v-model="passwordForm.currentPassword"
                  type="password"
                  class="form-control"
                  required
                />
              </div>

              <div class="mb-3">
                <label class="form-label">Nova Password</label>
                <input
                  v-model="passwordForm.newPassword"
                  type="password"
                  class="form-control"
                  required
                  minlength="4"
                />
                <div class="form-text text-muted">Mínimo de 4 caracteres.</div>
              </div>

              <div class="mb-3">
                <label class="form-label">Confirmar Nova Password</label>
                <input
                  v-model="passwordForm.confirmationPassword"
                  type="password"
                  class="form-control"
                  :class="{ 'is-invalid': passwordMismatch }"
                  required
                />
                <div v-if="passwordMismatch" class="invalid-feedback">
                  As passwords não coincidem.
                </div>
              </div>

              <div class="d-grid">
                <button
                  type="submit"
                  class="btn btn-danger"
                  :disabled="loading"
                >
                  Mudar Password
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

// --- 1. SEGURANÇA & MIDDLEWARE ---
// A forma correta (Nuxt 3) de proteger a página.
// Substitui o "if (!authStore.isAuthenticated) router.push..."
definePageMeta({
  middleware: "auth",
});

const authStore = useAuthStore();
const { user } = storeToRefs(authStore);

// --- 2. ESTADOS ---
const loading = ref(false);
const messages = ref([]);

// Form do Perfil
const profileForm = reactive({
  name: "",
  email: "",
});

// Form da Password
const passwordForm = reactive({
  currentPassword: "",
  newPassword: "",
  confirmationPassword: "",
});

// --- 3. REATIVIDADE (A CORREÇÃO) ---
// Observamos o 'user' da store. Assim que ele chegar do backend (mesmo após F5),
// atualizamos o formulário local.
watch(
  user,
  (newUser) => {
    if (newUser) {
      profileForm.name = newUser.name || "";
      profileForm.email = newUser.email || "";
    }
  },
  { immediate: true },
); // immediate: corre também na inicialização se os dados já lá estiverem

// Computed para validação visual instantânea
const passwordMismatch = computed(() => {
  return (
    passwordForm.newPassword &&
    passwordForm.confirmationPassword &&
    passwordForm.newPassword !== passwordForm.confirmationPassword
  );
});

// --- 4. AÇÕES ---

function removeMessage(index) {
  messages.value.splice(index, 1);
}

async function onUpdateProfile() {
  loading.value = true;
  messages.value = [];

  try {
    await authStore.updateProfile({
      username: user.value.username, // DTO normalmente exige username para identificar
      name: profileForm.name,
      email: profileForm.email,
    });
    messages.value.push({
      type: "success",
      text: "Perfil atualizado com sucesso!",
    });
  } catch (error) {
    console.error(error);
    messages.value.push({
      type: "danger",
      text: "Erro ao atualizar perfil. Tente novamente.",
    });
  } finally {
    loading.value = false;
  }
}

async function onChangePassword() {
  messages.value = [];

  // Validação Frontend (Ficha 6)
  if (passwordForm.newPassword !== passwordForm.confirmationPassword) {
    messages.value.push({
      type: "danger",
      text: "A nova password e a confirmação não coincidem.",
    });
    return;
  }

  loading.value = true;
  try {
    await authStore.changePassword({
      currentPassword: passwordForm.currentPassword,
      newPassword: passwordForm.newPassword,
      confirmationPassword: passwordForm.confirmationPassword,
    });

    messages.value.push({
      type: "success",
      text: "Password alterada com sucesso!",
    });

    // Limpar formulário de segurança
    passwordForm.currentPassword = "";
    passwordForm.newPassword = "";
    passwordForm.confirmationPassword = "";
  } catch (error) {
    // Tenta ler a mensagem de erro do backend se existir
    const errorMsg = error.data
      ? error.data
      : "Verifique se a password antiga está correta.";
    messages.value.push({ type: "danger", text: `Erro: ${errorMsg}` });
  } finally {
    loading.value = false;
  }
}
</script>

<style scoped>
/* Pequenos ajustes visuais */
.card {
  border: none;
}
.card-header {
  border-bottom: 0;
}
</style>
