<template>
  <div class="container mt-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h2><i class="bi bi-person-gear me-2"></i>Editar Utilizador</h2>
      <nuxt-link to="/admin/users" class="btn btn-outline-secondary btn-sm">
        <i class="bi bi-arrow-left"></i> Voltar à Lista
      </nuxt-link>
    </div>

    <div v-if="loading" class="text-center py-5">
      <div class="spinner-border text-primary" role="status"></div>
      <p class="mt-2 text-muted">A carregar dados do utilizador...</p>
    </div>

    <form
      v-else
      @submit.prevent="update"
      class="row g-3 card shadow-sm p-4 border-0"
    >
      <div
        v-if="message"
        :class="`alert alert-${messageType} alert-dismissible fade show`"
      >
        {{ message }}
        <button type="button" class="btn-close" @click="message = ''"></button>
      </div>

      <div class="col-md-6">
        <label for="username" class="form-label text-muted small"
          >Username</label
        >
        <div class="input-group">
          <span class="input-group-text bg-light"
            ><i class="bi bi-person-badge"></i
          ></span>
          <input
            v-model="userForm.username"
            type="text"
            class="form-control bg-light"
            id="username"
            disabled
            readonly
          />
        </div>
        <div class="form-text">
          O username identifica o registo e não pode ser alterado.
        </div>
      </div>

      <div class="col-md-6">
        <label for="password" class="form-label">Definir Nova Password</label>
        <div class="input-group">
          <span class="input-group-text"><i class="bi bi-key"></i></span>
          <input
            v-model="userForm.password"
            type="password"
            class="form-control"
            id="password"
            placeholder="Preencher apenas para alterar"
          />
        </div>
      </div>

      <div class="col-12">
        <label for="name" class="form-label">Nome Completo *</label>
        <input
          v-model="userForm.name"
          type="text"
          class="form-control"
          id="name"
          required
        />
      </div>

      <div class="col-12">
        <label for="email" class="form-label">Email *</label>
        <input
          v-model="userForm.email"
          type="email"
          class="form-control"
          id="email"
          required
        />
      </div>

      <div class="col-md-4">
        <label for="role" class="form-label text-muted small"
          >Função / Role</label
        >
        <input
          v-model="userForm.role"
          type="text"
          class="form-control bg-light"
          id="role"
          disabled
        />
        <div class="form-text">
          <i class="bi bi-info-circle me-1"></i>Para alterar a função, remova e
          crie um novo utilizador.
        </div>
      </div>

      <div class="col-12 mt-4 d-flex align-items-center">
        <button type="submit" class="btn btn-primary me-2 px-4">
          <i class="bi bi-save me-2"></i>Guardar
        </button>

        <nuxt-link to="/admin/users" class="btn btn-light border">
          Cancelar
        </nuxt-link>

        <button
          type="button"
          class="btn ms-auto"
          :class="
            userForm.active ? 'btn-outline-danger' : 'btn-outline-success'
          "
          @click="toggleStatus"
        >
          <i
            :class="
              userForm.active
                ? 'bi bi-slash-circle me-2'
                : 'bi bi-check-lg me-2'
            "
          ></i>
          {{ userForm.active ? "Suspender Acesso" : "Reativar Acesso" }}
        </button>
      </div>
    </form>
  </div>
</template>

<script setup>
import { useUsersStore } from "~/stores/users-store";
import { useAuthStore } from "~/stores/auth-store";

// 1. SEGURANÇA OBRIGATÓRIA
definePageMeta({
  middleware: "auth",
});

const route = useRoute();
const router = useRouter();
const usersStore = useUsersStore();
const authStore = useAuthStore();

const message = ref("");
const messageType = ref("info");
const loading = ref(true);

// Username vindo do URL (/admin/users/joao123)
const targetUsername = route.params.username;

// Estado do formulário
const userForm = reactive({
  username: "",
  name: "",
  email: "",
  role: "",
  active: false,
  password: "", // Enviar vazio significa "não alterar" no backend
});

onMounted(async () => {
  // Segurança Extra: Apenas Admins podem estar aqui
  if (!authStore.isAdmin) {
    router.push("/");
    return;
  }

  // Lógica de Recuperação de Dados (Resistente a F5)
  let user = usersStore.getUserByUsername(targetUsername);

  if (!user) {
    try {
      // Se não temos o user na store (ex: refresh da página), buscamos a lista
      await usersStore.fetchUsers();
      user = usersStore.getUserByUsername(targetUsername);
    } catch (e) {
      message.value = "Erro de comunicação com o servidor.";
      messageType.value = "danger";
    }
  }

  // Preencher Form ou Sair se não existir
  if (user) {
    userForm.username = user.username;
    userForm.name = user.name;
    userForm.email = user.email;
    userForm.role = user.role;
    userForm.active = user.active;
    userForm.password = ""; // Limpa password
    loading.value = false;
  } else {
    message.value = "Utilizador não encontrado.";
    messageType.value = "warning";
    setTimeout(() => router.push("/admin/users"), 2000);
  }
});

async function update() {
  message.value = "";

  try {
    await usersStore.updateUser(userForm);
    message.value = "Dados atualizados com sucesso!";
    messageType.value = "success";
    // Opcional: Voltar à lista automaticamente
    // setTimeout(() => router.push("/admin/users"), 1500);
  } catch (error) {
    message.value = "Erro ao atualizar. Verifique os dados.";
    messageType.value = "danger";
  }
}

async function toggleStatus() {
  try {
    await usersStore.toggleUserStatus(userForm.username);

    // Atualização imediata da UI
    userForm.active = !userForm.active;

    message.value = `O utilizador encontra-se agora ${userForm.active ? "Ativo" : "Suspenso"}.`;
    messageType.value = userForm.active ? "success" : "warning";
  } catch (e) {
    message.value = "Erro ao alterar estado.";
    messageType.value = "danger";
  }
}
</script>
