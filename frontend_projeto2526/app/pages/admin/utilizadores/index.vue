<template>
  <div class="container mt-5 mb-5">
    
    <transition name="fade">
      <div
        v-if="message"
        :class="`alert alert-${messageType} alert-dismissible fade show shadow-sm mb-4`"
        role="alert"
      >
        <div class="d-flex align-items-center">
          <i v-if="messageType === 'success'" class="bi bi-check-circle-fill me-2 fs-5"></i>
          <i v-else class="bi bi-exclamation-triangle-fill me-2 fs-5"></i>
          <div><strong>Atenção:</strong> {{ message }}</div>
        </div>
        <button type="button" class="btn-close" @click="message = ''"></button>
      </div>
    </transition>

    <div class="card border-0 shadow-lg rounded-4 overflow-hidden">
      
      <div class="card-header bg-primary bg-gradient text-white py-3">
        <div class="d-flex justify-content-between align-items-center">
          
          <div class="d-flex align-items-center gap-2">
            <div class="bg-white bg-opacity-25 rounded-circle p-2 d-flex align-items-center justify-content-center" style="width: 40px; height: 40px;">
              <i class="bi bi-people-fill fs-5"></i>
            </div>
            <div>
              <h5 class="mb-0 fw-bold">Utilizadores</h5>
              <small class="text-white-50">Gestão de acessos e permissões</small>
            </div>
          </div>

          <nuxt-link to="/admin/utilizadores/criar" class="btn btn-light text-primary fw-bold shadow-sm rounded-pill px-4">
            <i class="bi bi-person-plus-fill me-2"></i>Novo
          </nuxt-link>
        </div>
      </div>

      <div class="card-body p-0">
        
        <div v-if="loading" class="text-center py-5">
          <div class="spinner-border text-primary mb-3" role="status"></div>
          <p class="text-muted">A carregar lista de utilizadores...</p>
        </div>

        <div v-else-if="usersStore.users.length === 0" class="text-center py-5">
          <i class="bi bi-folder-x fs-1 text-muted opacity-50"></i>
          <p class="text-muted mt-2">Não existem utilizadores registados.</p>
        </div>

        <div v-else class="table-responsive">
          <table class="table table-hover align-middle mb-0">
            <thead class="bg-light text-muted small text-uppercase">
              <tr>
                <th class="ps-4" style="width: 50px;">#</th> <th>Identificação</th>
                <th>Contacto</th>
                <th>Papel</th>
                <th>Estado</th>
                <th class="text-end pe-4">Ações</th>
              </tr>
            </thead>
            <tbody class="border-top-0">
              <tr v-for="user in usersStore.users" :key="user.username">
                
                <td class="ps-4">
                  <div class="avatar-circle bg-primary bg-opacity-10 text-primary fw-bold d-flex align-items-center justify-content-center rounded-circle">
                    {{ user.name.charAt(0).toUpperCase() }}
                  </div>
                </td>

                <td>
                  <div class="fw-bold text-dark">{{ user.name }}</div>
                  <small class="text-muted">@{{ user.username }}</small>
                </td>

                <td class="text-muted">
                  <i class="bi bi-envelope me-1 small"></i>{{ user.email }}
                </td>

                <td>
                  <span :class="getRoleBadgeClass(user.role)">
                    {{ user.role }}
                  </span>
                </td>

                <td>
                  <div v-if="user.active" class="d-flex align-items-center text-success small fw-bold">
                    <i class="bi bi-check-circle-fill me-1"></i> Ativo
                  </div>
                  <div v-else class="d-flex align-items-center text-danger small fw-bold">
                    <i class="bi bi-ban me-1"></i> Suspenso
                  </div>
                </td>

                <td class="text-end pe-4">
                  <div class="btn-group">
                    <nuxt-link
                      :to="`/admin/utilizadores/${user.username}`"
                      class="btn btn-sm btn-outline-secondary border-0"
                      title="Detalhes"
                    >
                      <i class="bi bi-eye"></i>
                    </nuxt-link>

                    <nuxt-link
                      :to="`/admin/utilizadores/${user.username}/editar`"
                      class="btn btn-sm btn-outline-primary border-0"
                      title="Editar"
                    >
                      <i class="bi bi-pencil-square"></i>
                    </nuxt-link>

                    <button
                      @click="toggleStatus(user)"
                      class="btn btn-sm border-0"
                      :class="user.active ? 'btn-outline-warning' : 'btn-outline-success'"
                      :title="user.active ? 'Suspender' : 'Ativar'"
                    >
                      <i :class="user.active ? 'bi bi-pause-circle' : 'bi bi-play-circle'"></i>
                    </button>
                    
                    <button
                      @click="deleteUser(user)"
                      class="btn btn-sm btn-outline-danger border-0"
                      title="Remover"
                    >
                      <i class="bi bi-trash"></i>
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
      
      <div class="card-footer bg-light border-top text-end py-2">
        <small class="text-muted">Total: <strong>{{ usersStore.users.length }}</strong> utilizadores</small>
      </div>

    </div>
  </div>
