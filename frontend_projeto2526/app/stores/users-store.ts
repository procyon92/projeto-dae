import { defineStore } from "pinia";
import { useAuthStore } from "./auth-store";

// 1. Definir a estrutura do Utilizador (igual ao DTO do Java)
// Nota: Em projetos grandes, isto ficaria num ficheiro types/index.ts
export interface User {
  username: string;
  name: string;
  email: string;
  role: string;
  active: boolean;
  password?: string; // Opcional, usado apenas na criação
}

export const useUsersStore = defineStore("users", {
  state: () => ({
    // 2. Casting Explícito: "Isto é uma lista vazia, mas vai conter objetos User"
    users: [] as User[],
  }),

  actions: {
    async fetchUsers() {
      const authStore = useAuthStore();
      const config = useRuntimeConfig();
      const api = config.public.apiBase;

      try {
        // 3. Generic no $fetch: Informa que a API retorna uma lista de Users
        const data = await $fetch<User[]>(`${api}/users`, {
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

    // 5. Atualizar Utilizador (PUT /users/{username})
    async updateUser(userDTO: User) {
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

    // 4. Tipagem do argumento 'userDTO'
    async createUser(userDTO: User) {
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

    // 5. Tipagem do argumento 'username' (string)
    async toggleUserStatus(username: string) {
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

        // Como 'users' agora é User[], o TypeScript sabe que 'u' tem a propriedade 'username'
        const user = this.users.find((u) => u.username === username);
        if (user) {
          user.active = !user.active;
        }
      } catch (error) {
        console.error("Erro ao alterar estado:", error);
        throw error;
      }
    },

    // 6. Tipagem do argumento e retorno
    getUserByUsername(username: string): User | undefined {
      return this.users.find((u) => u.username === username);
    },
  },

  getters: {
    activeUsers: (state) => state.users.filter((u) => u.active),
  },
});
