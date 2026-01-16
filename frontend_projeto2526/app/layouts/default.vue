<template>
  <div>
    <nav class="navbar navbar-expand-lg navbar-dark bg-dark mb-4">
      <div class="container">
        
        <nuxt-link class="navbar-brand" to="/">
          <i class="bi bi-journal-bookmark-fill me-2"></i>
          Publicações Científicas
        </nuxt-link>

        <button 
          class="navbar-toggler" 
          type="button" 
          data-bs-toggle="collapse" 
          data-bs-target="#navbarNav" 
          aria-controls="navbarNav" 
          aria-expanded="false" 
          aria-label="Toggle navigation"
        >
          <span class="navbar-toggler-icon"></span>
        </button>

        <div class="collapse navbar-collapse" id="navbarNav">
          
          <ul class="navbar-nav me-auto mb-2 mb-lg-0">
            <li class="nav-item">
              <nuxt-link class="nav-link" active-class="active" to="/">
                Início
              </nuxt-link>
            </li>
            
            <li class="nav-item">
              <nuxt-link class="nav-link" active-class="active" to="/publicacoes">
                Publicações
              </nuxt-link>
            </li>

            <li v-if="authStore.isAdmin" class="nav-item dropdown">
              <a class="nav-link dropdown-toggle" href="#" role="button" data-bs-toggle="dropdown">
                Administração
              </a>
              <ul class="dropdown-menu">
                <li>
                  <nuxt-link class="dropdown-item" to="/admin/users">
                    <i class="bi bi-people-fill me-2"></i>Gerir Utilizadores
                  </nuxt-link>
                </li>
                </ul>
            </li>
          </ul>

          <ul class="navbar-nav ms-auto">
            
            <li v-if="!authStore.isAuthenticated" class="nav-item">
              <nuxt-link class="nav-link btn btn-outline-light ms-2" to="/auth/login">
                <i class="bi bi-box-arrow-in-right me-1"></i> Login
              </nuxt-link>
            </li>

            <li v-else class="nav-item dropdown">
              <a 
                class="nav-link dropdown-toggle d-flex align-items-center" 
                href="#" 
                role="button" 
                data-bs-toggle="dropdown"
              >
                <i class="bi bi-person-circle me-2"></i>
                {{ authStore.user?.name || 'Utilizador' }}
              </a>
              <ul class="dropdown-menu dropdown-menu-end">
                <li>
                  <nuxt-link 
                    class="dropdown-item" 
                    :to="`/admin/users/${authStore.user?.username}`"
                  >
                    O meu Perfil
                  </nuxt-link>
                </li>
                <li><hr class="dropdown-divider"></li>
                <li>
                  <NuxtLink class="dropdown-item" to="/publicacoes/me">
                    As Minhas Publicações
                  </NuxtLink>
                </li>
                <li><hr class="dropdown-divider"></li>
                <li>
                  <a class="dropdown-item text-danger" href="#" @click.prevent="logout">
                    <i class="bi bi-box-arrow-right me-2"></i> Sair
                  </a>
                </li>
              </ul>
            </li>

          </ul>
        </div>
      </div>
    </nav>

    <div class="container">
      <slot />
    </div>

    <footer class="text-center text-muted py-4 mt-5 border-top">
      <small>&copy; 2025/2026 - DAE Projeto Final</small>
    </footer>
  </div>
</template>

<script setup>
import { useAuthStore } from '~/stores/auth-store'

// Aceder à store criada anteriormente
const authStore = useAuthStore()
const router = useRouter()

// Função de Logout
function logout() {
  authStore.logout()
  router.push('/') // Redireciona para a Homepage após sair
}
</script>

<style scoped>
/* Pequeno ajuste para destacar o link ativo */
.router-link-active {
  font-weight: bold;
}
</style>