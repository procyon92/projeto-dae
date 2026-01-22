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
    isResponsavel: (state) => state.user?.role === "Responsavel",
    
    // Helper para obter o URL da foto
    // Usamos o nome do ficheiro (que tem timestamp) como parametro 'v' para evitar cache do browser
    userPhotoUrl: (state) => {
      const config = useRuntimeConfig();
      if (!state.user || !state.user.username) return null;
      
      // Se o user não tiver foto definida no DTO, retorna null para o UI mostrar o default
      if (!state.user.photo) return null;

      return `${config.public.apiBase}/utilizadores/${state.user.username}/foto?v=${state.user.photo}`;
    }
  },

  actions: {
    async login(username, password) {
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        const response = await $fetch(`${api}/auth/login`, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: { username, password },
        });

        this.token = response.token || response;

        if (this.token) {
          localStorage.setItem("token", this.token);
        }

        await this.fetchCurrentUser();

      } catch (error) {
        throw error;
      }
    },

    async fetchCurrentUser() {
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      if (!this.token) return;

      try {
        const userProfile = await $fetch(`${api}/utilizadores/me`, {
          headers: {
            Authorization: `Bearer ${this.token}`,
          },
        });

        this.user = userProfile;

      } catch (error) {
        if (error.response && (error.response.status === 401 || error.response.status === 403)) {
             console.warn("Sessão inválida ou conta desativada. A fazer logout...");
             this.logout();
        } else {
             console.error("Erro ao carregar perfil (possível erro de rede):", error);
        }
      }
    },

    async updateProfile(profileData) {
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      if (!this.user?.username) return;

      try {
        await $fetch(`${api}/utilizadores/${this.user.username}`, {
          method: "PUT",
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${this.token}`,
          },
          body: profileData,
        });

        this.user = { ...this.user, ...profileData };

      } catch (error) {
        throw error;
      }
    },

    async changePassword(passwordData) {
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        await $fetch(`${api}/auth/password`, {
          method: "PATCH",
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${this.token}`,
          },
          body: passwordData,
        });

      } catch (error) {
        throw error;
      }
    },

    async forgotPassword(email) {
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        await $fetch(`${api}/auth/forgot-password`, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: { email } 
        });
      } catch (error) {
        throw error;
      }
    },

    async resetPassword(resetData) {
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        await $fetch(`${api}/auth/reset-password`, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: resetData 
        });
      } catch (error) {
        throw error;
      }
    },

    // --- NOVA AÇÃO: UPLOAD DE FOTO ---
    async uploadPhoto(file) {
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      if (!this.user?.username) return;

      const formData = new FormData();
      formData.append('file', file); // 'file' deve corresponder ao esperado no Backend

      try {
        // NOTA: Não definir Content-Type header manualmente com FormData!
        await $fetch(`${api}/utilizadores/${this.user.username}/foto`, {
          method: "POST",
          headers: {
            Authorization: `Bearer ${this.token}`,
          },
          body: formData,
        });

        // Recarrega o user para atualizar o URL da foto na UI imediatamente
        await this.fetchCurrentUser();

      } catch (error) {
        throw error;
      }
    },
    // ---------------------------------

    logout() {
      this.token = null;
      this.user = null;
      localStorage.removeItem("token");
      navigateTo("/auth/login");
    },

    checkAuth() {
      if (import.meta.client) {
        const storedToken = localStorage.getItem("token");
        if (storedToken) {
          this.token = storedToken;
          this.fetchCurrentUser();
        }
      }
    },

    // (Movido para dentro de actions corretamente)
    async fetchMyHistory() {
      const config = useRuntimeConfig();
      const api = config.public.apiBase;
  
      if (!this.token) return [];
  
      try {
        const logs = await $fetch(`${api}/utilizadores/me/historico`, {
          headers: {
            Authorization: `Bearer ${this.token}`,
          },
        });
        return logs; 
      } catch (error) {
        throw error;
      }
    }
  },
});