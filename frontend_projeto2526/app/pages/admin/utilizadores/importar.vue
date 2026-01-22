<template>
  <div class="container mt-5 mb-5">
    
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h3 class="fw-bold text-dark mb-0">
        <i class="bi bi-file-earmark-arrow-up-fill text-primary me-2"></i>Importar Utilizadores
      </h3>
      <nuxt-link to="/admin/utilizadores" class="btn btn-outline-secondary rounded-pill px-4 shadow-sm">
        <i class="bi bi-arrow-left me-1"></i> Voltar
      </nuxt-link>
    </div>

    <div class="row justify-content-center">
      <div class="col-lg-8">
        
        <div class="card border-0 shadow-lg rounded-4 overflow-hidden mb-4">
          <div class="card-header bg-primary bg-gradient text-white py-3">
            <h5 class="mb-0 fw-bold"><i class="bi bi-cloud-upload me-2"></i>Carregar Ficheiro CSV</h5>
          </div>
          
          <div class="card-body p-4">
            
            <div class="alert alert-info d-flex align-items-start mb-4">
              <i class="bi bi-info-circle-fill fs-5 me-3 mt-1"></i>
              <div>
                <strong>Formato Obrigatório:</strong><br>
                O ficheiro deve ser um <code>.csv</code> separado por ponto e vírgula (;) com a seguinte estrutura:<br>
                <small class="text-muted font-monospace d-block mt-2 p-2 bg-light border rounded">
                  username;password;name;email;role<br>
                  joao.silva;1234;João Silva;joao@leiria.pt;Colaborador
                </small>
              </div>
            </div>

            <form @submit.prevent="submitImport">
              <div class="mb-4">
                <label for="formFile" class="form-label fw-bold text-secondary">Selecione o ficheiro</label>
                <input 
                  class="form-control form-control-lg" 
                  type="file" 
                  id="formFile" 
                  accept=".csv"
                  @change="handleFileUpload"
                  required
                >
              </div>

              <div class="d-grid">
                <button 
                  type="submit" 
                  class="btn btn-primary btn-lg rounded-pill shadow-sm"
                  :disabled="loading || !selectedFile"
                >
                  <span v-if="loading" class="spinner-border spinner-border-sm me-2"></span>
                  <span v-else><i class="bi bi-upload me-2"></i>Processar Importação</span>
                </button>
              </div>
            </form>
          </div>
        </div>

        <transition name="fade">
          <div v-if="importResult" class="card border-0 shadow-sm rounded-4">
            <div class="card-header bg-white py-3 border-bottom">
              <h5 class="mb-0 fw-bold text-dark">Relatório de Importação</h5>
            </div>
            
            <div class="card-body p-4">
              <div class="row text-center mb-4">
                <div class="col-4">
                  <div class="p-3 bg-light rounded-3">
                    <div class="fs-2 fw-bold text-dark">{{ importResult.totalProcessed }}</div>
                    <div class="small text-muted text-uppercase fw-bold">Processados</div>
                  </div>
                </div>
                <div class="col-4">
                  <div class="p-3 bg-success bg-opacity-10 rounded-3">
                    <div class="fs-2 fw-bold text-success">{{ importResult.successCount }}</div>
                    <div class="small text-success text-uppercase fw-bold">Sucessos</div>
                  </div>
                </div>
                <div class="col-4">
                  <div class="p-3 rounded-3" :class="importResult.errorMessages.length > 0 ? 'bg-danger bg-opacity-10' : 'bg-light'">
                    <div class="fs-2 fw-bold" :class="importResult.errorMessages.length > 0 ? 'text-danger' : 'text-muted'">
                      {{ importResult.errorMessages.length }}
                    </div>
                    <div class="small text-uppercase fw-bold" :class="importResult.errorMessages.length > 0 ? 'text-danger' : 'text-muted'">
                      Falhas
                    </div>
                  </div>
                </div>
              </div>

              <div v-if="importResult.errorMessages.length > 0">
                <h6 class="text-danger fw-bold mb-3">
                  <i class="bi bi-exclamation-octagon-fill me-2"></i>Detalhes dos Erros:
                </h6>
                <div class="bg-light border rounded p-3" style="max-height: 250px; overflow-y: auto;">
                  <ul class="list-unstyled mb-0">
                    <li v-for="(error, index) in importResult.errorMessages" :key="index" class="mb-2 text-danger small border-bottom pb-2">
                      <i class="bi bi-x-circle me-2"></i>{{ error }}
                    </li>
                  </ul>
                </div>
              </div>
              
              <div v-else class="alert alert-success d-flex align-items-center mb-0">
                <i class="bi bi-check-circle-fill fs-4 me-3"></i>
                <div>
                  <strong>Sucesso Total!</strong><br>
                  Todos os utilizadores do ficheiro foram importados corretamente.
                </div>
              </div>

            </div>
            <div class="card-footer bg-white py-3 text-end">
                <button @click="resetForm" class="btn btn-outline-secondary btn-sm">
                    Limpar e Importar Outro
                </button>
            </div>
          </div>
        </transition>

      </div>
    </div>
  </div>
</template>

<script setup>
import { useUsersStore } from "~/stores/users-store";
import { useAuthStore } from "~/stores/auth-store";

definePageMeta({ middleware: "auth" });
useHead({ title: 'Importar Utilizadores' });

const usersStore = useUsersStore();
const authStore = useAuthStore();
const router = useRouter();

const loading = ref(false);
const selectedFile = ref(null);
const importResult = ref(null);

onMounted(() => {
  if (!authStore.isAdmin) {
    router.push("/");
  }
});

function handleFileUpload(event) {
  const file = event.target.files[0];
  if (file) {
    selectedFile.value = file;
    // Limpar resultado anterior se escolher novo ficheiro
    importResult.value = null; 
  }
}

async function submitImport() {
  if (!selectedFile.value) return;

  loading.value = true;
  importResult.value = null;

  try {
    // A store devolve o UserImportDTO (total, success, errors)
    const result = await usersStore.importUsersCSV(selectedFile.value);
    importResult.value = result;
    
    // Opcional: Limpar o input de ficheiro
    // document.getElementById('formFile').value = ""; 
    
  } catch (error) {
    console.error(error);
    alert("Ocorreu um erro de comunicação com o servidor.");
  } finally {
    loading.value = false;
  }
}

function resetForm() {
    importResult.value = null;
    selectedFile.value = null;
    document.getElementById('formFile').value = "";
}
</script>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.5s ease, transform 0.5s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(20px);
}
</style>