// https://nuxt.com/docs/api/configuration/nuxt-config
export default defineNuxtConfig({
  ssr: false, 

  compatibilityDate: '2024-11-01', // Data recente para garantir compatibilidade
  devtools: { enabled: true },

  runtimeConfig: {
    public: {
      // Ajusta o URL se o teu backend estiver noutra porta ou contexto
      apiBase: 'http://localhost:8080/backend_projeto2526/api'
    }
  },

  // 1. Módulos: Apenas o Pinia é essencial. 
  // REMOVIDO: '@nuxt/ui' (porque isso é Tailwind e conflituaria com o Bootstrap)
  modules: ['@pinia/nuxt'],

  // 2. CSS Global (Opcional, para os teus ajustes manuais)
  css: ['~/assets/css/main.css'],

  // 3. Configuração do Bootstrap 5 via CDN (A forma mais limpa segundo a Ficha 2)
  app: {
    head: {
      title: 'Gestão de Publicações Científicas',
      meta: [
        { charset: 'utf-8' },
        { name: 'viewport', content: 'width=device-width, initial-scale=1' }
      ],
      // Importar CSS do Bootstrap
      link: [
        { 
          rel: 'stylesheet', 
          href: 'https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css',
          integrity: 'sha384-T3c6CoIi6uLrA9TneNEoa7RxnatzjcDSCmG1MXxSR1GAsXEV/Dwwykc2MPK8M2HN',
          crossorigin: 'anonymous'
        },
        // Importar Ícones do Bootstrap (usámos <i class="bi ..."> no código)
        {
          rel: 'stylesheet',
          href: 'https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css'
        }
      ],
      // Importar JS do Bootstrap (para Dropdowns, Modais e Navbar Mobile funcionarem)
      script: [
        {
          src: 'https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js',
          integrity: 'sha384-C6RzsynM9kWDrMNeT87bh95OGNyZPhcTNXj1NW7RuBCsyN/o0jlpcV8Qyq46cDfL',
          crossorigin: 'anonymous',
          tagPosition: 'bodyClose' // Importante: Carregar no fim do body para não bloquear a página
        }
      ]
    }
  }
})