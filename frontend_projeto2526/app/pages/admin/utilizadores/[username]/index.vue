<template>
  <div class="container mt-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <div>
        <h2 class="mb-0">
          <i class="bi bi-person-badge me-2"></i>Ficha de Utilizador
        </h2>
        <span class="text-muted">Gestão de conta e histórico</span>
      </div>
      <nuxt-link to="/admin/utilizadores" class="btn btn-outline-secondary btn-sm">
        <i class="bi bi-arrow-left"></i> Voltar à Lista
      </nuxt-link>
    </div>

    <div v-if="pending" class="text-center py-5">
      <div class="spinner-border text-primary" role="status"></div>
    </div>

    <div v-else-if="error || !user" class="alert alert-danger">
      Utilizador não encontrado.
    </div>

    <div v-else class="row">
      <div class="col-md-4 mb-4">
        <div class="card shadow-sm border-0 h-100">
          <div class="card-body text-center pt-5">
            <div class="mb-3">
              <i class="bi bi-person-circle display-1 text-secondary"></i>
            </div>
            <h4 class="card-title">{{ user.name }}</h4>
            <p class="text-muted mb-1">@{{ user.username }}</p>
            
            <div class="mb-3">
              <span :class="getRoleBadgeClass(user.role)" class="fs-6 px-3 py-1">
                {{ user.role }}
              </span>
            </div>

            <div class="mb-4">
               <span v-if="user.active" class="text-success fw-bold">
                 <i class="bi bi-check-circle-fill me-1"></i>Conta Ativa
               </span>
               <span v-else class="text-danger fw-bold">
                 <i class="bi bi-ban me-1"></i>Conta Suspensa
               </span>
            </div>

            <div class="d-grid gap-2">
              <nuxt-link 
                :to="`/admin/utilizadores/${user.username}/editar`" 
                class="btn btn-primary"
              >
                <i class="bi bi-pencil-square me-2"></i>Editar Dados
              </nuxt-link>
              
              <button @click="toggleStatus" class="btn btn-outline-secondary btn-sm">
                {{ user.active ? 'Suspender' : 'Reativar' }}
              </button>
            </div>
          </div>
          <ul class="list-group list-group-flush">
            <li class="list-group-item d-flex justify-content-between">
              <span class="text-muted">Email</span>
              <span class="fw-bold text-break">{{ user.email }}</span>
            </li>
            <li class="list-group-item d-flex justify-content-between">
              <span class="text-muted">Publicações</span>
              <span>0 (TBD)</span>
            </li>
          </ul>
        </div>
      </div>

      <div class="col-md-8">
        <div class="card shadow-sm border-0">
          <div class="card-header bg-white py-3">
            <h5 class="mb-0"><i class="bi bi-clock-history me-2"></i>Histórico de Atividade</h5>
          </div>
          <div class="card-body p-0">
            <table class="table table-hover mb-0">
              <thead class="table-light">
                <tr>
                  <th>Data</th>
                  <th>Ação</th>
                  <th>Detalhes</th>
                </tr>
              </thead>
              <tbody>
                <tr>
                  <td class="text-muted small">2025-10-26 10:00</td>
                  <td><span class="badge bg-light text-dark border">LOGIN</span></td>
                  <td>Iniciou sessão no sistema.</td>
                </tr>
                <tr>
                  <td class="text-muted small">2025-10-25 15:30</td>
                  <td><span class="badge bg-light text-dark border">UPDATE</span></td>
                  <td>Atualizou o perfil.</td>
                </tr>
                <tr class="text-center text-muted">
                  <td colspan="3" class="py-4">
                    <small>...implementar paginação do histórico (EP32)...</small>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useAuthStore } from "~/stores/auth-store";
import { useUsersStore } from "~/stores/users-store";

definePageMeta({ middleware: "auth" });

const route = useRoute();
const authStore = useAuthStore();
const usersStore = useUsersStore();
const config = useRuntimeConfig();

const username = route.params.username;

// Fetch Simples apenas para leitura
const { data: user, pending, error, refresh } = await useFetch(`${config.public.apiBase}/utilizadores/${username}`, {
  headers: { Authorization: `Bearer ${authStore.token}` }
});

function getRoleBadgeClass(role) {
  switch (role) {
    case "Administrador": return "badge bg-danger";
    case "Responsavel": return "badge bg-warning text-dark";
    default: return "badge bg-info text-dark";
  }
}

async function toggleStatus() {
  await usersStore.toggleUserStatus(username);
  refresh(); // Recarrega os dados após alteração
}
</script> 