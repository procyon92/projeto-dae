<template>
  <div class="container mt-5">
    <h2>As Minhas Publicações</h2>
    <hr>

    <div v-if="publicacoes.length === 0" class="alert alert-info">
      Ainda não submeteste nenhuma publicação.
    </div>

    <div v-else class="row">
      <div v-for="pub in publicacoes" :key="pub.id" class="col-md-6 mb-3">
        <div class="card shadow-sm">
          <div class="card-body">
            <h5 class="card-title">{{ pub.titulo }}</h5>
            <p class="card-text text-muted">{{ pub.tipo }} | {{ pub.dataPublicacao }}</p>
            <NuxtLink :to="`/publicacoes/${pub.id}`" class="btn btn-sm btn-primary">
              Ver Detalhes
            </NuxtLink>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
const publicacoes = ref([])

onMounted(async () => {
  const token = localStorage.getItem('auth_token')

  try {
    const response = await fetch('http://localhost:8080/backend_projeto2526/api/publicacoes/me', {
      headers: { 'Authorization': `Bearer ${token}` }
    })

    if (response.ok) {
      publicacoes.value = await response.json()
    }
  } catch (error) {
    console.error("Erro ao carregar publicações pessoais", error)
  }
})
</script>