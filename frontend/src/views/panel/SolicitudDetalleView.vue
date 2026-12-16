<script setup>
import { ref, reactive, onMounted } from 'vue'
import api from '../../services/api'
import { ETIQUETAS, ESTADOS_PANEL } from '../../utils/estados'

const props = defineProps({ id: String })
const s = ref(null)
const error = ref('')
const msg = ref('')

const cot = reactive({ monto: null, materialesDefinidos: '', fechaEstimadaEntrega: '' })
const cambio = reactive({ estado: '', observacion: '', requiereInstalacion: false })

const CONCLUIDOS = ['ENTREGADA', 'RECHAZADA', 'CANCELADA']

function fmt(f) {
  return new Date(f).toLocaleString('es-BO')
}

async function cargar() {
  try {
    const { data } = await api.get(`/panel/solicitudes/${props.id}`)
    s.value = data
  } catch (e) {
    error.value = 'No se pudo cargar la solicitud.'
  }
}

async function cotizar() {
  error.value = ''
  msg.value = ''
  try {
    const { data } = await api.post(`/panel/solicitudes/${props.id}/cotizaciones`, {
      monto: cot.monto,
      materialesDefinidos: cot.materialesDefinidos || null,
      fechaEstimadaEntrega: cot.fechaEstimadaEntrega || null,
    })
    s.value = data
    msg.value = 'Cotización registrada.'
    cot.monto = null
    cot.materialesDefinidos = ''
    cot.fechaEstimadaEntrega = ''
  } catch (e) {
    error.value = e.response?.data?.message || 'No se pudo registrar la cotización.'
  }
}

async function cambiarEstado() {
  error.value = ''
  msg.value = ''
  try {
    const { data } = await api.put(`/panel/solicitudes/${props.id}/estado`, {
      estado: cambio.estado,
      observacion: cambio.observacion || null,
      requiereInstalacion: cambio.requiereInstalacion,
    })
    s.value = data
    msg.value = 'Estado actualizado.'
    cambio.estado = ''
    cambio.observacion = ''
    cambio.requiereInstalacion = false
  } catch (e) {
    error.value = e.response?.data?.message || 'No se pudo cambiar el estado.'
  }
}

onMounted(cargar)
</script>

