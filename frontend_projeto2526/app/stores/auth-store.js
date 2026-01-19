import { defineStore } from "pinia";

export const useAuthStore = defineStore("auth", {
  state: () => ({
    token: null,
    user: null,
  }),

  getters: {
    isAuthenticated: (state) => !!state.token,
    isAdmin: (state) => state.user?.role === "Administrador",
    isColaborador: (state) => state.user?.role === "Colaborador",
    // Dica de UI: Útil para mostrar opções exclusivas de quem gere
    isResponsavel: (state) => state.user?.role === "Responsavel", 
  },

  actions: {
    async login(username, password) {
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        // 1. Rota Login: OK (Corresponde ao AuthService)
        const response = await $fetch(`${api}/auth/login`, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: { username, password },
        });

        // NOTA: Se o Backend devolve { "token": "..." }, usa response.token
        // Se devolve string crua, usa apenas response.
        this.token = response.token || response; 

        if (this.token) {
          localStorage.setItem("token", this.token);
        }

        // 2. Buscar perfil imediatamente após login
        await this.fetchCurrentUser();
        
      } catch (error) {
        console.error("Erro no login:", error);
        throw error;
      }
    },

    async fetchCurrentUser() {
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      if (!this.token) return;

      try {
        // CORREÇÃO CRÍTICA (EP01):
        // O perfil está no UserService, não no AuthService.
        // Backend: @Path("/utilizadores") -> @Path("/me")
        const userProfile = await $fetch(`${api}/utilizadores/me`, {
          headers: {
            Authorization: `Bearer ${this.token}`,
          },
        });
        
        this.user = userProfile;
        
      } catch (error) {
        console.error("Sessão inválida ou expirada:", error);
        this.logout();
      }
    },

    async updateProfile(profileData) {
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      // Segurança: Precisamos do username para construir a URL
      if (!this.user?.username) return;

      try {
        // CORREÇÃO CRÍTICA (EP02):
        // O update é feito pelo ID/Username na URL: /utilizadores/{username}
        // Backend: UserService @PUT @Path("/{username}")
        await $fetch(`${api}/utilizadores/${this.user.username}`, {
          method: "PUT", // No Backend definimos @PUT para o perfil geral
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${this.token}`,
          },
          body: profileData, // UserDTO (name, email, etc)
        });

        // Atualizar estado local para a UI reagir instantaneamente
        // (Misturamos os dados antigos com os novos para não perder campos como 'role')
        this.user = { ...this.user, ...profileData };
        
      } catch (error) {
        console.error("Erro ao atualizar perfil:", error);
        throw error;
      }
    },

    async changePassword(passwordData) {
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        // Rota Password: OK (Corresponde ao AuthService @PATCH)
        await $fetch(`${api}/auth/password`, {
          method: "PATCH",
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${this.token}`,
          },
          body: passwordData, // PasswordDTO
        });
        
      } catch (error) {
        console.error("Erro ao mudar password:", error);
        throw error;
      }
    },

    logout() {
      this.token = null;
      this.user = null;
      localStorage.removeItem("token");
      navigateTo("/login"); // Confirma se a tua rota é /login ou /auth/login
    },

    checkAuth() {
        if (import.meta.client) {
            const storedToken = localStorage.getItem("token");
            if (storedToken) {
                this.token = storedToken;
                this.fetchCurrentUser();
            }
        }
    }
  },
});