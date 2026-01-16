<template>
  <div class="container mt-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h2>Gestão de Utilizadores</h2>
      <nuxt-link to="/admin/users/create" class="btn btn-primary">
        <i class="bi bi-person-plus-fill"></i> Novo Utilizador
      </nuxt-link>
    </div>

    <div v-if="message" :class="`alert alert-${messageType}`" role="alert">
      {{ message }}
    </div>

    <div class="card shadow-sm">
      <div class="card-body">
        <table class="table table-hover align-middle">
          <thead class="table-light">
            <tr>
              <th>Username</th>
              <th>Nome</th>
              <th>Email</th>
              <th>Papel (Role)</th>
              <th>Estado</th>
              <th class="text-end">Ações</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="user in usersStore.users" :key="user.username">
              <td>{{ user.username }}</td>
              <td>{{ user.name }}</td>
              <td>{{ user.email }}</td>
              <td>
                <span :class="getRoleBadgeClass(user.role)">
                  {{ user.role }}
                </span>
              </td>
              <td>
                <span v-if="user.active" class="badge bg-success">Ativo</span>
                <span v-else class="badge bg-danger">Suspenso</span>
              </td>
              <td class="text-end">
                <nuxt-link
                  :to="`/admin/users/${user.username}`"
                  class="btn btn-sm btn-outline-secondary me-2"
                >
                  Editar
                </nuxt-link>

                <button
                  @click="toggleStatus(user)"
                  class="btn btn-sm"
                  :class="
                    user.active ? 'btn-outline-danger' : 'btn-outline-success'
                  "
                >
                  {{ user.active ? "Suspender" : "Ativar" }}
                </button>
              </td>
            </tr>
          </tbody>
        </table>

        <div v-if="usersStore.users.length === 0" class="text-center py-3">
          <span class="text-muted">A carregar utilizadores...</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useUsersStore } from "~/stores/users-store";
import { useAuthStore } from "~/stores/auth-store";

const usersStore = useUsersStore();
const authStore = useAuthStore();
const message = ref("");
const messageType = ref("info");

// 1. Carregar dados ao montar a página
onMounted(async () => {
  // Segurança Extra Frontend: Se não for admin, chuta para fora
  if (!authStore.isAdmin) {
    navigateTo("/");
    return;
  }

  try {
    await usersStore.fetchUsers();
  } catch (e) {
    message.value = "Erro ao carregar lista de utilizadores.";
    messageType.value = "danger";
  }
});

// 2. Lógica de UI para Badges
function getRoleBadgeClass(role) {
  switch (role) {
    case "Administrator":
      return "badge bg-dark";
    case "Administrador":
      return "badge bg-dark"; // Caso tenhas traduzido
    case "Colaborador":
      return "badge bg-info text-dark";
    case "Responsavel":
      return "badge bg-warning text-dark";
    default:
      return "badge bg-secondary";
  }
}

// 3. Ação de Suspender/Ativar
async function toggleStatus(user) {
  if (
    !confirm(
      `Tem a certeza que deseja ${
        user.active ? "suspender" : "ativar"
      } o utilizador ${user.username}?`
    )
  ) {
    return;
  }

  try {
    await usersStore.toggleUserStatus(user.username);
    message.value = `Utilizador ${user.username} atualizado com sucesso.`;
    messageType.value = "success";

    // Limpa a mensagem após 3 segundos
    setTimeout(() => (message.value = ""), 3000);
  } catch (e) {
    message.value = "Erro ao alterar estado do utilizador.";
    messageType.value = "danger";
  }
}
</script>
