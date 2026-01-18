<template>
  <div class="d-flex flex-column min-vh-100">
    <nav class="navbar navbar-expand-lg navbar-dark bg-dark mb-4 shadow-sm">
      <div class="container">
        <nuxt-link class="navbar-brand d-flex align-items-center" to="/">
          <i class="bi bi-journal-bookmark-fill me-2 fs-4"></i>
          <span class="fw-bold">Publicações Científicas</span>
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
                <i class="bi bi-house-door me-1"></i> Início
              </nuxt-link>
            </li>

            <li class="nav-item">
              <nuxt-link
                class="nav-link"
                active-class="active"
                to="/publicacoes"
              >
                <i class="bi bi-journals me-1"></i> Publicações
              </nuxt-link>
            </li>

            <li v-if="authStore.isAdmin" class="nav-item dropdown ms-lg-3">
              <a
                class="nav-link dropdown-toggle border rounded px-3"
                href="#"
                role="button"
                data-bs-toggle="dropdown"
                :class="{ active: $route.path.startsWith('/admin') }"
              >
                <i class="bi bi-shield-lock me-1"></i> Administração
              </a>
              <ul class="dropdown-menu shadow">
                <li>
                  <nuxt-link class="dropdown-item" to="/admin/users">
                    <i class="bi bi-people-fill me-2 text-primary"></i>Gestão de
                    Utilizadores
                  </nuxt-link>
                </li>
              </ul>
            </li>
          </ul>

          <ul class="navbar-nav ms-auto">
            <li v-if="!authStore.isAuthenticated" class="nav-item">
              <nuxt-link
                class="btn btn-outline-light ms-2 px-4"
                to="/auth/login"
              >
                <i class="bi bi-box-arrow-in-right me-2"></i>Login
              </nuxt-link>
            </li>

            <li v-else class="nav-item dropdown">
              <a
                class="nav-link dropdown-toggle d-flex align-items-center"
                href="#"
                role="button"
                data-bs-toggle="dropdown"
              >
                <div class="d-flex flex-column text-end me-2 line-height-sm">
                  <span class="fw-bold">{{
                    authStore.user?.name || authStore.user?.username
                  }}</span>
                  <small class="text-white-50" style="font-size: 0.75rem">
                    {{ authStore.isAdmin ? "Administrador" : "Colaborador" }}
                  </small>
                </div>
                <i class="bi bi-person-circle fs-4"></i>
              </a>

              <ul class="dropdown-menu dropdown-menu-end shadow">
                <li><h6 class="dropdown-header">A minha conta</h6></li>

                <li>
                  <nuxt-link class="dropdown-item" to="/perfil">
                    <i class="bi bi-person-gear me-2"></i>O meu Perfil
                  </nuxt-link>
                </li>

                <li>
                  <nuxt-link class="dropdown-item" to="/publicacoes/minhas">
                    <i class="bi bi-files me-2"></i>As Minhas Publicações
                  </nuxt-link>
                </li>

                <li><hr class="dropdown-divider" /></li>

                <li>
                  <a
                    class="dropdown-item text-danger"
                    href="#"
                    @click.prevent="logout"
                  >
                    <i class="bi bi-box-arrow-right me-2"></i>Sair
                  </a>
                </li>
              </ul>
            </li>
          </ul>
        </div>
      </div>
    </nav>

    <div class="container grow">
      <slot />
    </div>

    <footer class="text-center text-muted py-4 mt-5 border-top bg-light">
      <div class="container">
        <small>&copy; 2025/2026 - DAE Projeto Final | Leiria</small>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { useAuthStore } from "~/stores/auth-store";

// Aceder à store criada anteriormente
const authStore = useAuthStore();
const router = useRouter();

// Função de Logout
function logout() {
  authStore.logout();
  // Nota: O método logout da store já deve ter o navigateTo('/auth/login')
  // mas se não tiver, o router.push garante a saída.
  if (router.currentRoute.value.path !== "/auth/login") {
    router.push("/");
  }
}
</script>

<style scoped>
/* Destaque visual para o link ativo na navbar */
.router-link-active.nav-link {
  font-weight: 600;
  color: #fff !important;
}

/* Ajuste fino para o nome e role do user */
.line-height-sm {
  line-height: 1.2;
}
</style>
