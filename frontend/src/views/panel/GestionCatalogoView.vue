<script setup>
import { ref, reactive, onMounted } from 'vue'
import api from '../../services/api'
import { fotoUrl } from '../../utils/fotos'

const productos = ref([])
const categorias = ref([])
const q = ref('')
const categoriaFiltro = ref('')
const estadoFiltro = ref('')
const editando = ref(null)
const nuevaCategoria = ref('')
const subiendo = ref(false)
const error = ref('')
const msg = ref('')

const form = reactive({
  nombre: '', descripcion: '', categoriaId: '', medidasReferencia: '',
  coloresDisponibles: '', acabado: '', materiales: '', precioReferencial: null,
})

function limpiar() {
  editando.value = null
  Object.assign(form, {
    nombre: '', descripcion: '', categoriaId: '', medidasReferencia: '',
    coloresDisponibles: '', acabado: '', materiales: '', precioReferencial: null,
  })
}

async function cargarCategorias() {
  const { data } = await api.get('/categorias')
  categorias.value = data
}

async function cargar() {
  try {
    const { data } = await api.get('/panel/productos', {
      params: {
        q: q.value || undefined,
        categoriaId: categoriaFiltro.value || undefined,
        disponible: estadoFiltro.value || undefined,
      },
    })
    productos.value = data
  } catch (e) {
    error.value = 'No se pudo cargar el catálogo.'
  }
}

function editar(p) {
  error.value = ''
  msg.value = ''
  editando.value = p
  Object.assign(form, {
    nombre: p.nombre, descripcion: p.descripcion || '', categoriaId: p.categoriaId,
    medidasReferencia: p.medidasReferencia || '', coloresDisponibles: p.coloresDisponibles || '',
    acabado: p.acabado || '', materiales: p.materiales || '',
    precioReferencial: p.precioReferencial,
  })
  window.scrollTo({ top: document.body.scrollHeight, behavior: 'smooth' })
}

async function guardar() {
  error.value = ''
  msg.value = ''
  const payload = { ...form }
  for (const k in payload) if (payload[k] === '') payload[k] = null
  try {
    if (editando.value) {
      const { data } = await api.put(`/panel/productos/${editando.value.id}`, payload)
      editando.value = data
      msg.value = 'Producto actualizado.'
    } else {
      const { data } = await api.post('/panel/productos', payload)
      editar(data)
      msg.value = 'Producto creado. Ahora puedes agregar fotografías.'
    }
    cargar()
  } catch (e) {
    error.value = e.response?.data?.message || 'No se pudo guardar el producto. Revisa los datos.'
  }
}

async function alternar(p) {
  error.value = ''
  msg.value = ''
  try {
    await api.put(`/panel/productos/${p.id}/disponible`, { disponible: !p.disponible })
    msg.value = p.disponible ? 'Producto retirado del catálogo.' : 'Producto reactivado.'
    if (editando.value?.id === p.id) limpiar()
    cargar()
  } catch (e) {
    error.value = e.response?.data?.message || 'No se pudo cambiar la disponibilidad.'
  }
}

async function crearCategoria() {
  if (!nuevaCategoria.value.trim()) return
  error.value = ''
  try {
    const { data } = await api.post('/panel/categorias', { nombre: nuevaCategoria.value })
    await cargarCategorias()
    form.categoriaId = data.id
    nuevaCategoria.value = ''
    msg.value = 'Categoría creada.'
  } catch (e) {
    error.value = e.response?.data?.message || 'No se pudo crear la categoría.'
  }
}

async function subirFoto(ev) {
  const archivo = ev.target.files[0]
  if (!archivo) return
  error.value = ''
  msg.value = ''
  subiendo.value = true
  try {
    const fd = new FormData()
    fd.append('archivo', archivo)
    const { data } = await api.post(`/panel/productos/${editando.value.id}/fotos`, fd)
    editando.value = data
    msg.value = 'Foto agregada.'
    cargar()
  } catch (e) {
    error.value = e.response?.data?.message
      || 'No se pudo subir la imagen (máximo 5 MB, formato JPG, PNG o WEBP).'
  } finally {
    subiendo.value = false
    ev.target.value = ''
  }
}

