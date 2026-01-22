import { defineStore } from "pinia";
import { useAuthStore } from "./auth-store";

export const useUsersStore = defineStore("users", {
  state: () => ({
    users: [],
  }),

  actions: {
    // 1. LISTAR (GET /api/utilizadores)
    async fetchUsers() {
      const authStore = useAuthStore();
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        const data = await $fetch(`${api}/utilizadores`, {
          method: "GET",
          headers: {
            Authorization: `Bearer ${authStore.token}`,
          },
        });
        this.users = data;
      } catch (error) {
        console.error("Erro ao carregar utilizadores:", error);
        throw error;
      }
    },

    // 2. CRIAR (POST /api/utilizadores)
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

        // Recarrega a lista para garantir integridade
        await this.fetchUsers();
      } catch (error) {
        throw error;
      }
    },

    // 3. ATUALIZAR (PUT /api/utilizadores/{username})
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

        // Otimização: Atualiza localmente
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

    // 4. ALTERAR ESTADO (POST /api/utilizadores/{username}/status)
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

        // Atualização Otimista
        const user = this.users.find((u) => u.username === username);
        if (user) {
          user.active = !user.active;
        }
      } catch (error) {
        console.error("Erro ao alterar estado:", error);
        throw error;
      }
    },

    // 5. REMOVER (DELETE /api/utilizadores/{username})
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

        // Remove da lista local
        this.users = this.users.filter((u) => u.username !== username);
      } catch (error) {
        console.error("Erro ao remover utilizador:", error);
        throw error;
      }
    },

    // 6. HISTÓRICO DE UTILIZADOR (GET /api/utilizadores/{username}/historico)
    async fetchUserHistory(username) {
      const authStore = useAuthStore();
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        const logs = await $fetch(`${api}/utilizadores/${username}/historico`, {
          method: "GET",
          headers: {
            Authorization: `Bearer ${authStore.token}`,
          },
        });
        return logs;
      } catch (error) {
        console.error(`Erro ao carregar histórico de ${username}:`, error);
        throw error;
      }
    },

    // 7. UPLOAD FOTO (ADMIN)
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
          // Nota: Não definir Content-Type manual com FormData!
          body: formData,
        });

        await this.fetchUsers();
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

        await this.fetchUsers();
        return result;
      } catch (error) {
        console.error("Erro na importação CSV:", error);
        throw error;
      }
    },

    // --- 9. MUDAR ROLE (NOVO - FASE 2, PASSO 5) ---
    async changeRole(username, newRole) {
      const authStore = useAuthStore();
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        // Enviar o UserRoleDTO como JSON
        await $fetch(`${api}/utilizadores/${username}/role`, {
          method: "PATCH",
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${authStore.token}`,
          },
          body: { username: username, role: newRole },
        });

        // Atualização Local (Reatividade)
        // Encontramos o utilizador na lista em memória e atualizamos a role
        const index = this.users.findIndex((u) => u.username === username);
        if (index !== -1) {
          // Criamos um novo objeto com os dados antigos + nova role
          // Isto dispara a atualização da UI no Vue
          this.users[index] = { ...this.users[index], role: newRole };
        }
      } catch (error) {
        console.error(`Erro ao alterar role de ${username}:`, error);
        throw error;
      }
    },
    // ----------------------------------------------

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