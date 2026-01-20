<template>
  <div class="container mt-5 mb-5">
    
    <div class="d-flex justify-content-between align-items-center mb-4">
      <div>
        <h3 class="fw-bold text-dark mb-0">
          <i class="bi bi-person-lines-fill text-primary me-2"></i>Perfil do Utilizador
        </h3>
        <span class="text-muted small">Visualização detalhada e gestão de conta</span>
      </div>
      <nuxt-link to="/admin/utilizadores" class="btn btn-outline-secondary rounded-pill px-4 shadow-sm">
        <i class="bi bi-arrow-left me-1"></i> Voltar à Lista
      </nuxt-link>
    </div>

    <div v-if="pending" class="text-center py-5">
      <div class="spinner-border text-primary" style="width: 3rem; height: 3rem;" role="status"></div>
      <p class="text-muted mt-3">A carregar perfil...</p>
    </div>

    <div v-else-if="error || !user" class="alert alert-danger shadow-sm rounded-4 border-0 p-4">
      <div class="d-flex align-items-center">
        <i class="bi bi-exclamation-octagon-fill fs-1 me-3"></i>
        <div>
          <h5 class="alert-heading fw-bold">Utilizador não encontrado</h5>
          <p class="mb-0">Não foi possível carregar os dados para o username <strong>{{ username }}</strong>. Verifique se o utilizador existe.</p>
        </div>
      </div>
      <div class="mt-3">
        <nuxt-link to="/admin/utilizadores" class="btn btn-outline-danger">Voltar</nuxt-link>
      </div>
    </div>

    <div v-else class="row g-4">
      
      <div class="col-lg-4">
        <div class="card border-0 shadow-lg rounded-4 overflow-hidden h-100">
          
          <div class="bg-primary bg-gradient p-4 text-center" style="height: 120px;"></div>
          
          <div class="card-body text-center pt-0 position-relative">
            
            <div class="position-absolute top-0 start-50 translate-middle">
              <div class="bg-white p-1 rounded-circle shadow-sm">
                <div class="bg-light rounded-circle d-flex align-items-center justify-content-center text-primary fw-bold display-4" 
                     style="width: 100px; height: 100px;">
                  {{ getInitials(user.name) }}
                </div>
              </div>
            </div>

            <div class="mt-5 pt-3">
              <h4 class="fw-bold text-dark mb-0">{{ user.name }}</h4>
              <p class="text-muted mb-2">@{{ user.username }}</p>
              
              <span :class="getRoleBadgeClass(user.role)" class="px-3 py-1 mb-3">
                {{ user.role }}
              </span>

              <div class="mt-4 d-flex justify-content-center gap-2 border-bottom pb-4">
                 <div v-if="user.active" class="d-flex align-items-center text-success fw-bold small bg-success bg-opacity-10 px-3 py-2 rounded-pill">
                    <i class="bi bi-check-circle-fill me-2"></i> CONTA ATIVA
                 </div>
                 <div v-else class="d-flex align-items-center text-danger fw-bold small bg-danger bg-opacity-10 px-3 py-2 rounded-pill">
                    <i class="bi bi-ban me-2"></i> CONTA SUSPENSA
                 </div>
              </div>

              <div class="text-start mt-4">
                <p class="small text-uppercase text-muted fw-bold mb-1">Contactos</p>
                <div class="d-flex align-items-center mb-2">
                  <div class="icon-square bg-light text-primary rounded-3 me-3 p-2">
                    <i class="bi bi-envelope-fill"></i>
                  </div>
                  <div class="text-break">{{ user.email }}</div>
                </div>
              </div>

              <div class="d-grid gap-2 mt-5">
                <nuxt-link 
                  :to="`/admin/utilizadores/${user.username}/editar`" 
                  class="btn btn-primary rounded-pill shadow-sm"
                >
                  <i class="bi bi-pencil-square me-2"></i>Editar Dados
                </nuxt-link>
                
                <button 
                  @click="toggleStatus" 
                  class="btn rounded-pill border"
                  :class="user.active ? 'btn-outline-danger' : 'btn-outline-success'"
                  :disabled="actionLoading"
                >
                  <span v-if="actionLoading" class="spinner-border spinner-border-sm me-2"></span>
                  <span v-else>
                    <i :class="user.active ? 'bi bi-pause-circle me-2' : 'bi bi-play-circle me-2'"></i>
                    {{ user.active ? 'Suspender Conta' : 'Reativar Conta' }}
                  </span>
                </button>
              </div>

            </div>
          </div>
        </div>
      </div>

      <div class="col-lg-8">
        
        <div class="row g-3 mb-4">
          <div class="col-md-6">
            <div class="card border-0 shadow-sm rounded-4 p-3 h-100">
              <div class="d-flex align-items-center">
                <div class="bg-primary bg-opacity-10 text-primary p-3 rounded-3 me-3">
                  <i class="bi bi-file-earmark-text-fill fs-4"></i>
                </div>
                <div>
                  <h6 class="text-muted small mb-0">Total Publicações</h6>
                  <h3 class="fw-bold mb-0">0</h3>
                </div>
              </div>
            </div>
          </div>
          <div class="col-md-6">
            <div class="card border-0 shadow-sm rounded-4 p-3 h-100">
              <div class="d-flex align-items-center">
                <div class="bg-info bg-opacity-10 text-info p-3 rounded-3 me-3">
                  <i class="bi bi-calendar-check-fill fs-4"></i>
                </div>
                <div>
                  <h6 class="text-muted small mb-0">Último Acesso</h6>
                  <h5 class="fw-bold mb-0">Nunca</h5>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="card border-0 shadow-lg rounded-4 overflow-hidden">
          <div class="card-header bg-white py-3 border-bottom-0">
            <h5 class="mb-0 fw-bold"><i class="bi bi-clock-history me-2 text-primary"></i>Registo de Atividade</h5>
          </div>
          
          <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
              <thead class="bg-light text-uppercase small text-muted">
                <tr>
                  <th class="ps-4">Data</th>
                  <th>Tipo</th>
                  <th>Descrição</th>
                </tr>
              </thead>
              <tbody class="border-top-0">
                <tr>
                  <td class="ps-4 text-muted small"><i class="bi bi-calendar3 me-2"></i>2025-10-26 10:00</td>
                  <td><span class="badge bg-success bg-opacity-10 text-success border border-success px-2">LOGIN</span></td>
                  <td>Iniciou sessão no sistema (IP: 192.168.1.1)</td>
                </tr>
                <tr>
                  <td class="ps-4 text-muted small"><i class="bi bi-calendar3 me-2"></i>2025-10-25 15:30</td>
                  <td><span class="badge bg-warning bg-opacity-10 text-warning border border-warning px-2">UPDATE</span></td>
                  <td>Alterou os dados do perfil pessoal.</td>
                </tr>
                <tr>
                  <td class="ps-4 text-muted small"><i class="bi bi-calendar3 me-2"></i>2025-10-20 09:15</td>
                  <td><span class="badge bg-primary bg-opacity-10 text-primary border border-primary px-2">CREATE</span></td>
                  <td>Conta criada pelo Administrador.</td>
                </tr>
              </tbody>
            </table>
          </div>
          <div class="card-footer bg-light text-center py-3">
             <small class="text-muted fst-italic">
                <i class="bi bi-info-circle me-1"></i> A visualização completa do histórico será implementada na fase 2.
             </small>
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
useHead({ title: 'Detalhes do Utilizador' });