async function hacerPrincipal(f) {
  try {
    const { data } = await api.put(`/panel/productos/${editando.value.id}/fotos/${f.id}/principal`)
    editando.value = data
    cargar()
  } catch (e) {
    error.value = 'No se pudo cambiar la foto principal.'
  }
}

async function eliminarFoto(f) {
  if (!confirm('¿Eliminar esta fotografía?')) return
  try {
    const { data } = await api.delete(`/panel/productos/${editando.value.id}/fotos/${f.id}`)
    editando.value = data
    msg.value = 'Foto eliminada.'
    cargar()
  } catch (e) {
    error.value = 'No se pudo eliminar la foto.'
  }
}

onMounted(() => {
  cargarCategorias()
  cargar()
})
</script>

<template>
  <h2>Productos del catálogo</h2>

  <div class="filtros">
    <label>Buscar producto
      <input v-model="q" placeholder="Nombre" @keyup.enter="cargar" /></label>
    <label>Categoría
      <select v-model="categoriaFiltro" @change="cargar">
        <option value="">Todas</option>
        <option v-for="c in categorias" :key="c.id" :value="c.id">{{ c.nombre }}</option>
      </select></label>
    <label>Estado
      <select v-model="estadoFiltro" @change="cargar">
        <option value="">Todos</option>
        <option value="true">Activos</option>
        <option value="false">Retirados</option>
      </select></label>
    <button class="btn" @click="cargar">Filtrar</button>
    <button class="btn gris" @click="limpiar">Nuevo producto</button>
  </div>

  <p v-if="error" class="error">{{ error }}</p>
  <p v-if="msg" class="ok">{{ msg }}</p>

  <table v-if="productos.length">
    <thead>
      <tr><th>Imagen</th><th>Nombre</th><th>Categoría</th><th>Precio ref.</th><th>Estado</th><th></th></tr>
    </thead>
    <tbody>
      <tr v-for="p in productos" :key="p.id" :class="{ baja: !p.disponible }">
        <td>
          <img v-if="p.fotoPrincipal" :src="fotoUrl(p.fotoPrincipal)" class="mini"
               @error="(e) => (e.target.style.visibility = 'hidden')" />
        </td>
        <td>{{ p.nombre }}</td>
        <td>{{ p.categoria }}</td>
        <td>{{ p.precioReferencial }} Bs</td>
        <td>{{ p.disponible ? 'Activo' : 'Retirado' }}</td>
        <td class="acciones">
          <button class="link" @click="editar(p)">Editar</button>
          <button class="link" @click="alternar(p)">{{ p.disponible ? 'Retirar' : 'Reactivar' }}</button>
        </td>
      </tr>
    </tbody>
  </table>
  <p v-else>No hay productos con ese filtro.</p>

  <form class="caja" @submit.prevent="guardar">
    <h3>{{ editando ? 'Editar producto' : 'Registrar producto' }}</h3>
    <div class="grid">
      <label>Nombre del producto * <input v-model="form.nombre" required /></label>
      <label>Categoría *
        <select v-model="form.categoriaId" required>
          <option value="" disabled>Elegir...</option>
          <option v-for="c in categorias" :key="c.id" :value="c.id">{{ c.nombre }}</option>
        </select></label>
      <label>Precio referencial base (Bs) *
        <input v-model.number="form.precioReferencial" type="number" min="0" step="0.01" required /></label>
      <label>Medidas de referencia <input v-model="form.medidasReferencia" placeholder="200 x 180 x 55 cm" /></label>
      <label>Colores disponibles <input v-model="form.coloresDisponibles" placeholder="Blanco, Wenge" /></label>
      <label>Acabado <input v-model="form.acabado" /></label>
      <label>Materiales <input v-model="form.materiales" /></label>
    </div>
    <label>Descripción general
      <textarea v-model="form.descripcion" rows="3"></textarea></label>

    <div class="nueva-cat">
      <label>¿No está la categoría? Créala:
        <input v-model="nuevaCategoria" placeholder="Ej. Closets" @keyup.enter.prevent="crearCategoria" /></label>
      <button class="btn gris" type="button" @click="crearCategoria">Agregar categoría</button>
    </div>

    <button class="btn">{{ editando ? 'Guardar cambios' : 'Guardar producto' }}</button>
    <button v-if="editando" class="btn gris" type="button" @click="limpiar">Cancelar edición</button>
  </form>

  <section v-if="editando" class="caja">
    <h3>Fotografías de «{{ editando.nombre }}»</h3>
    <div class="fotos">
      <figure v-for="f in editando.fotos" :key="f.id">
        <img :src="fotoUrl(f.ruta)" @error="(e) => (e.target.style.opacity = 0.2)" />
        <figcaption>
          <span v-if="f.esPrincipal" class="tag">Principal</span>
          <button v-else class="link" @click="hacerPrincipal(f)">Hacer principal</button>
          <button class="link rojo" @click="eliminarFoto(f)">Eliminar</button>
        </figcaption>
      </figure>
      <p v-if="!editando.fotos.length">Este producto aún no tiene fotografías.</p>
    </div>
    <label>Agregar fotografía (JPG, PNG o WEBP, máx. 5 MB)
      <input type="file" accept="image/jpeg,image/png,image/webp"
             :disabled="subiendo" @change="subirFoto" /></label>
    <p v-if="subiendo">Subiendo...</p>
  </section>