<template>
  <RouterLink :to="{ name: 'panel' }">← Volver a la bandeja</RouterLink>
  <p v-if="error" class="error">{{ error }}</p>
  <p v-if="msg" class="ok">{{ msg }}</p>

  <div v-if="s" class="pagina">
    <h2>{{ s.codigo }} <span class="estado">{{ ETIQUETAS[s.estado] }}</span></h2>

    <section class="caja">
      <h3>Datos del cliente</h3>
      <p><b>Nombre:</b> {{ s.clienteNombre }}</p>
      <p><b>Teléfono / WhatsApp:</b> {{ s.clienteTelefono }}</p>
      <p><b>Correo:</b> {{ s.clienteCorreo || '—' }}</p>
      <p><b>Dirección:</b> {{ s.clienteDireccion || '—' }}</p>
    </section>

    <section class="caja">
      <h3>Detalle del pedido</h3>
      <p><b>Mueble:</b> {{ s.mueble }} ({{ s.tipo === 'A_MEDIDA' ? 'a medida' : 'modelo estándar' }})</p>
      <p><b>Medidas solicitadas:</b> {{ s.medidasAproximadas || '—' }}</p>
      <p><b>Color:</b> {{ s.color || '—' }}</p>
      <p><b>Acabado:</b> {{ s.acabado || '—' }}</p>
      <p><b>Distribución:</b> {{ s.distribucion || '—' }}</p>
      <p><b>Compartimentos:</b> {{ s.cantidadCompartimentos ?? '—' }}</p>
      <p><b>Puertas:</b> {{ s.tipoPuertas || '—' }}</p>
      <p><b>Accesorios:</b> {{ s.accesorios || '—' }}</p>
      <p><b>Observaciones:</b> {{ s.observaciones || '—' }}</p>
    </section>

    <section class="caja">
      <h3>Cotizaciones</h3>
      <table v-if="s.cotizaciones.length">
        <thead><tr><th>Fecha</th><th>Monto</th><th>Entrega estimada</th><th>Materiales</th><th>Estado</th><th>Por</th></tr></thead>
        <tbody>
          <tr v-for="c in s.cotizaciones" :key="c.id">
            <td>{{ fmt(c.fecha) }}</td>
            <td>{{ c.monto }} Bs</td>
            <td>{{ c.fechaEstimadaEntrega || '—' }}</td>
            <td>{{ c.materialesDefinidos || '—' }}</td>
            <td>{{ c.estado }}</td>
            <td>{{ c.elaboradaPor }}</td>
          </tr>
        </tbody>
      </table>
      <p v-else>Aún no hay cotizaciones.</p>

      <form v-if="!CONCLUIDOS.includes(s.estado)" @submit.prevent="cotizar" class="fila">
        <label>Monto final (Bs) *
          <input v-model.number="cot.monto" type="number" min="1" step="0.01" required /></label>
        <label>Fecha estimada de entrega
          <input v-model="cot.fechaEstimadaEntrega" type="date" /></label>
        <label class="ancho">Materiales y acabados definidos
          <input v-model="cot.materialesDefinidos" /></label>
        <button class="btn">Registrar cotización</button>
      </form>
    </section>

    <section v-if="!CONCLUIDOS.includes(s.estado)" class="caja">
      <h3>Cambiar estado</h3>
      <form @submit.prevent="cambiarEstado" class="fila">
        <label>Nuevo estado
          <select v-model="cambio.estado" required>
            <option value="" disabled>Elegir...</option>
            <option v-for="k in ESTADOS_PANEL" :key="k" :value="k">{{ ETIQUETAS[k] }}</option>
          </select></label>
          <label v-if="cambio.estado === 'ACEPTADA'">
          <input type="checkbox" v-model="cambio.requiereInstalacion" />
          El pedido incluye instalación
        </label>
        <label class="ancho">Observación (llamadas, acuerdos...)
          <input v-model="cambio.observacion" /></label>
        <button class="btn">Actualizar estado</button>
      </form>
    </section>

    <section class="caja">
      <h3>Historial</h3>
      <table>
        <thead><tr><th>Fecha</th><th>Estado</th><th>Observación</th><th>Por</th></tr></thead>
        <tbody>
          <tr v-for="(h, i) in s.historial" :key="i">
            <td>{{ fmt(h.fecha) }}</td>
            <td>{{ ETIQUETAS[h.estado] }}</td>
            <td>{{ h.observacion || '—' }}</td>
            <td>{{ h.por }}</td>
          </tr>
        </tbody>
      </table>
    </section>
  </div>
</template>

<style scoped>
.caja { background: #fff; padding: 1rem 1.25rem; border-radius: 8px; margin: 1rem 0; }
.caja p { margin: .3rem 0; }
.estado { background: #f1e8de; padding: .15rem .6rem; border-radius: 10px; font-size: .9rem; margin-left: .5rem; }
.fila { display: flex; gap: 1rem; align-items: flex-end; flex-wrap: wrap; margin-top: 1rem; }
.fila label { font-size: .9rem; }
.fila input, .fila select { display: block; padding: .45rem; margin-top: .2rem; }
.ancho { flex: 1; min-width: 220px; }
.ancho input { width: 100%; box-sizing: border-box; }
.btn { padding: .5rem 1rem; background: #5b3a1e; color: #fff; border: 0; border-radius: 4px; cursor: pointer; }
table { width: 100%; border-collapse: collapse; }
th, td { text-align: left; padding: .45rem; border-bottom: 1px solid #eee; }
.error { color: #b00020; }
.ok { color: #1b7a3a; }
</style>