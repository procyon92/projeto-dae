<template>
  <div>
    <div class="p-5 mb-4 bg-light rounded-3 border shadow-sm">
      <div class="container-fluid py-3">
        <h1 class="display-5 fw-bold text-dark">
          <i class="bi bi-lightbulb text-warning me-2"></i>Investigação & Inovação
        </h1>
        <p class="col-md-10 fs-4 text-muted">
          Bem-vindo à Plataforma de Gestão de Publicações Científicas do 
          <strong>Centro de Investigação e Desenvolvimento XYZ</strong>. 
          Aceda, partilhe e colabore em artigos, teses, datasets e muito mais.
        </p>
        
        <div class="mt-4">
          <div v-if="!authStore.isAuthenticated">
            <nuxt-link to="/auth/login" class="btn btn-primary btn-lg me-2">
              <i class="bi bi-box-arrow-in-right me-2"></i>Entrar na Plataforma
            </nuxt-link>
            
            <div class="form-text mt-3 text-muted">
              <i class="bi bi-info-circle me-1"></i>
              O acesso é restrito a membros do Centro. Se não possui credenciais, contacte o Administrador.
            </div>
          </div>

          <div v-else>
            <p class="fs-5 text-success">
              <i class="bi bi-check-circle-fill me-1"></i> Olá, {{ authStore.user?.name || 'Membro' }}!
            </p>
            <div class="d-flex gap-2 flex-wrap">
              <nuxt-link v-if="authStore.isAdmin" to="/admin/utilizadores" class="btn btn-primary btn-lg">
                <i class="bi bi-gear-fill me-2"></i>Painel de Administração
              </nuxt-link>

              <nuxt-link v-else to="/publicacoes" class="btn btn-primary btn-lg">
                <i class="bi bi-search me-2"></i>Explorar Publicações
              </nuxt-link>
              
              <nuxt-link v-if="!authStore.isAdmin" to="/publicacoes/criar" class="btn btn-outline-dark btn-lg">
                <i class="bi bi-cloud-upload me-2"></i>Nova Submissão
              </nuxt-link>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="row align-items-md-stretch">
      
      <div class="col-md-6 mb-4">
        <div class="h-100 p-5 text-white bg-dark rounded-3 shadow-sm">
          
          <div v-if="authStore.isAdmin">
            <h2><i class="bi bi-shield-lock me-2"></i>Gestão do Sistema</h2>
            <p>
              Área reservada para gestão de utilizadores, validação de contas e 
              configuração de permissões. Consulte os registos de atividade e 
              mantenha a segurança da plataforma.
            </p>
            <nuxt-link to="/admin/utilizadores" class="btn btn-outline-light mt-3">
              Gerir Utilizadores
            </nuxt-link>
          </div>

          <div v-else>
            <h2><i class="bi bi-collection me-2"></i>Repositório Científico</h2>
            <p>
              O nosso catálogo inclui artigos revistos por pares, relatórios técnicos 
              e patentes. Utilize filtros avançados por área científica ou tags personalizadas.
            </p>
            
            <div v-if="authStore.isAuthenticated">
              <nuxt-link to="/publicacoes" class="btn btn-outline-light mt-3">
                Ver Catálogo
              </nuxt-link>
            </div>
            
            <div v-else>
              <hr class="border-secondary">
              <span class="text-white-50 fst-italic">
                <i class="bi bi-lock-fill me-1"></i> Autenticação necessária para aceder.
              </span>
            </div>
          </div>

        </div>
      </div>

      <div class="col-md-6 mb-4">
        <div class="h-100 p-5 bg-white border rounded-3 shadow-sm">
          <h2 class="text-dark"><i class="bi bi-people me-2"></i>Colaboração Ativa</h2>
          <p>
            Enriqueça a base de conhecimento do Centro. Adicione classificações, 
            comentários críticos e resumos automáticos via IA às publicações existentes.
          </p>
          
          <div v-if="authStore.isAuthenticated">
            <nuxt-link to="/perfil" class="btn btn-outline-primary mt-3">
              Gerir as minhas Tags
            </nuxt-link>
          </div>
          
          <div v-else>
             <hr class="border-muted">
             <span class="text-muted fst-italic">
                <i class="bi bi-lock-fill me-1"></i> Autenticação necessária para aceder.
             </span>
          </div>
        </div>
      </div>
    </div>

    <div class="row text-center py-4 border-top">
      <div class="col-md-4">
        <h3 class="fw-bold text-primary">Ciência de Dados</h3>
        <span class="text-muted">Área em Destaque</span>
      </div>
      <div class="col-md-4">
        <h3 class="fw-bold text-primary">Projeto X & Y</h3>
        <span class="text-muted">Projetos Ativos</span>
      </div>
      <div class="col-md-4">
        <h3 class="fw-bold text-primary">Acesso Seguro</h3>
        <span class="text-muted">Conteúdo Confidencial Protegido</span>
      </div>
    </div>
  </div>
</template>

<script setup>
// Importar a store
import { useAuthStore } from "~/stores/auth-store";

const authStore = useAuthStore();

// Metadados da página
useHead({
  title: 'Início - Plataforma de Publicações'
});

// NOTA: A lógica isAdmin agora vem diretamente do authStore, 
// o que torna este componente muito mais limpo.
</script>

<style scoped>
.text-justify {
  text-align: justify;
}
</style>