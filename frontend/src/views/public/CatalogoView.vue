<script setup>
import { ref, onMounted, watch } from 'vue'
import api from '../../services/api'
import { fotoUrl } from '../../utils/fotos'

const productos = ref([])
const categorias = ref([])
const categoriaId = ref('')
const busqueda = ref('')
const cargando = ref(false)
const error = ref('')

async function cargarProductos() {
  cargando.value = true
  error.value = ''
  try {
    const { data } = await api.get('/productos', {
      params: {
        categoriaId: categoriaId.value || undefined,
        q: busqueda.value || undefined,
      },
    })
    productos.value = data
  } catch (e) {
    error.value = 'No se pudo cargar el catálogo.'
  } finally {
    cargando.value = false
  }
}

function limpiar() {
  categoriaId.value = ''
  busqueda.value = ''
}

onMounted(async () => {
  const { data } = await api.get('/categorias')
  categorias.value = data
  cargarProductos()
})

watch([categoriaId, busqueda], cargarProductos)
</script>

<template>
  <h2>Catálogo de muebles</h2>

  <div class="filtros">
    <input v-model="busqueda" placeholder="Buscar en el catálogo" />
    <select v-model="categoriaId">
      <option value="">Todas las categorías</option>
      <option v-for="c in categorias" :key="c.id" :value="c.id">{{ c.nombre }}</option>
    </select>
    <button @click="limpiar">Limpiar filtros</button>
  </div>

  <p v-if="cargando">Cargando...</p>
  <p v-if="error" class="error">{{ error }}</p>
  <p v-if="!cargando && !error && productos.length === 0">No hay productos.</p>

  <div class="grid">
    <article v-for="p in productos" :key="p.id" class="card">
      <div class="foto">
        <img :src="fotoUrl(p.fotoPrincipal)" :alt="p.nombre"
             @error="(e) => (e.target.style.display = 'none')" />
        <span>Sin foto</span>
      </div>
      <h3>{{ p.nombre }}</h3>
      <p class="cat">{{ p.categoria }}</p>
      <p class="precio">Desde {{ p.precioReferencial }} Bs <small>(referencial)</small></p>
      <RouterLink :to="{ name: 'producto', params: { id: p.id } }" class="btn">Ver detalle</RouterLink>
    </article>
  </div>
</template>

<style scoped>
.filtros { display: flex; gap: .75rem; margin-bottom: 1.5rem; flex-wrap: wrap; }
.filtros input, .filtros select { padding: .5rem; }
.grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(240px, 1fr)); gap: 1rem; }
.card { background: #fff; border-radius: 8px; padding: 1rem; box-shadow: 0 1px 4px #0002; }
.foto { position: relative; height: 150px; background: #ddd; border-radius: 6px; overflow: hidden;
        display: flex; align-items: center; justify-content: center; color: #888; }
.foto img { position: absolute; inset: 0; width: 100%; height: 100%; object-fit: cover; }
.cat { color: #777; margin: 0; }
.precio { font-weight: 600; }
.btn { display: inline-block; padding: .4rem .8rem; background: #5b3a1e; color: #fff; border-radius: 4px; text-decoration: none; }
.error { color: #b00020; }
</style>