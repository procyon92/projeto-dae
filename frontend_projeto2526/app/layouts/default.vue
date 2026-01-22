<template>
  <div class="d-flex flex-column min-vh-100 bg-light">
    
    <nav class="navbar navbar-expand-lg navbar-dark bg-primary bg-gradient shadow mb-4 sticky-top">
      <div class="container">
        
        <nuxt-link class="navbar-brand d-flex align-items-center fw-bold tracking-tight" to="/">
          <div class="bg-white text-primary rounded-circle p-1 me-2 d-flex align-items-center justify-content-center" style="width: 32px; height: 32px;">
            <i class="bi bi-journal-bookmark-fill fs-6"></i>
          </div>
          <span>Academics<span class="fw-light opacity-75">Platform</span></span>
        </nuxt-link>

        <button
          class="navbar-toggler border-0"
          type="button"
          data-bs-toggle="collapse"
          data-bs-target="#navbarMain"
          aria-controls="navbarMain"
          aria-expanded="false"
          aria-label="Toggle navigation"
        >
          <span class="navbar-toggler-icon"></span>
        </button>

        <div class="collapse navbar-collapse" id="navbarMain">
          
          <ul class="navbar-nav me-auto mb-2 mb-lg-0">
            <li class="nav-item">
              <nuxt-link class="nav-link px-3" active-class="active fw-bold" to="/">
                Início
              </nuxt-link>
            </li>

            <li class="nav-item" v-if="authStore.isAuthenticated">
              <nuxt-link
                class="nav-link px-3"
                active-class="active fw-bold"
                to="/publicacoes"
              >
                Catálogo
              </nuxt-link>
            </li>

            <li class="nav-item" v-if="authStore.isAuthenticated">
              <nuxt-link
                class="nav-link px-3"
                active-class="active fw-bold"
                to="/tags"
              >
                Tags
              </nuxt-link>
            </li>

            <li v-if="authStore.isAdmin" class="nav-item dropdown">
              <a
                class="nav-link dropdown-toggle px-3"
                href="#"
                role="button"
                data-bs-toggle="dropdown"
                :class="{ 'active fw-bold': $route.path.startsWith('/admin') }"
              >
                Administração
              </a>
              <ul class="dropdown-menu shadow border-0 mt-2 rounded-3 animate-slide-in">
                <li><h6 class="dropdown-header text-uppercase small fw-bold">Gestão</h6></li>
                
                <li>
                  <nuxt-link class="dropdown-item py-2" to="/admin/utilizadores">
                    <i class="bi bi-people-fill me-2 text-primary"></i>Utilizadores
                  </nuxt-link>
                </li>

                <li>
                  <nuxt-link class="dropdown-item py-2" to="/admin/historico">
                    <i class="bi bi-clock-history me-2 text-primary"></i>Histórico Global
                  </nuxt-link>
                </li>
                
              </ul>
            </li>
          </ul>

          <ul class="navbar-nav ms-auto align-items-center">
            
            <li v-if="!authStore.isAuthenticated" class="nav-item">
              <nuxt-link
                class="btn btn-light text-primary fw-bold rounded-pill px-4 shadow-sm"
                to="/auth/login"
              >
                <i class="bi bi-box-arrow-in-right me-2"></i>Entrar
              </nuxt-link>
            </li>

            <li v-else class="nav-item dropdown">
              <a
                class="nav-link dropdown-toggle d-flex align-items-center pe-0"
                href="#"
                role="button"
                data-bs-toggle="dropdown"
                aria-expanded="false"
              >
                <div class="d-flex flex-column text-end me-2 line-height-sm d-none d-lg-flex">
                  <span class="fw-bold text-white">{{ authStore.user?.name }}</span>
                  <small class="text-white-50" style="font-size: 0.7rem;">
                    {{ authStore.user?.role || 'Membro' }}
                  </small>
                </div>
                
                <img 
                   v-if="authStore.userPhotoUrl"
                   :src="authStore.userPhotoUrl" 
                   class="avatar-circle rounded-circle object-fit-cover bg-white shadow-sm"
                   alt="Avatar"
                >
                
                <div 
                   v-else
                   class="avatar-circle bg-white text-primary fw-bold d-flex align-items-center justify-content-center rounded-circle shadow-sm"
                >
                  {{ getInitials(authStore.user?.name) }}
                </div>
                </a>

              <ul class="dropdown-menu dropdown-menu-end shadow border-0 mt-2 rounded-3 animate-slide-in p-2">
                <li class="px-2 py-1 d-lg-none">
                  <span class="fw-bold d-block">{{ authStore.user?.name }}</span>
                  <small class="text-muted">{{ authStore.user?.role }}</small>
                </li>
                <li><hr class="dropdown-divider d-lg-none" /></li>
                
                <li>
                  <nuxt-link class="dropdown-item rounded-2 py-2" to="/perfil">
                    <i class="bi bi-person-gear me-2"></i>O meu Perfil
                  </nuxt-link>
                </li>

                <li>
                  <nuxt-link class="dropdown-item rounded-2 py-2" to="/historico">
                    <i class="bi bi-clock-history me-2"></i>O meu Histórico
                  </nuxt-link>
                </li>

                <li>
                  <nuxt-link class="dropdown-item rounded-2 py-2" to="/publicacoes/me">
                    <i class="bi bi-files me-2"></i>As Minhas Publicações
                  </nuxt-link>
                </li>
                
                <li><hr class="dropdown-divider my-2" /></li>
                
                <li>
                  <button
                    class="dropdown-item rounded-2 py-2 text-danger"
                    @click="logout"
                  >
                    <i class="bi bi-box-arrow-right me-2"></i>Terminar Sessão
                  </button>
                </li>
              </ul>
            </li>
          </ul>
        </div>
      </div>
    </nav>

    <div class="container flex-grow-1">
      <slot />
    </div>

    <footer class="bg-white border-top mt-5 py-4">
      <div class="container text-center text-muted">
        <small class="d-block mb-1">&copy; 2025/2026 - <strong>DAE</strong> Projeto Final</small>
        <small style="font-size: 0.75rem;">Desenvolvido com Nuxt 3, Bootstrap 5 & Jakarta EE</small>
      </div>
    </footer>

  </div>
