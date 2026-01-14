import { defineStore } from 'pinia'

// 1. Definição da Interface do Utilizador (Baseado no UserDTO do Java)
interface User {
  username: string;
  name: string;
  email: string;
  role: string;
  active: boolean;
}

// 2. Definição do Estado da Store
interface AuthState {
  token: string | null;
  user: User | null;
}

export const useAuthStore = defineStore('auth', {
  // Tipagem explícita do State
  state: (): AuthState => ({
    token: null,
    user: null, 
  }),

  getters: {
    isAuthenticated: (state) => !!state.token,
    // O '?' (Optional Chaining) evita erro se user for null
    isAdmin: (state) => state.user?.role === 'Administrator' || state.user?.role === 'Administrador',
  },

  actions: {
    // 3. Tipar os parâmetros de entrada (string)
    async login(username: string, password: string) {
      const config = useRuntimeConfig()
      const api = config.public.apiBase

      try {
        // 4. Usar Generic <string> no $fetch para dizer que a resposta é texto (o token)
        const response = await $fetch<string>(`${api}/auth/login`, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: { username, password }
        })

        this.token = response 
        
        // Verifica se o token existe antes de guardar
        if (this.token) {
          localStorage.setItem('token', this.token)
        }

        await this.fetchCurrentUser()

      } catch (error) {
        console.error('Erro no login:', error)
        throw error
      }
    },

    async fetchCurrentUser() {
      const config = useRuntimeConfig()
      const api = config.public.apiBase
      
      try {
        // 5. Usar Generic <User> para dizer que a resposta é um objeto User
        const userProfile = await $fetch<User>(`${api}/users/me`, {
          headers: {
            Authorization: `Bearer ${this.token}`
          }
        })
        this.user = userProfile

      } catch (error) {
        this.logout() 
      }
    },

    logout() {
      this.token = null
      this.user = null
      localStorage.removeItem('token')
      navigateTo('/auth/login')
    },

    checkAuth() {
      // 6. Substituição correta para Nuxt 3 / Vite
      if (import.meta.client) {
        const storedToken = localStorage.getItem('token')
        if (storedToken) {
          this.token = storedToken
          this.fetchCurrentUser()
        }
      }
    }
  }
})