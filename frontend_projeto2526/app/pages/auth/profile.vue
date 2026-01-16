<script setup>
import { useAuthStore } from '~/stores/auth-store'
// Importante: storeToRefs mantém a reatividade quando desestruturamos o state
import { storeToRefs } from 'pinia' 

const authStore = useAuthStore()
const { user } = storeToRefs(authStore)
const router = useRouter()

// 1. Verificar se está autenticado ao carregar
if (!authStore.isAuthenticated) {
  router.push('/auth/login')
}

// 2. Estado do Formulário de Perfil (Inicia com dados da store)
// Nota: Usamos 'reactive' para agrupar campos relacionados
const profileForm = reactive({
  name: user.value?.name || '',
  email: user.value?.email || ''
})

// 3. Estado do Formulário de Password
const passwordForm = reactive({
  currentPassword: '',
  newPassword: '',
  confirmationPassword: ''
})

// 4. Gestão de Mensagens (Sucesso/Erro)
const messages = ref([])

// --- AÇÕES ---

async function onUpdateProfile() {
  messages.value = [] // Limpar mensagens antigas
  try {
    await authStore.updateProfile({
      name: profileForm.name,
      email: profileForm.email
    })
    messages.value.push({ type: 'success', text: 'Perfil atualizado com sucesso!' })
  } catch (error) {
    messages.value.push({ type: 'danger', text: 'Erro ao atualizar perfil. Verifique os dados.' })
  }
}

async function onChangePassword() {
  messages.value = []
  
  // Validação Frontend (Igual à Ficha 6)
  if (passwordForm.newPassword !== passwordForm.confirmationPassword) {
    messages.value.push({ type: 'danger', text: 'A nova password e a confirmação não coincidem.' })
    return
  }

  try {
    await authStore.changePassword({
      currentPassword: passwordForm.currentPassword,
      newPassword: passwordForm.newPassword,
      confirmationPassword: passwordForm.confirmationPassword
    })
    
    messages.value.push({ type: 'success', text: 'Password alterada com sucesso!' })
    
    // Limpar formulário de segurança após sucesso
    passwordForm.currentPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmationPassword = ''
    
  } catch (error) {
    // Aqui capturamos o erro 400 do Backend (ex: Password antiga errada)
    // Se o backend devolver texto no corpo do erro, podes tentar extrair: error.data
    messages.value.push({ type: 'danger', text: 'Erro: Verifique se a password antiga está correta.' })
  }
}
</script>

<template>
  <div class="container mt-5">
    <h2>O Meu Perfil</h2>
    <hr>

    <div v-for="(msg, index) in messages" :key="index" :class="`alert alert-${msg.type}`">
      {{ msg.text }}
    </div>

    <div class="row">
      <div class="col-md-6">
        <div class="card mb-4">
          <div class="card-header bg-primary text-white">Dados Pessoais</div>
          <div class="card-body">
            <form @submit.prevent="onUpdateProfile">
              <div class="mb-3">
                <label class="form-label">Username</label>
                <input type="text" class="form-control" :value="user?.username" disabled>
              </div>

              <div class="mb-3">
                <label class="form-label">Nome</label>
                <input v-model="profileForm.name" type="text" class="form-control" required>
              </div>

              <div class="mb-3">
                <label class="form-label">Email</label>
                <input v-model="profileForm.email" type="email" class="form-control" required>
              </div>

              <div class="mb-3">
                <label class="form-label">Role</label>
                <input type="text" class="form-control" :value="user?.role" disabled>
              </div>

              <button type="submit" class="btn btn-primary">Atualizar Dados</button>
            </form>
          </div>
        </div>
      </div>

      <div class="col-md-6">
        <div class="card">
          <div class="card-header bg-danger text-white">Alterar Password</div>
          <div class="card-body">
            <form @submit.prevent="onChangePassword">
              <div class="mb-3">
                <label class="form-label">Password Atual</label>
                <input v-model="passwordForm.currentPassword" type="password" class="form-control" required>
              </div>

              <div class="mb-3">
                <label class="form-label">Nova Password</label>
                <input v-model="passwordForm.newPassword" type="password" class="form-control" required minlength="4">
              </div>

              <div class="mb-3">
                <label class="form-label">Confirmar Nova Password</label>
                <input v-model="passwordForm.confirmationPassword" type="password" class="form-control" required>
              </div>

              <button type="submit" class="btn btn-danger">Mudar Password</button>
            </form>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* Estilos simples caso não tenhas Bootstrap carregado globalmente, 
   mas o ideal é usar as classes do Bootstrap conforme sugerido no Enunciado */
.container { max-width: 900px; margin: 0 auto; }
.card { border: 1px solid #ddd; border-radius: 8px; overflow: hidden; }
.card-header { padding: 10px 15px; font-weight: bold; }
.card-body { padding: 20px; }
.alert { padding: 10px; margin-bottom: 15px; border-radius: 4px; }
.alert-success { background-color: #d4edda; color: #155724; }
.alert-danger { background-color: #f8d7da; color: #721c24; }
.mb-3 { margin-bottom: 1rem; }
</style>