<template>
  <div class="container mt-5 d-flex justify-content-center">
    <div class="card p-4 shadow-sm" style="width: 400px;">
      <h3 class="text-center mb-4">Login Centro Inv.</h3>
      <form @submit.prevent="handleLogin">
        <div class="mb-3">
          <label class="form-label">Username</label>
          <input v-model="user.username" type="text" class="form-control" required>
        </div>
        <div class="mb-3">
          <label class="form-label">Password</label>
          <input v-model="user.password" type="password" class="form-control" required>
        </div>
        <button type="submit" class="btn btn-primary w-100">Entrar</button>
      </form>
    </div>
  </div>
</template>

<script setup>
const user = ref({ username: '', password: '' })
const router = useRouter()

async function handleLogin() {
  try {
    const response = await fetch('http://localhost:8080/backend_projeto2526/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(user.value)
    })

    if (response.ok) {
      const token = await response.text() // O teu login devolve o token como texto puro
      localStorage.setItem('auth_token', token.trim())
      router.push('/') // Vai para a lista de publicações
    } else {
      alert('Login inválido!')
    }
  } catch (error) {
    alert('Erro ao ligar ao servidor')
  }
}
</script>