<template>
  <div class="container mt-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h2><i class="bi bi-people-fill me-2"></i>Gestão de Utilizadores</h2>
      
      <nuxt-link to="/admin/utilizadores/criar" class="btn btn-success shadow-sm">
        <i class="bi bi-person-plus-fill me-2"></i>Novo Utilizador
      </nuxt-link>
    </div>

    <div
      v-if="message"
      :class="`alert alert-${messageType} alert-dismissible fade show shadow-sm`"
      role="alert"
    >
      <i
        v-if="messageType === 'success'"
        class="bi bi-check-circle-fill me-2"
      ></i>
      <i v-else class="bi bi-exclamation-triangle-fill me-2"></i>
      {{ message }}
      <button type="button" class="btn-close" @click="message = ''"></button>
    </div>

    <div class="card shadow-sm border-0">
      <div class="card-body p-0">
        <table class="table table-hover align-middle mb-0">
          <thead class="table-light">
            <tr>
              <th class="ps-4">Username</th>
              <th>Nome</th>
              <th>Email</th>
              <th>Papel (Role)</th>
              <th>Estado</th>
              <th class="text-end pe-4">Ações</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="user in usersStore.users" :key="user.username">
              <td class="ps-4 fw-bold">{{ user.username }}</td>
              <td>{{ user.name }}</td>
              <td>{{ user.email }}</td>
              <td>
                <span :class="getRoleBadgeClass(user.role)">
                  {{ user.role }}
                </span>
              </td>
              <td>
                <span v-if="user.active" class="badge rounded-pill bg-success">
                  <i class="bi bi-check-circle me-1"></i>Ativo
                </span>
                <span v-else class="badge rounded-pill bg-danger">
                  <i class="bi bi-ban me-1"></i>Suspenso
                </span>
              </td>
              <td class="text-end pe-4">
                <div class="btn-group btn-group-sm">
                  
                  <nuxt-link
                    :to="`/admin/utilizadores/${user.username}`"
                    class="btn btn-outline-secondary"
                    title="Ver Detalhes / Histórico"
                  >
                    <i class="bi bi-eye"></i>
                  </nuxt-link>

                  <nuxt-link
                    :to="`/admin/utilizadores/${user.username}/editar`"
                    class="btn btn-outline-primary"
                    title="Editar Utilizador"
                  >
                    <i class="bi bi-pencil"></i>
                  </nuxt-link>

                  <button
                    @click="toggleStatus(user)"
                    class="btn"
                    :class="
                      user.active
                        ? 'btn-outline-warning'
                        : 'btn-outline-success'
                    "
                    :title="
                      user.active ? 'Bloquear Acesso' : 'Desbloquear Acesso'
                    "
                  >
                    <i
                      :class="
                        user.active ? 'bi bi-slash-circle' : 'bi bi-check-lg'
                      "
                    ></i>
                  </button>

                  <button
                    @click="deleteUser(user)"
                    class="btn btn-outline-danger"
                    title="Remover (Soft Delete)"
                  >
                    <i class="bi bi-trash"></i>
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>

        <div
          v-if="usersStore.users.length === 0"
          class="text-center py-5 text-muted"
        >
          <div
            v-if="loading"
            class="spinner-border text-primary mb-2"
            role="status"
          ></div>
          <p class="mb-0">
            {{
              loading
                ? "A carregar dados..."
                : "Não existem utilizadores registados."
            }}
          </p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
// Nota: Confirma se o ficheiro se chama 'users-store.js' ou 'users.js' na pasta stores
import { useUsersStore } from "~/stores/users-store";
import { useAuthStore } from "~/stores/auth-store";

definePageMeta({
  middleware: "auth",
});

const usersStore = useUsersStore();
const authStore = useAuthStore();
const router = useRouter();

const message = ref("");
const messageType = ref("info");
const loading = ref(true);

onMounted(async () => {
  if (!authStore.isAdmin) {
    message.value = "Acesso não autorizado.";
    messageType.value = "danger";
    setTimeout(() => router.push("/"), 2000);
    return;
  }

  try {
    // Busca a lista ao Backend (GET /api/utilizadores)
    await usersStore.fetchUsers();
  } catch (e) {
    message.value = "Erro ao comunicar com o servidor.";
    messageType.value = "danger";
  } finally {
    loading.value = false;
  }
});

function getRoleBadgeClass(role) {
  switch (role) {
    case "Administrator":
    case "Administrador":
      return "badge bg-dark";
    case "Responsavel":
      return "badge bg-warning text-dark";
    default:
      return "badge bg-info text-dark";
  }
}

async function toggleStatus(user) {
  try {
    await usersStore.toggleUserStatus(user.username);
    // Nota: Como estamos a usar a store, a UI atualiza-se sozinha reativamente
    // mas podemos dar feedback visual extra:
    message.value = `Estado do utilizador ${user.username} alterado.`;
    messageType.value = "success";
    setTimeout(() => (message.value = ""), 3000);
  } catch (e) {
    message.value = "Erro ao alterar estado.";
    messageType.value = "danger";
  }
}

async function deleteUser(user) {
  if (
    !confirm(
      `Tem a certeza que deseja remover o utilizador "${user.name}"?\nEsta ação não pode ser desfeita.`
    )
  ) {
    return;
  }

  try {
    await usersStore.deleteUser(user.username);
    message.value = `Utilizador ${user.username} removido com sucesso.`;
    messageType.value = "success";
    setTimeout(() => (message.value = ""), 3000);
  } catch (e) {
    message.value = "Erro ao remover utilizador.";
    messageType.value = "danger";
  }
}
</script>