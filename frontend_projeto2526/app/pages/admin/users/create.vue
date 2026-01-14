<template>
  <div class="container mt-5">
    <h2>Criar Novo Utilizador</h2>
    
    <form @submit.prevent="create" class="row g-3 mt-2">
      
      <div class="col-md-6">
        <label for="username" class="form-label">Username *</label>
        <input 
          v-model="userForm.username" 
          type="text" 
          class="form-control" 
          id="username" 
          required 
          :disabled="false" 
        >
      </div>

      <div class="col-md-6">
        <label for="password" class="form-label">Password *</label>
        <input 
          v-model="userForm.password" 
          type="password" 
          class="form-control" 
          id="password" 
          required
        >
      </div>

      <div class="col-12">
        <label for="name" class="form-label">Nome Completo *</label>
        <input 
          v-model="userForm.name" 
          type="text" 
          class="form-control" 
          id="name" 
          required
        >
      </div>

      <div class="col-12">
        <label for="email" class="form-label">Email *</label>
        <input 
          v-model="userForm.email" 
          type="email" 
          class="form-control" 
          id="email" 
          required
        >
      </div>

      <div class="col-md-4">
        <label for="role" class="form-label">Tipo de Utilizador *</label>
        <select v-model="userForm.role" class="form-select" id="role" required>
          <option value="" disabled>Selecione uma opção...</option>
          <option value="Colaborador">Colaborador (Membro)</option>
          <option value="Responsavel">Responsável (Membro)</option>
          <option value="Administrator">Administrador</option>
        </select>
        <div class="form-text">
          Define as permissões de acesso do utilizador.
        </div>
      </div>

      <div class="col-12 mt-4">
        <button type="submit" class="btn btn-primary me-2">
          <i class="bi bi-save"></i> Criar Utilizador
        </button>
        <nuxt-link to="/admin/users" class="btn btn-secondary">
          Cancelar
        </nuxt-link>
      </div>

      <div v-if="message" class="alert alert-danger mt-3" role="alert">
        {{ message }}
      </div>

    </form>
  </div>
</template>

<script setup lang="ts">
import { useUsersStore } from '~/stores/users-store'
import type { User } from '~/stores/users-store' // Importar a interface

const usersStore = useUsersStore()
const router = useRouter()

const message = ref('')

// Estado reativo do formulário tipado
const userForm = reactive<User>({
  username: '',
  password: '',
  name: '',
  email: '',
  role: '', // Inicialmente vazio para forçar escolha
  active: true
})

async function create() {
  message.value = ''
  
  try {
    // Chama a ação da Store
    await usersStore.createUser(userForm)
    
    // Sucesso: Redireciona para a lista
    router.push('/admin/users')
    
  } catch (error: any) {
    // Tratamento de erros HTTP (Ficha 5/Geral)
    if (error.response?.status === 409) {
      message.value = `O username "${userForm.username}" já existe.`
    } else {
      message.value = 'Erro ao criar utilizador. Verifique os dados.'
    }
  }
}
</script>