const route = useRoute();
const authStore = useAuthStore();
const usersStore = useUsersStore();
const config = useRuntimeConfig();

const username = route.params.username;
const actionLoading = ref(false);

// Fetch dos dados (Client-side fetch para garantir token)
// Nota: Usamos lazy:true para não bloquear a navegação
const { data: user, pending, error, refresh } = await useFetch(`${config.public.apiBase}/utilizadores/${username}`, {
  headers: { Authorization: `Bearer ${authStore.token}` },
  key: username, // Garante refresh se o username mudar
  lazy: true
});

// Helper para obter iniciais (Ex: "João Silva" -> "JS")
function getInitials(name) {
  if (!name) return "?";
  const parts = name.split(" ");
  if (parts.length === 1) return parts[0].charAt(0).toUpperCase();
  return (parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
}

function getRoleBadgeClass(role) {
  const r = role ? role.toLowerCase() : '';
  if (r.includes('admin')) return "badge rounded-pill bg-primary";
  if (r.includes('respons')) return "badge rounded-pill bg-warning text-dark";
  return "badge rounded-pill bg-secondary";
}

async function toggleStatus() {
  actionLoading.value = true;
  try {
    await usersStore.toggleUserStatus(username);
    refresh(); // Atualiza a UI com os novos dados vindos do backend
  } catch (e) {
    alert("Erro ao alterar estado.");
  } finally {
    actionLoading.value = false;
  }
}
</script>

<style scoped>
/* Pequeno ajuste para o ícone de email */
.icon-square {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>