<template>
  <div class="container mt-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h2>
        <i class="bi bi-pencil-square me-2"></i>Editar Utilizador
        <span v-if="user" class="text-muted fs-5">({{ user.username }})</span>
      </h2>
      <nuxt-link to="/admin/utilizadores" class="btn btn-outline-secondary btn-sm">
        <i class="bi bi-arrow-left"></i> Voltar à Lista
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

    <div v-if="pending" class="text-center py-5">
      <div class="spinner-border text-primary" role="status"></div>
      <p class="mt-2">A carregar dados do utilizador...</p>
    </div>

    <div v-else-if="error || !user" class="alert alert-danger">
      <i class="bi bi-exclamation-triangle me-2"></i>
      Utilizador não encontrado ou erro ao carregar dados.
    </div>

    <div v-else class="card shadow-sm">
      <div class="card-header bg-primary text-white fw-bold">
        <i class="bi bi-person-lines-fill me-2"></i>Dados da Conta
      </div>
      <div class="card-body">
        <form @submit.prevent="onUpdateUser">
          
          <div class="mb-3">
            <label class="form-label text-muted small">Username</label>
            <div class="input-group">
              <span class="input-group-text bg-light">
                <i class="bi bi-person"></i>
              </span>
              <input
                type="text"
                class="form-control bg-light"
                :value="user.username"
                disabled
                readonly
              />
            </div>
            <div class="form-text">O username não pode ser alterado.</div>
          </div>

          <div class="mb-3">
            <label class="form-label text-muted small">Função Atual</label>
            <input
              type="text"
              class="form-control bg-light"
              :value="user.role"
              disabled
              readonly
            />
          </div>

          <div class="mb-3">
            <label class="form-label">Nome Completo</label>
            <input
              v-model="form.name"
              type="text"
              class="form-control"
              required
              placeholder="Ex: Ana Silva"
            />
          </div>

          <div class="mb-3">
            <label class="form-label">Email</label>
            <input
              v-model="form.email"
              type="email"
              class="form-control"
              required
              placeholder="Ex: ana@ipleiria.pt"
            />
          </div>

          <div class="d-flex justify-content-end gap-2">
            <nuxt-link to="/admin/utilizadores" class="btn btn-light border">
              Cancelar
            </nuxt-link>
            
            <button
              type="submit"
              class="btn btn-primary"
              :disabled="saving"
            >
              <span
                v-if="saving"
                class="spinner-border spinner-border-sm me-2"
              ></span>
              Guardar Alterações
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useAuthStore } from "~/stores/auth-store";
import { useUsersStore } from "~/stores/users-store"; // Usamos a store dedicada a gestão

// 1. SEGURANÇA
definePageMeta({
  middleware: "auth", // E idealmente, verificar se é admin dentro do middleware
});

const route = useRoute();
const router = useRouter();
const authStore = useAuthStore();
const usersStore = useUsersStore();
const config = useRuntimeConfig();

// Validar se é Admin (Segurança Extra de Frontend)
if (!authStore.isAdmin) {
  router.push("/");
}

// 2. DADOS
// Captura o parametro da rota. Se a pasta for [username], usa route.params.username
// Se a pasta for [utilizadores], usa route.params.utilizadores
const usernameParam = route.params.username || route.params.utilizadores; 

const messages = ref([]);
const saving = ref(false);
const form = reactive({
  name: "",
  email: "",
});

// 3. FETCH DATA (Carregar dados iniciais)
// Usamos useFetch para obter os dados ao entrar na página
const { data: user, pending, error } = await useFetch(`${config.public.apiBase}/utilizadores/${usernameParam}`, {
  headers: {
    Authorization: `Bearer ${authStore.token}`,
  },
  key: `user-${usernameParam}` // Cache key única
});

// Preencher o formulário quando os dados chegam
watch(user, (newUser) => {
  if (newUser) {
    form.name = newUser.name;
    form.email = newUser.email;
  }
}, { immediate: true });

// 4. AÇÕES

function removeMessage(index) {
  messages.value.splice(index, 1);
}

async function onUpdateUser() {
  saving.value = true;
  messages.value = [];

  try {
    // Usamos a Store para centralizar a lógica de update
    await usersStore.updateUser({
      username: usernameParam,
      name: form.name,
      email: form.email,
      // Role não é enviada aqui porque o endpoint de update perfil (EP02/EP09)
      // no backend UserBean.updateUser só aceita nome e email.
    });

    messages.value.push({
      type: "success",
      text: `O utilizador ${usernameParam} foi atualizado com sucesso.`,
    });
    
    // Opcional: Voltar para a lista após sucesso
    // setTimeout(() => router.push('/admin/utilizadores'), 1500);

  } catch (e) {
    console.error(e);
    messages.value.push({
      type: "danger",
      text: "Erro ao guardar alterações. Verifique os dados.",
    });
  } finally {
    saving.value = false;
  }
}
</script>