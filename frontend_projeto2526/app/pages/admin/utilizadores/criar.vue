<template>
  <div class="container mt-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h2><i class="bi bi-person-plus-fill me-2"></i>Criar Novo Utilizador</h2>
      
      <nuxt-link to="/admin/utilizadores" class="btn btn-outline-secondary btn-sm">
        <i class="bi bi-arrow-left"></i> Voltar à Lista
      </nuxt-link>
    </div>

    <div class="card shadow-sm border-0">
      <div class="card-body p-4">
        <form @submit.prevent="create" class="row g-3">
          
          <div class="col-md-6">
            <label for="username" class="form-label">Username *</label>
            <div class="input-group">
              <span class="input-group-text"><i class="bi bi-person"></i></span>
              <input
                v-model="userForm.username"
                type="text"
                class="form-control"
                id="username"
                required
                placeholder="Ex: a22001122"
              />
            </div>
          </div>

          <div class="col-md-6">
            <label for="password" class="form-label">Password *</label>
            <div class="input-group">
              <span class="input-group-text"><i class="bi bi-key"></i></span>
              <input
                v-model="userForm.password"
                type="password"
                class="form-control"
                id="password"
                required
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
            <div class="input-group">
              <span class="input-group-text">@</span>
              <input
                v-model="userForm.email"
                type="email"
                class="form-control"
                id="email"
                required
              />
            </div>
          </div>

          <div class="col-md-6">
            <label for="role" class="form-label">Tipo de Utilizador *</label>
            <select
              v-model="userForm.role"
              class="form-select"
              id="role"
              required
            >
              <option value="" disabled>Selecione uma opção...</option>
              
              <option value="Colaborador">Colaborador (Investigador)</option>
              <option value="Responsavel">Responsável</option>
              <option value="Administrador">Administrador</option> 
              </select>
            <div class="form-text text-muted">
              <i class="bi bi-info-circle me-1"></i>
              Define o nível de acesso à plataforma.
            </div>
          </div>

          <div class="col-12 mt-4 pt-3 border-top">
            <button
              type="submit"
              class="btn btn-primary me-2 px-4"
              :disabled="loading"
            >
              <span
                v-if="loading"
                class="spinner-border spinner-border-sm me-2"
              ></span>
              <span v-else><i class="bi bi-save me-2"></i></span>
              Criar Utilizador
            </button>
            
            <nuxt-link to="/admin/utilizadores" class="btn btn-light border">
              Cancelar
            </nuxt-link>
          </div>

          <div
            v-if="message"
            class="alert alert-danger mt-3 d-flex align-items-center"
            role="alert"
          >
            <i class="bi bi-exclamation-triangle-fill me-2"></i>
            <div>{{ message }}</div>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useUsersStore } from "~/stores/users-store";
import { useAuthStore } from "~/stores/auth-store";

definePageMeta({ middleware: "auth" });

const usersStore = useUsersStore();
const authStore = useAuthStore();
const router = useRouter();

const message = ref("");
const loading = ref(false);

const userForm = reactive({
  username: "",
  password: "",
  name: "",
  email: "",
  role: "", // Inicialmente vazio para obrigar a escolha
  active: true,
});

onMounted(() => {
  if (!authStore.isAdmin) {
    router.push("/");
  }
});

async function create() {
  message.value = "";
  loading.value = true;

  try {
    await usersStore.createUser(userForm);
    
    // Sucesso: Redireciona para a lista correta
    router.push("/admin/utilizadores");
  
  } catch (error) {
    if (error.response?.status === 409) { // Conflict
      message.value = `O username "${userForm.username}" já existe.`;
    } else if (error.response?.status === 400) { // Bad Request
      message.value = "Dados inválidos. Verifique se o email está correto.";
    } else {
      message.value = "Erro ao criar utilizador. Tente novamente.";
      console.error(error);
    }
  } finally {
    loading.value = false;
  }
}
</script>