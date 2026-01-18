import { useAuthStore } from "~/stores/auth-store"

export default defineNuxtRouteMiddleware((to, from) => {
    const authStore = useAuthStore()

    // 1. Verificar se o user já está autenticado na Store (navegação normal)
    if (authStore.isAuthenticated) {
        return
    }

    // 2. Se não está na store, verificar se tem token no browser (Refresh/F5)
    // Usamos 'import.meta.client' para evitar erros de TypeScript com 'process'
    if (import.meta.client) {
        const token = localStorage.getItem('token')
        
        if (token) {
            // Restaurar o token na store e deixar passar
            authStore.token = token
            // Opcional: Atualizar info do user em background
            // authStore.fetchCurrentUser() 
            return
        }
    }

    // 3. Se não há token em lado nenhum, bloquear e redirecionar
    return navigateTo('/auth/login')
})