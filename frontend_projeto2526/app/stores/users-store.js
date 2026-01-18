import { defineStore } from "pinia";
import { useAuthStore } from "./auth-store";

export const useUsersStore = defineStore("users", {
  state: () => ({
    users: [],
  }),

  actions: {
    // 1. LISTAR (GET /api/users)
    async fetchUsers() {
      const authStore = useAuthStore();
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        const data = await $fetch(`${api}/users`, {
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

    // 2. CRIAR (POST /api/users)
    async createUser(userDTO) {
      const authStore = useAuthStore();
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        await $fetch(`${api}/users`, {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${authStore.token}`,
          },
          body: userDTO,
        });

        // Recarrega a lista para garantir que temos o ID/dados corretos do backend
        await this.fetchUsers();
      } catch (error) {
        throw error;
      }
    },

    // 3. ATUALIZAR (PUT /api/users/{username})
    async updateUser(userDTO) {
      const authStore = useAuthStore();
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        await $fetch(`${api}/users/${userDTO.username}`, {
          method: "PUT",
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${authStore.token}`,
          },
          body: userDTO,
        });

        // Otimização: Atualiza o estado local sem ir ao servidor outra vez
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

    // 4. BLOQUEAR/DESBLOQUEAR (POST /api/users/{username}/status)
    // Nota: Confirma se no teu Backend Jakarta EE o endpoint é POST ou PATCH
    async toggleUserStatus(username) {
      const authStore = useAuthStore();
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        // Envia o pedido para inverter o estado
        await $fetch(`${api}/users/${username}/status`, {
          method: "POST", // ou PATCH, dependendo do teu backend
          headers: {
            Authorization: `Bearer ${authStore.token}`,
          },
        });

        // Atualização Otimista da UI
        const user = this.users.find((u) => u.username === username);
        if (user) {
          user.active = !user.active;
        }
      } catch (error) {
        console.error("Erro ao alterar estado:", error);
        throw error;
      }
    },

    // 5. REMOVER / SOFT DELETE (DELETE /api/users/{username})
    // --- ESTA ERA A AÇÃO EM FALTA ---
    async deleteUser(username) {
      const authStore = useAuthStore();
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        await $fetch(`${api}/users/${username}`, {
          method: "DELETE",
          headers: {
            Authorization: `Bearer ${authStore.token}`,
          },
        });

        // Remove o utilizador da lista local
        this.users = this.users.filter((u) => u.username !== username);
      } catch (error) {
        console.error("Erro ao remover utilizador:", error);
        throw error;
      }
    },

    // Helper: Buscar utilizador localmente (útil para o ecrã de Edição)
    getUserByUsername(username) {
      return this.users.find((u) => u.username === username);
    },
  },

  getters: {
    activeUsers: (state) => state.users.filter((u) => u.active),
  },
});