</template>

<script setup>
import { useUsersStore } from "~/stores/users-store";
import { useAuthStore } from "~/stores/auth-store";

// Middleware para proteger a rota
definePageMeta({
  middleware: "auth",
  // Opcional: Se tiveres layout 'admin', usa: layout: 'admin'
});

useHead({ title: 'Gestão de Utilizadores' });

const usersStore = useUsersStore();
const authStore = useAuthStore();
const router = useRouter();

const message = ref("");
const messageType = ref("info");
const loading = ref(true);

onMounted(async () => {
  // Verificação extra de segurança no cliente
  if (!authStore.isAdmin) {
    message.value = "Acesso restrito a Administradores.";
    messageType.value = "danger";
    setTimeout(() => router.push("/"), 2000);
    return;
  }

  try {
    // Nota: O fetchUsers deve vir do teu users-store.js (que chama o JAX-RS)
    await usersStore.fetchUsers();
  } catch (e) {
    console.error(e);
    message.value = "Não foi possível carregar a lista de utilizadores.";
    messageType.value = "danger";
  } finally {
    loading.value = false;
  }
});

// Estilização das Roles
function getRoleBadgeClass(role) {
  // Normalizar para lidar com maiúsculas/minúsculas do Backend
  const r = role ? role.toLowerCase() : '';
  
  if (r.includes('admin')) return "badge rounded-pill bg-primary bg-gradient";
  if (r.includes('respons')) return "badge rounded-pill bg-warning text-dark"; // Responsável
  return "badge rounded-pill bg-secondary"; // Colaborador/Padrão
}

async function toggleStatus(user) {
  try {
    await usersStore.toggleUserStatus(user.username);
    // Feedback visual rápido
    showFeedback(`Estado de ${user.username} atualizado.`, "success");
  } catch (e) {
    showFeedback("Erro ao atualizar estado.", "danger");
  }
}

async function deleteUser(user) {
  if (!confirm(`Atenção: Vai remover o utilizador "${user.name}".\n\nDeseja continuar?`)) {
    return;
  }

  try {
    await usersStore.deleteUser(user.username);
    showFeedback(`Utilizador removido com sucesso.`, "success");
  } catch (e) {
    showFeedback("Erro ao remover utilizador. Verifique se tem publicações associadas.", "danger");
  }
}

// Helper para mostrar mensagens temporárias
function showFeedback(msg, type) {
  message.value = msg;
  messageType.value = type;
  setTimeout(() => (message.value = ""), 4000);
}
</script>

<style scoped>
/* Estilo para o círculo de Avatar (Iniciais) */
.avatar-circle {
  width: 35px;
  height: 35px;
  font-size: 0.9rem;
}

/* Transição de Fade para Alertas */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.5s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>