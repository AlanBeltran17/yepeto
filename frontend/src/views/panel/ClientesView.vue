<script setup>
import { ref, reactive, onMounted } from 'vue'
import api from '../../services/api'
import { ETIQUETAS } from '../../utils/estados'

const clientes = ref([])
const q = ref('')
const seleccionado = ref(null)
const error = ref('')
const msg = ref('')

const form = reactive({ nombre: '', telefono: '', correo: '', direccion: '' })

function fmt(f) {
  return new Date(f).toLocaleString('es-BO')
}

async function cargar() {
  try {
    const { data } = await api.get('/panel/clientes', { params: { q: q.value || undefined } })
    clientes.value = data
  } catch (e) {
    error.value = 'No se pudo cargar la lista de clientes.'
  }
}

async function abrir(id) {
  error.value = ''
  msg.value = ''
  try {
    const { data } = await api.get(`/panel/clientes/${id}`)
    seleccionado.value = data
    Object.assign(form, {
      nombre: data.nombre, telefono: data.telefono,
      correo: data.correo || '', direccion: data.direccion || '',
    })
    window.scrollTo({ top: document.body.scrollHeight, behavior: 'smooth' })
  } catch (e) {
    error.value = 'No se pudo abrir el cliente.'
  }
}

async function guardar() {
  error.value = ''
  msg.value = ''
  try {
    const { data } = await api.put(`/panel/clientes/${seleccionado.value.id}`, {
      nombre: form.nombre,
      telefono: form.telefono,
      correo: form.correo || null,
      direccion: form.direccion || null,
    })
    seleccionado.value = data
    msg.value = 'Datos del cliente actualizados.'
    cargar()
  } catch (e) {
    error.value = e.response?.data?.message || 'No se pudieron guardar los cambios.'
  }
}

onMounted(cargar)
</script>

<template>
  <h2>Clientes</h2>

  <div class="filtros">
    <label>Buscar cliente
      <input v-model="q" placeholder="Nombre, teléfono o correo" @keyup.enter="cargar" /></label>
    <button class="btn" @click="cargar">Buscar</button>
  </div>

  <p v-if="error" class="error">{{ error }}</p>
  <p v-if="msg" class="ok">{{ msg }}</p>

  <table v-if="clientes.length">
    <thead>
      <tr><th>Nombre</th><th>Teléfono</th><th>Correo</th><th>Dirección</th><th>Solicitudes</th><th></th></tr>
    </thead>
    <tbody>
      <tr v-for="c in clientes" :key="c.id">
        <td>{{ c.nombre }}</td>
        <td>{{ c.telefono }}</td>
        <td>{{ c.correo || '—' }}</td>
        <td>{{ c.direccion || '—' }}</td>
        <td>{{ c.solicitudes }}</td>
        <td><button class="link" @click="abrir(c.id)">Ver / editar</button></td>
      </tr>
    </tbody>
  </table>
  <p v-else>No hay clientes con ese filtro.</p>

  <section v-if="seleccionado" class="caja">
    <h3>Datos de contacto de {{ seleccionado.nombre }}</h3>
    <form @submit.prevent="guardar">
      <div class="grid">
        <label>Nombre * <input v-model="form.nombre" required /></label>
        <label>Teléfono / WhatsApp * <input v-model="form.telefono" required /></label>
        <label>Correo <input v-model="form.correo" type="email" /></label>
        <label>Dirección <input v-model="form.direccion" /></label>
      </div>
      <button class="btn">Guardar cambios</button>
    </form>

    <h4>Solicitudes del cliente</h4>
    <table v-if="seleccionado.solicitudes.length">
      <thead><tr><th>Código</th><th>Mueble</th><th>Fecha</th><th>Estado</th><th></th></tr></thead>
      <tbody>
        <tr v-for="s in seleccionado.solicitudes" :key="s.id">
          <td><b>{{ s.codigo }}</b></td>
          <td>{{ s.mueble }}</td>
          <td>{{ fmt(s.fecha) }}</td>
          <td>{{ ETIQUETAS[s.estado] }}</td>
          <td><RouterLink :to="{ name: 'panel-solicitud', params: { id: s.id } }">Abrir</RouterLink></td>
        </tr>
      </tbody>
    </table>
    <p v-else>Este cliente aún no tiene solicitudes.</p>
  </section>
</template>

<style scoped>
.filtros { display: flex; gap: 1rem; align-items: flex-end; margin-bottom: 1rem; }
label { display: block; font-size: .9rem; }
input { display: block; padding: .45rem; margin-top: .2rem; width: 100%; box-sizing: border-box; }
.filtros input { width: 280px; }
.btn { padding: .5rem 1rem; background: #5b3a1e; color: #fff; border: 0; border-radius: 4px; cursor: pointer; }
table { width: 100%; background: #fff; border-collapse: collapse; border-radius: 8px; overflow: hidden; }
th, td { text-align: left; padding: .5rem; border-bottom: 1px solid #eee; }
.link { background: none; border: 0; color: #5b3a1e; text-decoration: underline; cursor: pointer; }
.caja { background: #fff; padding: 1rem 1.25rem; border-radius: 8px; margin-top: 1.5rem; }
.grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(240px, 1fr)); gap: .8rem 1rem; margin-bottom: 1rem; }
.error { color: #b00020; }
.ok { color: #1b7a3a; }
</style>