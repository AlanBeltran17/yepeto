<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '../../services/api'
import { ETIQUETAS } from '../../utils/estados'

const items = ref([])
const estado = ref('CONCLUIDOS')
const desde = ref('')
const hasta = ref('')
const q = ref('')
const cargando = ref(false)
const error = ref('')

const entregadas = computed(() => items.value.filter((i) => i.estado === 'ENTREGADA'))
const totalEntregado = computed(() =>
  entregadas.value.reduce((suma, i) => suma + (Number(i.monto) || 0), 0))

function fmt(f) {
  return new Date(f).toLocaleDateString('es-BO')
}

async function cargar() {
  cargando.value = true
  error.value = ''
  try {
    const { data } = await api.get('/panel/historial', {
      params: {
        estado: estado.value,
        desde: desde.value || undefined,
        hasta: hasta.value || undefined,
        q: q.value || undefined,
      },
    })
    items.value = data
  } catch (e) {
    error.value = 'No se pudo cargar el historial.'
  } finally {
    cargando.value = false
  }
}

function limpiar() {
  estado.value = 'CONCLUIDOS'
  desde.value = ''
  hasta.value = ''
  q.value = ''
  cargar()
}

onMounted(cargar)
</script>

<template>
  <h2>Historial de solicitudes y trabajos</h2>

  <div class="filtros">
    <label>Mostrar
      <select v-model="estado" @change="cargar">
        <option value="CONCLUIDOS">Concluidos</option>
        <option value="ENTREGADA">Solo entregados</option>
        <option value="RECHAZADA">Solo rechazados</option>
        <option value="CANCELADA">Solo cancelados</option>
        <option value="TODAS">Todas las solicitudes</option>
      </select></label>
    <label>Desde <input v-model="desde" type="date" /></label>
    <label>Hasta <input v-model="hasta" type="date" /></label>
    <label>Cliente o código
      <input v-model="q" placeholder="Nombre, teléfono o código" @keyup.enter="cargar" /></label>
    <button class="btn" @click="cargar">Filtrar</button>
    <button class="btn gris" @click="limpiar">Limpiar</button>
  </div>

  <p v-if="error" class="error">{{ error }}</p>
  <p v-if="cargando">Cargando...</p>

  <p v-if="items.length" class="resumen">
    {{ items.length }} registro(s) · {{ entregadas.length }} entregado(s) ·
    Monto cotizado de lo entregado: <b>{{ totalEntregado.toFixed(2) }} Bs</b>
  </p>

  <table v-if="items.length">
    <thead>
      <tr>
        <th>Código</th><th>Cliente</th><th>Teléfono</th><th>Mueble</th>
        <th>Registro</th><th>Cierre</th><th>Estado</th><th>Monto</th><th></th>
      </tr>
    </thead>
    <tbody>
      <tr v-for="i in items" :key="i.id">
        <td><b>{{ i.codigo }}</b></td>
        <td>{{ i.cliente }}</td>
        <td>{{ i.telefono }}</td>
        <td>{{ i.mueble }}</td>
        <td>{{ fmt(i.fechaRegistro) }}</td>
        <td>{{ fmt(i.fechaCierre) }}</td>
        <td><span class="estado">{{ ETIQUETAS[i.estado] }}</span></td>
        <td>{{ i.monto != null ? i.monto + ' Bs' : '—' }}</td>
        <td><RouterLink :to="{ name: 'panel-solicitud', params: { id: i.id } }">Ver detalle</RouterLink></td>
      </tr>
    </tbody>
  </table>
  <p v-else-if="!cargando && !error">No hay registros con ese filtro.</p>
</template>

<style scoped>
.filtros { display: flex; gap: 1rem; align-items: flex-end; flex-wrap: wrap; margin-bottom: 1rem; }
label { font-size: .9rem; }
input, select { display: block; padding: .45rem; margin-top: .2rem; }
.btn { padding: .5rem 1rem; background: #5b3a1e; color: #fff; border: 0; border-radius: 4px; cursor: pointer; }
.btn.gris { background: #777; }
.resumen { background: #fff; padding: .6rem .9rem; border-radius: 6px; }
table { width: 100%; background: #fff; border-collapse: collapse; border-radius: 8px; overflow: hidden; }
th, td { text-align: left; padding: .5rem; border-bottom: 1px solid #eee; }
.estado { background: #f1e8de; padding: .15rem .6rem; border-radius: 10px; font-size: .85rem; }
.error { color: #b00020; }
</style>