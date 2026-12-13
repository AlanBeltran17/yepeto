<script setup>
import { ref, reactive, onMounted } from 'vue'
import api from '../../services/api'
import { ETIQUETAS } from '../../utils/estados'

const ETAPAS_TALLER = ['Corte', 'Canteado', 'Perforado', 'Armado', 'Acabado', 'Control final']

const pedidos = ref([])
const ficha = ref(null)
const error = ref('')
const msg = ref('')
const avance = reactive({ etapa: 'Corte', porcentaje: 0, observaciones: '' })

function fmt(f) {
  return new Date(f).toLocaleString('es-BO')
}

async function cargarLista() {
  try {
    const { data } = await api.get('/fabricacion/pedidos')
    pedidos.value = data
  } catch (e) {
    error.value = 'No se pudo cargar la lista de pedidos.'
  }
}

async function abrir(id) {
  error.value = ''
  msg.value = ''
  try {
    const { data } = await api.get(`/fabricacion/pedidos/${id}`)
    ficha.value = data
    avance.porcentaje = data.porcentaje ?? 0
  } catch (e) {
    error.value = 'No se pudo abrir la ficha.'
  }
}

async function registrar() {
  error.value = ''
  msg.value = ''
  try {
    const { data } = await api.post(`/fabricacion/pedidos/${ficha.value.pedidoId}/avances`, {
      etapa: avance.etapa,
      porcentaje: avance.porcentaje,
      observaciones: avance.observaciones || null,
    })
    ficha.value = data
    avance.observaciones = ''
    msg.value = 'Avance registrado.'
    cargarLista()
  } catch (e) {
    error.value = e.response?.data?.message || 'No se pudo registrar el avance.'
  }
}

async function terminar() {
  error.value = ''
  msg.value = ''
  try {
    await api.post(`/fabricacion/pedidos/${ficha.value.pedidoId}/terminar`)
    ficha.value = null
    msg.value = 'Mueble marcado como terminado.'
    cargarLista()
  } catch (e) {
    error.value = e.response?.data?.message || 'No se pudo marcar como terminado.'
  }
}

onMounted(cargarLista)
</script>

<template>
  <h2>Pedidos aceptados para fabricación</h2>
  <p v-if="error" class="error">{{ error }}</p>
  <p v-if="msg" class="ok">{{ msg }}</p>

  <table v-if="pedidos.length">
    <thead><tr><th>Código</th><th>Mueble</th><th>Fecha límite</th><th>Estado</th><th>Avance</th><th></th></tr></thead>
    <tbody>
      <tr v-for="p in pedidos" :key="p.pedidoId">
        <td><b>{{ p.codigo }}</b></td>
        <td>{{ p.mueble }}</td>
        <td>{{ p.fechaLimite || '—' }}</td>
        <td>{{ ETIQUETAS[p.estado] }}</td>
        <td>{{ p.avance ?? 0 }}%</td>
        <td><button class="btn" @click="abrir(p.pedidoId)">Abrir ficha</button></td>
      </tr>
    </tbody>
  </table>
  <p v-else>No hay pedidos pendientes de fabricación.</p>

  <section v-if="ficha" class="caja">
    <h3>Ficha de fabricación · {{ ficha.codigo }}</h3>
    <p><b>Mueble:</b> {{ ficha.mueble }}</p>
    <p><b>Fecha límite:</b> {{ ficha.fechaLimite || '—' }}</p>
    <p><b>Medidas:</b> {{ ficha.medidas || '—' }}</p>
    <p><b>Color:</b> {{ ficha.color || '—' }}</p>
    <p><b>Acabado:</b> {{ ficha.acabado || '—' }}</p>
    <p><b>Materiales definidos:</b> {{ ficha.materiales || '—' }}</p>
    <p><b>Distribución:</b> {{ ficha.distribucion || '—' }}</p>
    <p><b>Compartimentos:</b> {{ ficha.compartimentos ?? '—' }}</p>
    <p><b>Puertas:</b> {{ ficha.tipoPuertas || '—' }}</p>
    <p><b>Accesorios:</b> {{ ficha.accesorios || '—' }}</p>
    <p><b>Observaciones:</b> {{ ficha.observaciones || '—' }}</p>

    <h4>Registro de avance</h4>
    <form @submit.prevent="registrar" class="fila">
      <label>Etapa
        <select v-model="avance.etapa">
          <option v-for="e in ETAPAS_TALLER" :key="e" :value="e">{{ e }}</option>
        </select></label>
      <label>Porcentaje de avance
        <input v-model.number="avance.porcentaje" type="number" min="0" max="100" required /></label>
      <label class="ancho">Observaciones o imprevistos
        <input v-model="avance.observaciones" /></label>
      <button class="btn">Registrar avance</button>
      <button class="btn verde" type="button" @click="terminar">Marcar como terminado</button>
    </form>

    <h4>Avances registrados</h4>
    <table v-if="ficha.avances.length">
      <thead><tr><th>Fecha</th><th>Etapa</th><th>%</th><th>Observaciones</th><th>Por</th></tr></thead>
      <tbody>
        <tr v-for="(a, i) in ficha.avances" :key="i">
          <td>{{ fmt(a.fecha) }}</td><td>{{ a.etapa }}</td><td>{{ a.porcentaje }}</td>
          <td>{{ a.observaciones || '—' }}</td><td>{{ a.por }}</td>
        </tr>
      </tbody>
    </table>
    <p v-else>Aún no hay avances.</p>
  </section>
</template>

<style scoped>
.caja { background: #fff; padding: 1rem 1.25rem; border-radius: 8px; margin: 1rem 0; }
.caja p { margin: .3rem 0; }
.fila { display: flex; gap: 1rem; align-items: flex-end; flex-wrap: wrap; margin: 1rem 0; }
.fila label { font-size: .9rem; }
.fila input, .fila select { display: block; padding: .45rem; margin-top: .2rem; }
.ancho { flex: 1; min-width: 220px; }
.ancho input { width: 100%; box-sizing: border-box; }
.btn { padding: .5rem 1rem; background: #5b3a1e; color: #fff; border: 0; border-radius: 4px; cursor: pointer; }
.btn.verde { background: #1b7a3a; }
table { width: 100%; background: #fff; border-collapse: collapse; }
th, td { text-align: left; padding: .45rem; border-bottom: 1px solid #eee; }
.error { color: #b00020; }
.ok { color: #1b7a3a; }
</style>