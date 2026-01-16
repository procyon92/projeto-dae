import { defineStore } from "pinia";

// 1. Interfaces (Tipagem forte ajuda a evitar erros de DTO)
interface User {
  username: string;
  name: string;
  email: string;
  role: string;
  active: boolean;
}

interface PasswordUpdate {
  currentPassword: string;
  newPassword: string;
  confirmationPassword: string;
}

interface AuthState {
  token: string | null;
  user: User | null;
}

export const useAuthStore = defineStore("auth", {
  state: (): AuthState => ({
    token: null,
    user: null,
  }),

  getters: {
    isAuthenticated: (state) => !!state.token,
    isAdmin: (state) =>
      state.user?.role === "Administrator" ||
      state.user?.role === "Administrador",
    // Adicionei este getter para facilitar a verificação de Colaborador
    isColaborador: (state) => state.user?.role === "Colaborador",
  },

  actions: {
    async login(username: string, password: string) {
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        // Rota corrigida: /auth/login
        const response = await $fetch<string>(`${api}/auth/login`, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: { username, password },
        });

        this.token = response;

        if (this.token) {
          localStorage.setItem("token", this.token);
        }

        // Buscar dados do utilizador logo após login
        await this.fetchCurrentUser();
      } catch (error) {
        console.error("Erro no login:", error);
        throw error;
      }
    },

    async fetchCurrentUser() {
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      // Se não houver token, não vale a pena chamar a API
      if (!this.token) return;

      try {
        // CORREÇÃO CRÍTICA: A rota no backend é /auth/user
        const userProfile = await $fetch<User>(`${api}/auth/user`, {
          headers: {
            Authorization: `Bearer ${this.token}`,
          },
        });
        this.user = userProfile;
      } catch (error) {
        console.error("Sessão inválida:", error);
        this.logout();
      }
    },

    // --- NOVA FUNCIONALIDADE: Atualizar Perfil ---
    async updateProfile(profileData: Partial<User>) {
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        // PATCH para atualizar dados simples (Nome, Email)
        const updatedUser = await $fetch<User>(`${api}/auth/user`, {
          method: "PATCH",
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${this.token}`,
          },
          body: profileData, // Envia UserDTO
        });

        // IMPORTANTE: Atualizar o estado local imediatamente para refletir na UI
        this.user = updatedUser;
      } catch (error) {
        console.error("Erro ao atualizar perfil:", error);
        throw error;
      }
    },

    // --- NOVA FUNCIONALIDADE: Mudar Password ---
    async changePassword(passwordData: PasswordUpdate) {
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        // PATCH específico para password
        await $fetch(`${api}/auth/password`, {
          method: "PATCH",
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${this.token}`,
          },
          body: passwordData, // Envia PasswordDTO
        });
        // Não precisamos de atualizar o 'this.user' aqui porque a password não está no state
      } catch (error) {
        console.error("Erro ao mudar password:", error);
        throw error; // Lança o erro para a página exibir a mensagem (ex: "Password antiga errada")
      }
    },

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
          // Sempre que recarregamos a página, validamos o token buscando o user
          this.fetchCurrentUser();
        }
      }
    },
  },
});
