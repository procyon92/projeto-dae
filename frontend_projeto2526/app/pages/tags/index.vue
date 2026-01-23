<template>
    <div class="container mt-5 mb-5">

        <transition name="fade">
            <div v-if="message" :class="`alert alert-${messageType} alert-dismissible fade show shadow-sm mb-4`"
                role="alert">
                <div class="d-flex align-items-center">
                    <i v-if="messageType === 'success'" class="bi bi-check-circle-fill me-2 fs-5"></i>
                    <i v-else class="bi bi-exclamation-triangle-fill me-2 fs-5"></i>
                    <div><strong>Atenção:</strong> {{ message }}</div>
                </div>
                <button type="button" class="btn-close" @click="message = ''"></button>
            </div>
        </transition>

        <div class="card border-0 shadow-lg rounded-4 overflow-hidden">

            <div class="card-header bg-primary bg-gradient text-white py-3">
                <div class="d-flex justify-content-between align-items-center">

                    <div class="d-flex align-items-center gap-2">
                        <div class="bg-white bg-opacity-25 rounded-circle p-2 d-flex align-items-center justify-content-center"
                            style="width: 40px; height: 40px;">
                            <i class="bi bi-journal-bookmark-fill fs-5"></i>
                        </div>
                        <div>
                            <h5 class="mb-0 fw-bold">Publicações Científicas</h5>
                            <small class="text-white-50">Catálogo e arquivo do Centro de Investigação</small>
                        </div>
                    </div>

                    <nuxt-link to="/tags/criar" class="btn btn-light text-primary fw-bold shadow-sm rounded-pill px-4">
                        <i class="bi bi-plus-circle-fill me-2"></i>Nova
                    </nuxt-link>
                </div>
            </div>

            <div class="card-body p-0">

                <div v-if="loading" class="text-center py-5">
                    <div class="spinner-border text-primary mb-3" role="status"></div>
                    <p class="text-muted">A carregar catálogo de tags...</p>
                </div>

                <div v-else-if="tags.length === 0" class="text-center py-5">
                    <i class="bi bi-folder-x fs-1 text-muted opacity-50"></i>
                    <p class="text-muted mt-2">Não existem tags disponíveis.</p>
                </div>

                <div v-else class="table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="bg-light text-muted small text-uppercase">
                            <tr>
                                <th class="ps-4" style="width: 50px;">#</th>
                                <th>Nome</th>
                                <th></th>
                            </tr>
                        </thead>
                        <tbody class="border-top-0">
                            <tr v-for="tag in tags" :key="tag.id">

                                <td class="ps-4">
                                    <div
                                        class="avatar-circle bg-primary bg-opacity-10 text-primary fw-bold d-flex align-items-center justify-content-center rounded-circle">
                                        {{ tag.id }}
                                    </div>
                                </td>

                                <td>
                                    <div class="fw-bold text-dark">{{ tag.nome }}</div>
                                </td>

                                <!-- <td class="text-end pe-4">
                                    <button class="btn btn-light text-primary fw-bold shadow-sm rounded-pill px-4">
                                        Subscrever
                                    </button>
                                </td> -->

                            </tr>
                        </tbody>
                    </table>
                </div>
            </div>

            <div class="card-footer bg-light border-top text-end py-2">
                <small class="text-muted">Total: <strong>{{ tags.length }}</strong> tags encontradas</small>
            </div>

        </div>
    </div>
</template>

<script setup>
import { useAuthStore } from "~/stores/auth-store";

const authStore = useAuthStore();
const config = useRuntimeConfig();

const tags = ref([]);
const loading = ref(true);
const message = ref("");
const messageType = ref("info");

async function fetchTags() {
    loading.value = true;
    try {
        const data = await $fetch(`${config.public.apiBase}/tags`, {
            headers: { Authorization: `Bearer ${authStore.token}` }
        });
        tags.value = data;
    } catch (e) {
        message.value = "Erro ao carregar a lista de tags.";
        messageType.value = "danger";
    } finally {
        loading.value = false;
    }
}

onMounted(() => {
    fetchTags();
});

</script>

<style scoped>
/* Transição de Fade para Alertas */
.fade-enter-active,
.fade-leave-active {
    transition: opacity 0.5s ease;
}

.fade-enter-from,
.fade-leave-to {
    opacity: 0;
}

/* Hover suave na tabela */
.table-hover tbody tr:hover {
    background-color: rgba(0, 0, 0, 0.02);
}
</style>