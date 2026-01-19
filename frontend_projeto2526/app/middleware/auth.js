import { useAuthStore } from "~/stores/auth-store"

export default defineNuxtRouteMiddleware(async (to, from) => {
    const authStore = useAuthStore()

    // 1. REGRA DE OURO DO SSR:
    // O servidor não tem LocalStorage. Se validarmos aqui, falha sempre no F5.
    // Deixamos passar no servidor e o cliente (browser) que trate da segurança logo a seguir.
    if (process.server) return

    // 2. Verificar se já está autenticado na Store (Navegação normal)
    if (authStore.isAuthenticated) {
        return
    }

    // 3. Verificar LocalStorage (Estamos garantidamente no cliente)
    const token = localStorage.getItem('token')

    if (token) {
        // Restaurar o token
        authStore.token = token
        
        // CRUCIAL: Adicionar 'await'. 
        // Temos de esperar que o backend confirme que este token é válido 
        // e devolva o user ANTES de mostrarmos a página protegida.
        try {
            await authStore.fetchCurrentUser()
            return
        } catch (error) {
            // Se o token no disco for inválido ou expirado, limpar tudo
            authStore.logout()
            return navigateTo('/auth/login')
        }
    }

    // 4. Se não há token, bloqueia.
    return navigateTo('/auth/login')
})