</template>

<script setup>
import { useAuthStore } from "~/stores/auth-store";
const router = useRouter();
const authStore = useAuthStore();

// Helper para iniciais
function getInitials(name) {
  if (!name) return "U";
  const parts = name.split(" ");
  if (parts.length === 1) return parts[0].charAt(0).toUpperCase();
  return (parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
}

function logout() {
  authStore.logout();
  router.push('/auth/login');
}
</script>

<style scoped>
/* Ajuste de tipografia */
.tracking-tight {
  letter-spacing: -0.5px;
}

.line-height-sm {
  line-height: 1.2;
}

/* Avatar na Navbar */
.avatar-circle {
  width: 38px;
  height: 38px;
  font-size: 0.9rem;
  border: 2px solid rgba(255,255,255, 0.4); /* Aumentei ligeiramente a opacidade da borda */
}

/* Classe utilitária para imagens não ficarem distorcidas */
.object-fit-cover {
  object-fit: cover;
}

/* Estado Ativo dos Links */
.navbar-dark .navbar-nav .nav-link.active {
  color: #fff;
  position: relative;
}

.navbar-dark .navbar-nav .nav-link.active::after {
  content: '';
  position: absolute;
  bottom: 0px;
  left: 1rem;
  right: 1rem;
  height: 3px;
  background-color: white;
  border-radius: 2px 2px 0 0;
  opacity: 0.8;
}

/* Animação suave para os dropdowns */
.animate-slide-in {
  animation: slideIn 0.2s ease-out;
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.dropdown-item:active, .dropdown-item:focus {
    background-color: var(--bs-primary);
    color: white;
}
</style>