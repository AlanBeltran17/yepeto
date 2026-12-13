<script setup>
import { ref, reactive, onMounted } from 'vue'
import api from '../../services/api'
import { ETIQUETAS } from '../../utils/estados'

const pedidos = ref([])
const ficha = ref(null)
const error = ref('')
const msg = ref('')
const prog = reactive({ fechaProgramada: '', horario: '', direccion: '' })
const conf = reactive({ conformidadCliente: false, observaciones: '' })

async function cargarLista() {
  try {
    const { data } = await api.get('/instalacion/pedidos')
    pedidos.value = data
  } catch (e) {
    error.value = 'No se pudo cargar la agenda.'
  }
}

async function abrir(id) {
  error.value = ''
  msg.value = ''
  try {
    const { data } = await api.get(`/instalacion/pedidos/${id}`)
    ficha.value = data
    prog.fechaProgramada = data.fechaProgramada || ''
    prog.horario = data.horario || ''
    prog.direccion = data.direccionInstalacion || data.clienteDireccion || ''
  } catch (e) {
    error.value = 'No se pudo abrir la ficha.'
  }
}

async function programar() {
  error.value = ''
  msg.value = ''
  try {
    const { data } = await api.post(`/instalacion/pedidos/${ficha.value.pedidoId}/programar`, {
      fechaProgramada: prog.fechaProgramada,
      horario: prog.horario || null,
      direccion: prog.direccion || null,
    })
    ficha.value = data
    msg.value = 'Instalación programada.'
    cargarLista()
  } catch (e) {
    error.value = e.response?.data?.message || 'No se pudo programar la instalación.'
  }
}

async function confirmar() {
  error.value = ''
  msg.value = ''
  try {
    await api.post(`/instalacion/pedidos/${ficha.value.pedidoId}/confirmar`, {
      conformidadCliente: conf.conformidadCliente,
      observaciones: conf.observaciones || null,
    })
    ficha.value = null
    conf.conformidadCliente = false
    conf.observaciones = ''
    msg.value = 'Instalación confirmada. El pedido quedó como entregado.'
    cargarLista()
  } catch (e) {
    error.value = e.response?.data?.message || 'No se pudo confirmar la instalación.'
  }
}

onMounted(cargarLista)
</script>

<template>
  <h2>Agenda de instalaciones</h2>
  <p v-if="error" class="error">{{ error }}</p>
  <p v-if="msg" class="ok">{{ msg }}</p>

  <table v-if="pedidos.length">
    <thead><tr><th>Código</th><th>Cliente</th><th>Mueble</th><th>Fecha</th><th>Horario</th><th>Estado</th><th></th></tr></thead>
    <tbody>
      <tr v-for="p in pedidos" :key="p.pedidoId">
        <td><b>{{ p.codigo }}</b></td>
        <td>{{ p.cliente }}</td>
        <td>{{ p.mueble }}</td>
        <td>{{ p.fechaProgramada || 'Sin programar' }}</td>
        <td>{{ p.horario || '—' }}</td>
        <td>{{ ETIQUETAS[p.estado] }}</td>
        <td><button class="btn" @click="abrir(p.pedidoId)">Abrir</button></td>
      </tr>
    </tbody>
  </table>
  <p v-else>No hay muebles pendientes de instalación.</p>

  <section v-if="ficha" class="caja">
    <h3>Ficha del servicio · {{ ficha.codigo }}</h3>
    <p><b>Mueble:</b> {{ ficha.mueble }}</p>
    <p><b>Cliente:</b> {{ ficha.clienteNombre }}</p>
    <p><b>Teléfono:</b> {{ ficha.clienteTelefono }}</p>
    <p><b>Dirección registrada:</b> {{ ficha.clienteDireccion || '—' }}</p>
    <p v-if="ficha.asignado"><b>Personal asignado:</b> {{ ficha.asignado }}</p>

    <h4>Programación</h4>
    <form @submit.prevent="programar" class="fila">
      <label>Fecha programada
        <input v-model="prog.fechaProgramada" type="date" required /></label>
      <label>Horario
        <input v-model="prog.horario" placeholder="09:00 - 11:00" /></label>
      <label class="ancho">Dirección de instalación
        <input v-model="prog.direccion" /></label>
      <button class="btn">Programar instalación</button>
    </form>

    <template v-if="ficha.estado === 'EN_INSTALACION'">
      <h4>Confirmación de campo</h4>
      <form @submit.prevent="confirmar" class="fila">
        <label><input type="checkbox" v-model="conf.conformidadCliente" /> Conformidad del cliente</label>
        <label class="ancho">Observaciones de la entrega
          <input v-model="conf.observaciones" /></label>
        <button class="btn verde">Confirmar instalación realizada</button>
      </form>
    </template>
  </section>
</template>

<style scoped>
.caja { background: #fff; padding: 1rem 1.25rem; border-radius: 8px; margin: 1rem 0; }
.caja p { margin: .3rem 0; }
.fila { display: flex; gap: 1rem; align-items: flex-end; flex-wrap: wrap; margin: 1rem 0; }
.fila label { font-size: .9rem; }
.fila input:not([type='checkbox']) { display: block; padding: .45rem; margin-top: .2rem; }
.ancho { flex: 1; min-width: 220px; }
.ancho input { width: 100%; box-sizing: border-box; }
.btn { padding: .5rem 1rem; background: #5b3a1e; color: #fff; border: 0; border-radius: 4px; cursor: pointer; }
.btn.verde { background: #1b7a3a; }
table { width: 100%; background: #fff; border-collapse: collapse; }
th, td { text-align: left; padding: .45rem; border-bottom: 1px solid #eee; }
.error { color: #b00020; }
.ok { color: #1b7a3a; }
</style>