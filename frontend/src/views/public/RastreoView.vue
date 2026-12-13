<script setup>
import { ref, onMounted } from 'vue'
import api from '../../services/api'
import { ETAPAS, ETIQUETAS } from '../../utils/estados'
import { obtenerCodigos } from '../../utils/misSolicitudes'

const recientes = ref(obtenerCodigos())
const props = defineProps({ codigo: String })
const entrada = ref(props.codigo || '')
const datos = ref(null)
const error = ref('')
const cargando = ref(false)

async function consultar() {
  if (!entrada.value.trim()) return
  error.value = ''
  datos.value = null
  cargando.value = true
  try {
    const { data } = await api.get(`/solicitudes/seguimiento/${entrada.value.trim()}`)
    datos.value = data
  } catch (e) {
    error.value = e.response?.status === 404
      ? 'No encontramos una solicitud con ese código.'
      : 'No se pudo consultar. Inténtalo más tarde.'
  } finally {
    cargando.value = false
  }
}

function usar(c) {
  entrada.value = c
  consultar()
}

function fmt(f) {
  return new Date(f).toLocaleString('es-BO')
}

onMounted(() => { if (props.codigo) consultar() })
</script>

<template>
  <h2>Rastrear mi pedido</h2>
  <div class="buscar">
    <input v-model="entrada" placeholder="Código (ej. YEP-7K3Q9X)" @keyup.enter="consultar" />
    <button class="btn" @click="consultar" :disabled="cargando">Consultar</button>
  </div>

  <div v-if="recientes.length" class="recientes">
    <p>Tus solicitudes en este dispositivo:</p>
    <button v-for="r in recientes" :key="r.codigo" class="chip" @click="usar(r.codigo)">
      {{ r.codigo }} · {{ r.mueble }}
    </button>
  </div>

  <p v-if="error" class="error">{{ error }}</p>

  <section v-if="datos" class="resultado">
    <p><b>Mueble:</b> {{ datos.mueble }}</p>
    <p><b>Estado actual:</b> {{ ETIQUETAS[datos.estado] }}</p>

    <ol class="linea">
      <li v-for="(e, i) in ETAPAS" :key="e"
          :class="{ hecho: ETAPAS.indexOf(datos.estado) >= i }">
        {{ i + 1 }}. {{ ETIQUETAS[e] }}
      </li>
    </ol>

    <h3>Historial</h3>
    <table>
      <thead><tr><th>Fecha</th><th>Estado</th><th>Observación</th></tr></thead>
      <tbody>
        <tr v-for="(h, i) in datos.historial" :key="i">
          <td>{{ fmt(h.fecha) }}</td>
          <td>{{ ETIQUETAS[h.estado] }}</td>
          <td>{{ h.observacion }}</td>
        </tr>
      </tbody>
    </table>
  </section>
</template>

<style scoped>
.buscar { display: flex; gap: .5rem; margin-bottom: 1rem; }
.buscar input { padding: .5rem; flex: 1; max-width: 320px; }
.btn { padding: .5rem 1rem; background: #5b3a1e; color: #fff; border: 0; border-radius: 4px; cursor: pointer; }
.resultado { background: #fff; padding: 1.25rem; border-radius: 8px; }
.linea { display: flex; flex-wrap: wrap; gap: .5rem; list-style: none; padding: 0; }
.linea li { padding: .3rem .6rem; border-radius: 12px; background: #e5e5e5; color: #777; font-size: .85rem; }
.linea li.hecho { background: #5b3a1e; color: #fff; }
table { width: 100%; border-collapse: collapse; }
th, td { text-align: left; padding: .4rem; border-bottom: 1px solid #eee; }
.error { color: #b00020; }
.recientes { margin-bottom: 1rem; }
.chip { margin: 0 .5rem .5rem 0; padding: .3rem .7rem; border: 1px solid #5b3a1e;
        background: #fff; color: #5b3a1e; border-radius: 14px; cursor: pointer; }
</style>