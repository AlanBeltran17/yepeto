<script setup>
import { ref, reactive, onMounted } from 'vue'
import api from '../../services/api'
import { ETIQUETAS_ROL } from '../../utils/estados'

const trabajadores = ref([])
const roles = ref([])
const q = ref('')
const error = ref('')
const msg = ref('')
const editandoId = ref(null)

const form = reactive({
  nombre: '', ci: '', telefono: '', correo: '', username: '', password: '', rolId: '',
})

function limpiar() {
  editandoId.value = null
  Object.assign(form, {
    nombre: '', ci: '', telefono: '', correo: '', username: '', password: '', rolId: '',
  })
}

async function cargar() {
  try {
    const { data } = await api.get('/admin/trabajadores', {
      params: { q: q.value || undefined },
    })
    trabajadores.value = data
  } catch (e) {
    error.value = 'No se pudo cargar la lista de trabajadores.'
  }
}

function editar(t) {
  error.value = ''
  msg.value = ''
  editandoId.value = t.id
  Object.assign(form, {
    nombre: t.nombre, ci: t.ci, telefono: t.telefono || '', correo: t.correo || '',
    username: t.username, password: '', rolId: t.rolId,
  })
  window.scrollTo({ top: document.body.scrollHeight, behavior: 'smooth' })
}

async function guardar() {
  error.value = ''
  msg.value = ''
  try {
    if (editandoId.value) {
      await api.put(`/admin/trabajadores/${editandoId.value}`, form)
      msg.value = 'Trabajador actualizado.'
    } else {
      await api.post('/admin/trabajadores', form)
      msg.value = 'Trabajador registrado.'
    }
    limpiar()
    cargar()
  } catch (e) {
    error.value = e.response?.data?.message || 'No se pudo guardar el trabajador.'
  }
}

async function alternar(t) {
  error.value = ''
  msg.value = ''
  try {
    await api.put(`/admin/trabajadores/${t.id}/activo`, { activo: !t.activo })
    msg.value = t.activo ? 'Trabajador dado de baja.' : 'Trabajador reactivado.'
    cargar()
  } catch (e) {
    error.value = e.response?.data?.message || 'No se pudo cambiar el estado.'
  }
}

onMounted(async () => {
  const { data } = await api.get('/admin/roles')
  roles.value = data
  cargar()
})
</script>

<template>
  <h2>Trabajadores</h2>

  <div class="filtros">
    <label>Buscar
      <input v-model="q" placeholder="Nombre, usuario o CI" @keyup.enter="cargar" />
    </label>
    <button class="btn" @click="cargar">Buscar</button>
  </div>

  <p v-if="error" class="error">{{ error }}</p>
  <p v-if="msg" class="ok">{{ msg }}</p>

  <table v-if="trabajadores.length">
    <thead>
      <tr><th>Nombre</th><th>CI</th><th>Usuario</th><th>Rol</th><th>Teléfono</th><th>Estado</th><th></th></tr>
    </thead>
    <tbody>
      <tr v-for="t in trabajadores" :key="t.id" :class="{ baja: !t.activo }">
        <td>{{ t.nombre }}</td>
        <td>{{ t.ci }}</td>
        <td>{{ t.username }}</td>
        <td>{{ ETIQUETAS_ROL[t.rol] || t.rol }}</td>
        <td>{{ t.telefono || '—' }}</td>
        <td>{{ t.activo ? 'Activo' : 'De baja' }}</td>
        <td class="acciones">
          <button class="link" @click="editar(t)">Editar</button>
          <button class="link" @click="alternar(t)">{{ t.activo ? 'Dar de baja' : 'Reactivar' }}</button>
        </td>
      </tr>
    </tbody>
  </table>
  <p v-else>No hay trabajadores con ese filtro.</p>

  <form class="caja" @submit.prevent="guardar">
    <h3>{{ editandoId ? 'Editar trabajador' : 'Registrar trabajador' }}</h3>
    <div class="grid">
      <label>Nombre completo * <input v-model="form.nombre" required /></label>
      <label>CI * <input v-model="form.ci" required /></label>
      <label>Teléfono <input v-model="form.telefono" /></label>
      <label>Correo <input v-model="form.correo" type="email" /></label>
      <label>Usuario *
        <input v-model="form.username" required :disabled="!!editandoId" /></label>
      <label>{{ editandoId ? 'Nueva contraseña (vacío = no cambiar)' : 'Contraseña * (mínimo 6)' }}
        <input v-model="form.password" type="password" minlength="6" :required="!editandoId" /></label>
      <label>Rol *
        <select v-model="form.rolId" required>
          <option value="" disabled>Elegir...</option>
          <option v-for="r in roles" :key="r.id" :value="r.id">
            {{ ETIQUETAS_ROL[r.nombre] || r.nombre }}
          </option>
        </select></label>
    </div>
    <button class="btn">{{ editandoId ? 'Guardar cambios' : 'Registrar trabajador' }}</button>
    <button v-if="editandoId" class="btn gris" type="button" @click="limpiar">Cancelar</button>
  </form>
</template>

<style scoped>
.filtros { display: flex; gap: 1rem; align-items: flex-end; margin-bottom: 1rem; }
label { display: block; font-size: .9rem; }
input, select { display: block; padding: .45rem; margin-top: .2rem; width: 100%; box-sizing: border-box; }
.filtros input { width: 260px; }
.btn { padding: .5rem 1rem; background: #5b3a1e; color: #fff; border: 0; border-radius: 4px; cursor: pointer; margin-right: .5rem; }
.btn.gris { background: #777; }
table { width: 100%; background: #fff; border-collapse: collapse; border-radius: 8px; overflow: hidden; }
th, td { text-align: left; padding: .55rem; border-bottom: 1px solid #eee; }
tr.baja td { color: #999; }
.acciones { white-space: nowrap; }
.link { background: none; border: 0; color: #5b3a1e; text-decoration: underline; cursor: pointer; padding: 0 .4rem; }
.caja { background: #fff; padding: 1rem 1.25rem; border-radius: 8px; margin-top: 1.5rem; }
.grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(240px, 1fr)); gap: .8rem 1rem; margin-bottom: 1rem; }
.error { color: #b00020; }
.ok { color: #1b7a3a; }
</style>