<script setup>
import { ref, onMounted } from 'vue'
import api from '../../services/api'
import { fotoUrl } from '../../utils/fotos'

const props = defineProps({ id: String })
const producto = ref(null)
const error = ref('')

onMounted(async () => {
  try {
    const { data } = await api.get(`/productos/${props.id}`)
    producto.value = data
  } catch (e) {
    error.value = 'Producto no encontrado.'
  }
})
</script>

<template>
  <RouterLink to="/">← Volver al catálogo</RouterLink>
  <p v-if="error" class="error">{{ error }}</p>

  <section v-if="producto" class="detalle">
    <div class="foto">
      <img :src="fotoUrl(producto.fotoPrincipal)" :alt="producto.nombre"
           @error="(e) => (e.target.style.display = 'none')" />
      <span>Sin foto</span>
    </div>
    <div>
      <h2>{{ producto.nombre }}</h2>
      <p>{{ producto.descripcion }}</p>
      <ul>
        <li><b>Categoría:</b> {{ producto.categoria }}</li>
        <li><b>Medidas de referencia:</b> {{ producto.medidasReferencia }}</li>
        <li><b>Colores:</b> {{ producto.coloresDisponibles }}</li>
        <li><b>Acabado:</b> {{ producto.acabado }}</li>
        <li><b>Materiales:</b> {{ producto.materiales }}</li>
        <li><b>Precio referencial:</b> {{ producto.precioReferencial }} Bs</li>
      </ul>
      <RouterLink class="btn"
        :to="{ name: 'solicitud', query: { productoId: producto.id } }">
        Solicitar cotización
      </RouterLink>
    </div>
  </section>
</template>

<style scoped>
.detalle { display: grid; grid-template-columns: 1fr 1fr; gap: 2rem; margin-top: 1rem; }
.foto { position: relative; height: 300px; background: #ddd; border-radius: 8px; overflow: hidden;
        display: flex; align-items: center; justify-content: center; color: #888; }
.foto img { position: absolute; inset: 0; width: 100%; height: 100%; object-fit: cover; }
.btn { padding: .6rem 1rem; background: #5b3a1e; color: #fff; border: 0; border-radius: 4px; }
.btn {display: inline-block; text-decoration: none;}
.btn:disabled { opacity: .6; }
.error { color: #b00020; }
@media (max-width: 700px) { .detalle { grid-template-columns: 1fr; } }
</style>