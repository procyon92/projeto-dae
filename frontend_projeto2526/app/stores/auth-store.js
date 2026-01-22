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

    // --- NOVAS AÇÕES PARA RECUPERAÇÃO DE PASSWORD ---

    async forgotPassword(email) {
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        // Endpoint Público: Não leva Authorization header
        await $fetch(`${api}/auth/forgot-password`, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: { email } // EmailDTO
        });
      } catch (error) {
        throw error;
      }
    },

    async resetPassword(resetData) {
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        // Endpoint Público: token vai no body
        await $fetch(`${api}/auth/reset-password`, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: resetData // ResetPasswordDTO { token, newPassword, confirmationPassword }
        });
      } catch (error) {
        throw error;
      }
    },

    // ------------------------------------------------

    logout() {
      this.token = null;
      this.user = null;
      localStorage.removeItem("token");
      // Correção: A rota correta baseada na estrutura de pastas é /auth/login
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
    }
  },

  // --- NOVO: HISTÓRICO DE ATIVIDADE ---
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
      return logs; // Retorna o array de ActivityLogDTO
    } catch (error) {
      throw error;
    }
  }
});