</template>

<style scoped>
.filtros { display: flex; gap: 1rem; align-items: flex-end; flex-wrap: wrap; margin-bottom: 1rem; }
label { display: block; font-size: .9rem; }
input, select, textarea { display: block; padding: .45rem; margin-top: .2rem; width: 100%; box-sizing: border-box; }
.filtros input, .filtros select { width: auto; min-width: 160px; }
.btn { padding: .5rem 1rem; background: #5b3a1e; color: #fff; border: 0; border-radius: 4px; cursor: pointer; margin-right: .5rem; }
.btn.gris { background: #777; }
table { width: 100%; background: #fff; border-collapse: collapse; border-radius: 8px; overflow: hidden; }
th, td { text-align: left; padding: .5rem; border-bottom: 1px solid #eee; vertical-align: middle; }
tr.baja td { color: #999; }
.mini { width: 56px; height: 42px; object-fit: cover; border-radius: 4px; background: #ddd; }
.acciones { white-space: nowrap; }
.link { background: none; border: 0; color: #5b3a1e; text-decoration: underline; cursor: pointer; padding: 0 .4rem; }
.link.rojo { color: #b00020; }
.caja { background: #fff; padding: 1rem 1.25rem; border-radius: 8px; margin-top: 1.5rem; }
.grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(240px, 1fr)); gap: .8rem 1rem; margin-bottom: 1rem; }
.nueva-cat { display: flex; gap: 1rem; align-items: flex-end; margin: 1rem 0; }
.nueva-cat label { flex: 1; max-width: 320px; }
.fotos { display: flex; gap: 1rem; flex-wrap: wrap; margin-bottom: 1rem; }
.fotos figure { margin: 0; width: 160px; }
.fotos img { width: 160px; height: 120px; object-fit: cover; border-radius: 6px; background: #ddd; }
.fotos figcaption { display: flex; justify-content: space-between; align-items: center; font-size: .85rem; }
.tag { background: #f1e8de; padding: .1rem .5rem; border-radius: 10px; }
.error { color: #b00020; }
.ok { color: #1b7a3a; }
</style>