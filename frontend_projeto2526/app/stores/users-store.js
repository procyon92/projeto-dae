import { defineStore } from "pinia";
import { useAuthStore } from "./auth-store";

export const useUsersStore = defineStore("users", {
  state: () => ({
    // Removemos o 'as User[]'
    users: [],
  }),

  actions: {
    async fetchUsers() {
      const authStore = useAuthStore();
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        // Removemos o genérico <User[]>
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

    // Removemos a tipagem (userDTO: User)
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

        // Atualizar o estado local (reatividade imediata)
        const index = this.users.findIndex(
          (u) => u.username === userDTO.username
        );
        if (index !== -1) {
          // Mantém o role e active originais se a API não os devolver, atualiza o resto
          this.users[index] = { ...this.users[index], ...userDTO };
        }
      } catch (error) {
        throw error;
      }
    },

    // Removemos a tipagem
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

        await this.fetchUsers();
      } catch (error) {
        throw error;
      }
    },

    // Removemos a tipagem (username: string)
    async toggleUserStatus(username) {
      const authStore = useAuthStore();
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        await $fetch(`${api}/users/${username}/status`, {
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

    // Removemos a tipagem e o retorno explícito
    getUserByUsername(username) {
      return this.users.find((u) => u.username === username);
    },
  },

  getters: {
    activeUsers: (state) => state.users.filter((u) => u.active),
  },
});