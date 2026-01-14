<template>
  <div class="container mt-5">
    <h2>Editar Utilizador</h2>

    <div v-if="!userForm.username" class="text-center">
      <p>A carregar dados...</p>
    </div>

    <form v-else @submit.prevent="update" class="row g-3 mt-2">
      <div class="col-md-6">
        <label for="username" class="form-label">Username</label>
        <input
          v-model="userForm.username"
          type="text"
          class="form-control"
          id="username"
          disabled
        />
        <div class="form-text">O username não pode ser alterado.</div>
      </div>

      <div class="col-md-6">
        <label for="password" class="form-label">Nova Password</label>
        <input
          v-model="userForm.password"
          type="password"
          class="form-control"
          id="password"
          placeholder="Deixar em branco para manter a atual"
        />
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
        <label for="role" class="form-label">Tipo de Utilizador</label>
        <input
          v-model="userForm.role"
          type="text"
          class="form-control"
          id="role"
          disabled
        />
        <div class="form-text">
          Para alterar o papel, contacte o suporte ou recrie o utilizador.
        </div>
      </div>

      <div class="col-12 mt-4">
        <button type="submit" class="btn btn-success me-2">
          <i class="bi bi-check-lg"></i> Guardar Alterações
        </button>
        <nuxt-link to="/admin/users" class="btn btn-secondary">
          Cancelar
        </nuxt-link>

        <button
          type="button"
          class="btn btn-outline-danger ms-auto float-end"
          @click="toggleStatus"
        >
          {{ userForm.active ? "Suspender Utilizador" : "Ativar Utilizador" }}
        </button>
      </div>

      <div
        v-if="message"
        :class="`alert alert-${messageType} mt-3`"
        role="alert"
      >
        {{ message }}
      </div>
    </form>
  </div>
</template>

<script setup lang="ts">
import { useUsersStore } from "~/stores/users-store";
import type { User } from "~/stores/users-store";

const route = useRoute(); // Para ir buscar o parâmetro do URL
const router = useRouter();
const usersStore = useUsersStore();

const message = ref("");
const messageType = ref("info");

// Username vindo do URL /admin/users/joao123
const targetUsername = route.params.username as string;

// Estado inicial vazio
const userForm = reactive<User>({
  username: "",
  name: "",
  email: "",
  role: "",
  active: false,
  password: "", // Começa vazia
});

onMounted(async () => {
  // 1. Tentar buscar da store local
  let user = usersStore.getUserByUsername(targetUsername);

  // 2. Se não existir (ex: entrou direto pelo link), buscar à API
  if (!user) {
    try {
      await usersStore.fetchUsers(); // Ou criar um método fetchOne(username) na store
      user = usersStore.getUserByUsername(targetUsername);
    } catch (e) {
      message.value = "Utilizador não encontrado.";
      messageType.value = "danger";
      return;
    }
  }

  // 3. Preencher o formulário
  if (user) {
    // Copiar valores para não alterar a store diretamente antes de gravar
    Object.assign(userForm, user);
    userForm.password = ""; // Limpar a password por segurança/UX
  } else {
    router.push("/admin/users"); // Redireciona se não encontrar
  }
});

async function update() {
  message.value = "";

  try {
    // Se a password estiver vazia, removemos do objeto ou enviamos null/vazia
    // O Backend (UserBean) já tem lógica para ignorar passwords vazias.

    await usersStore.updateUser(userForm);

    message.value = "Utilizador atualizado com sucesso!";
    messageType.value = "success";

    // Opcional: Voltar à lista após 1.5s
    setTimeout(() => router.push("/admin/users"), 1500);
  } catch (error) {
    message.value = "Erro ao atualizar. Verifique os dados.";
    messageType.value = "danger";
  }
}

async function toggleStatus() {
  try {
    await usersStore.toggleUserStatus(userForm.username);
    userForm.active = !userForm.active; // Atualiza visualmente
    message.value = `Estado alterado para: ${
      userForm.active ? "Ativo" : "Suspenso"
    }`;
    messageType.value = "warning";
  } catch (e) {
    message.value = "Erro ao alterar estado.";
  }
}
</script>
