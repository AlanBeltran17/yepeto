<script setup>
import { ref, onMounted } from 'vue'
import api from '../../services/api'
import { ETIQUETAS } from '../../utils/estados'

const solicitudes = ref([])
const estado = ref('')
const q = ref('')
const cargando = ref(false)
const error = ref('')

async function cargar() {
  cargando.value = true
  error.value = ''
  try {
    const { data } = await api.get('/panel/solicitudes', {
      params: { estado: estado.value || undefined, q: q.value || undefined },
    })
    solicitudes.value = data
  } catch (e) {
    error.value = 'No se pudo cargar la bandeja.'
  } finally {
    cargando.value = false
  }
}

function fmt(f) {
  return new Date(f).toLocaleString('es-BO')
}

onMounted(cargar)
</script>

<template>
  <h2>Bandeja de solicitudes</h2>

  <div class="filtros">
    <label>Estado
      <select v-model="estado" @change="cargar">
        <option value="">Todos</option>
        <option v-for="(txt, k) in ETIQUETAS" :key="k" :value="k">{{ txt }}</option>
      </select>
    </label>
    <label>Buscar cliente
      <input v-model="q" placeholder="Nombre, teléfono o código" @keyup.enter="cargar" />
    </label>
    <button class="btn" @click="cargar">Filtrar</button>
  </div>

  <p v-if="error" class="error">{{ error }}</p>
  <p v-if="cargando">Cargando...</p>

  <table v-if="solicitudes.length">
    <thead>
      <tr><th>Código</th><th>Cliente</th><th>Teléfono</th><th>Mueble</th><th>Fecha</th><th>Estado</th><th></th></tr>
    </thead>
    <tbody>
      <tr v-for="s in solicitudes" :key="s.id">
        <td><b>{{ s.codigo }}</b></td>
        <td>{{ s.cliente }}</td>
        <td>{{ s.telefono }}</td>
        <td>{{ s.mueble }}</td>
        <td>{{ fmt(s.fecha) }}</td>
        <td><span class="estado">{{ ETIQUETAS[s.estado] }}</span></td>
        <td><RouterLink :to="{ name: 'panel-solicitud', params: { id: s.id } }">Abrir</RouterLink></td>
      </tr>
    </tbody>
  </table>
  <p v-else-if="!cargando && !error">No hay solicitudes con ese filtro.</p>
</template>

<style scoped>
.filtros { display: flex; gap: 1rem; align-items: flex-end; flex-wrap: wrap; margin-bottom: 1rem; }
label { font-size: .9rem; }
select, input { display: block; padding: .45rem; margin-top: .2rem; }
.btn { padding: .5rem 1rem; background: #5b3a1e; color: #fff; border: 0; border-radius: 4px; cursor: pointer; }
table { width: 100%; background: #fff; border-collapse: collapse; border-radius: 8px; overflow: hidden; }
th, td { text-align: left; padding: .6rem; border-bottom: 1px solid #eee; }
.estado { background: #f1e8de; padding: .15rem .6rem; border-radius: 10px; font-size: .85rem; }
.error { color: #b00020; }
</style>