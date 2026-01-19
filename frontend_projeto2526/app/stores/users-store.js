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
        // CORREÇÃO: /users -> /utilizadores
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
          // Mantemos os campos antigos (como password hash ou id) e sobrepomos os novos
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
          // O backend apenas inverte, por isso invertemos aqui também
          // Se o backend retornasse o novo estado, seria mais seguro usar o retorno
          user.active = !user.active; // Assumindo que o DTO tem o campo 'active'
        }
      } catch (error) {
        console.error("Erro ao alterar estado:", error);
        throw error;
      }
    },

    // 5. REMOVER (DELETE /api/utilizadores/{username})
    // ATENÇÃO: Precisas de implementar o @DELETE no Backend!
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

    getUserByUsername(username) {
      return this.users.find((u) => u.username === username);
    },
  },

  getters: {
    // Nota: O campo na entidade Java chama-se 'active'. 
    // Garante que o UserDTO.java tem: boolean active;
    activeUsers: (state) => state.users.filter((u) => u.active),
  },
});