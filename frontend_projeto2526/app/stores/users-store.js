import { defineStore } from "pinia";
import { useAuthStore } from "./auth-store";

export const useUsersStore = defineStore("users", {
  state: () => ({
    users: [],
    // Metadados da lista principal de utilizadores
    totalItems: 0,
    totalPages: 0,
    currentPage: 1,
    itemsPerPage: 10
  }),

  actions: {
    // 1. LISTAR COM PAGINAÇÃO
    async fetchUsers(page = 1, limit = 10) {
      const authStore = useAuthStore();
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        const response = await $fetch(`${api}/utilizadores`, {
          method: "GET",
          headers: {
            Authorization: `Bearer ${authStore.token}`,
          },
          query: {
            page: page,
            limit: limit
          }
        });

        if (response.data && Array.isArray(response.data)) {
            this.users = response.data;
            this.totalItems = response.totalItems;
            this.totalPages = response.totalPages;
            this.currentPage = response.currentPage;
            this.itemsPerPage = response.itemsPerPage;
        } else if (Array.isArray(response)) {
            this.users = response;
            this.totalItems = response.length;
            this.totalPages = 1;
        }

      } catch (error) {
        console.error("Erro ao carregar utilizadores:", error);
        throw error;
      }
    },

    // 2. CRIAR
    async createUser(userDTO) {
      const authStore = useAuthStore();
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        await $fetch(`${api}/utilizadores`, {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${authStore.token}`,
          },
          body: userDTO,
        });

        await this.fetchUsers(1, this.itemsPerPage);
      } catch (error) {
        throw error;
      }
    },

    // 3. ATUALIZAR
    async updateUser(userDTO) {
      const authStore = useAuthStore();
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        await $fetch(`${api}/utilizadores/${userDTO.username}`, {
          method: "PUT",
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${authStore.token}`,
          },
          body: userDTO,
        });

        const index = this.users.findIndex(
          (u) => u.username === userDTO.username
        );
        if (index !== -1) {
          this.users[index] = { ...this.users[index], ...userDTO };
        }
      } catch (error) {
        throw error;
      }
    },

    // 4. ALTERAR ESTADO
    async toggleUserStatus(username) {
      const authStore = useAuthStore();
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        await $fetch(`${api}/utilizadores/${username}/status`, {
          method: "POST",
          headers: {
            Authorization: `Bearer ${authStore.token}`,
          },
        });

        const user = this.users.find((u) => u.username === username);
        if (user) {
          user.active = !user.active;
        }
      } catch (error) {
        console.error("Erro ao alterar estado:", error);
        throw error;
      }
    },

    // 5. REMOVER
    async deleteUser(username) {
      const authStore = useAuthStore();
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        await $fetch(`${api}/utilizadores/${username}`, {
          method: "DELETE",
          headers: {
            Authorization: `Bearer ${authStore.token}`,
          },
        });

        await this.fetchUsers(this.currentPage, this.itemsPerPage);

      } catch (error) {
        console.error("Erro ao remover utilizador:", error);
        throw error;
      }
    },

    // 6. HISTÓRICO (AGORA COM PAGINAÇÃO)
    // Atualizámos para aceitar page/limit e devolver o objeto completo (PaginatedDTO)
    async fetchUserHistory(username, page = 1, limit = 10) {
      const authStore = useAuthStore();
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        // O backend agora espera ?page=X&limit=Y
        const response = await $fetch(`${api}/utilizadores/${username}/historico`, {
          method: "GET",
          headers: {
            Authorization: `Bearer ${authStore.token}`,
          },
          query: {
            page: page,
            limit: limit
          }
        });
        
        // Retornamos a resposta completa (que contém { data: [...], totalItems: N, ... })
        // O componente Vue será responsável por gerir o estado desta paginação específica
        return response; 

      } catch (error) {
        console.error(`Erro ao carregar histórico de ${username}:`, error);
        throw error;
      }
    },

    // 7. UPLOAD FOTO
    async uploadUserPhoto(username, file) {
      const authStore = useAuthStore();
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      const formData = new FormData();
      formData.append("file", file);

      try {
        await $fetch(`${api}/utilizadores/${username}/foto`, {
          method: "POST",
          headers: {
            Authorization: `Bearer ${authStore.token}`,
          },
          body: formData,
        });

        await this.fetchUsers(this.currentPage, this.itemsPerPage);
      } catch (error) {
        console.error(`Erro ao fazer upload da foto de ${username}:`, error);
        throw error;
      }
    },

    // 8. IMPORTAÇÃO CSV
    async importUsersCSV(file) {
      const authStore = useAuthStore();
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      const formData = new FormData();
      formData.append("file", file);

      try {
        const result = await $fetch(`${api}/utilizadores/import`, {
          method: "POST",
          headers: {
            Authorization: `Bearer ${authStore.token}`,
          },
          body: formData,
        });

        await this.fetchUsers(1, this.itemsPerPage);
        return result;
      } catch (error) {
        console.error("Erro na importação CSV:", error);
        throw error;
      }
    },

    // 9. MUDAR ROLE
    async changeRole(username, newRole) {
      const authStore = useAuthStore();
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        await $fetch(`${api}/utilizadores/${username}/role`, {
          method: "PATCH",
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${authStore.token}`,
          },
          body: { username: username, role: newRole },
        });

        const index = this.users.findIndex((u) => u.username === username);
        if (index !== -1) {
          this.users[index] = { ...this.users[index], role: newRole };
        }
      } catch (error) {
        console.error(`Erro ao alterar role de ${username}:`, error);
        throw error;
      }
    },

    getUserByUsername(username) {
      return this.users.find((u) => u.username === username);
    },
  },

  getters: {
    activeUsers: (state) => state.users.filter((u) => u.active),

    getUserPhotoUrl: (state) => (username) => {
      const config = useRuntimeConfig();
      const user = state.users.find((u) => u.username === username);
      if (user && user.photo) {
        return `${config.public.apiBase}/utilizadores/${username}/foto?v=${user.photo}`;
      }
      return null;
    },
  },
});