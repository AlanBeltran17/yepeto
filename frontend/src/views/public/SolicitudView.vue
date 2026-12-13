<script setup>
import { guardarCodigo } from '../../utils/misSolicitudes'
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import api from '../../services/api'

const route = useRoute()
const producto = ref(null)
const enviando = ref(false)
const error = ref('')
const codigo = ref('')

const form = reactive({
  nombre: '', telefono: '', correo: '', direccion: '',
  medidasAproximadas: '', color: '', distribucion: '',
  cantidadCompartimentos: null, tipoPuertas: '', accesorios: '',
  acabado: '', observaciones: '',
})

onMounted(async () => {
  const id = route.query.productoId
  if (id) {
    try {
      const { data } = await api.get(`/productos/${id}`)
      producto.value = data
    } catch (e) {
      error.value = 'El producto seleccionado no está disponible.'
    }
  }
})

async function enviar() {
  error.value = ''
  enviando.value = true
  try {
    const payload = { ...form, productoId: producto.value?.id ?? null }
    for (const k in payload) if (payload[k] === '') payload[k] = null
    const { data } = await api.post('/solicitudes', payload)
    codigo.value = data.codigo
    guardarCodigo(data.codigo, producto.value?.nombre ?? 'Mueble a medida')
  } catch (e) {
    error.value = e.response?.data?.message
      || 'No se pudo enviar la solicitud. Revisa los datos e inténtalo de nuevo.'
  } finally {
    enviando.value = false
  }
}

function copiar() {
  navigator.clipboard?.writeText(codigo.value)
}
</script>

<template>
  <section v-if="codigo" class="ok">
    <h2>¡Solicitud enviada!</h2>
    <p>Guarda tu código de seguimiento:</p>
    <p class="codigo">{{ codigo }}</p>
    <button class="btn" type="button" @click="copiar">Copiar código</button>
    <p class="nota">Guárdalo o toma una captura de pantalla: lo necesitarás para consultar tu pedido.</p>
    <p>El personal de comercialización se comunicará contigo para confirmar los detalles.</p>
    <RouterLink :to="{ name: 'rastreo', params: { codigo } }" class="btn">Ver el estado</RouterLink>
  </section>

  <form v-else @submit.prevent="enviar" class="form">
    <h2>{{ producto ? 'Solicitar cotización' : 'Solicitud de mueble a medida' }}</h2>
    <p v-if="producto" class="base">Mueble base: <b>{{ producto.nombre }}</b></p>

    <fieldset>
      <legend>Especificaciones</legend>
      <label>Medidas aproximadas (ancho x alto x profundidad, cm)
        <input v-model="form.medidasAproximadas" placeholder="200 x 180 x 55" /></label>
      <label>Color preferido <input v-model="form.color" /></label>
      <label>Acabado <input v-model="form.acabado" /></label>
      <label>Distribución interna <input v-model="form.distribucion" /></label>
      <label>Cantidad de compartimentos
        <input v-model.number="form.cantidadCompartimentos" type="number" min="0" /></label>
      <label>Tipo de puertas <input v-model="form.tipoPuertas" /></label>
      <label>Accesorios <input v-model="form.accesorios" /></label>
      <label>{{ producto ? 'Observaciones' : 'Describe el mueble que necesitas *' }}
        <textarea v-model="form.observaciones" rows="4"
                  :required="!producto"></textarea></label>
    </fieldset>

    <fieldset>
      <legend>Datos de contacto</legend>
      <label>Nombre completo * <input v-model="form.nombre" required /></label>
      <label>Teléfono (WhatsApp) * <input v-model="form.telefono" required /></label>
      <label>Correo electrónico <input v-model="form.correo" type="email" /></label>
      <label>Dirección para visita técnica <input v-model="form.direccion" /></label>
    </fieldset>

    <p v-if="error" class="error">{{ error }}</p>
    <button class="btn" :disabled="enviando">
      {{ enviando ? 'Enviando...' : 'Enviar solicitud' }}
    </button>
    <p class="nota">El personal de comercialización se comunicará contigo para confirmar medidas y precio.</p>
  </form>
</template>

<style scoped>
.form { background: #fff; padding: 1.5rem; border-radius: 8px; max-width: 700px; }
fieldset { border: 1px solid #ddd; border-radius: 6px; margin-bottom: 1rem; }
label { display: block; margin: .6rem 0; font-size: .9rem; }
input, textarea { display: block; width: 100%; padding: .5rem; margin-top: .2rem; box-sizing: border-box; }
.btn { display: inline-block; padding: .6rem 1rem; background: #5b3a1e; color: #fff; border: 0;
       border-radius: 4px; text-decoration: none; cursor: pointer; }
.btn:disabled { opacity: .6; }
.base { background: #f1e8de; padding: .5rem .75rem; border-radius: 4px; }
.nota { color: #777; font-size: .85rem; }
.error { color: #b00020; }
.ok { background: #fff; padding: 2rem; border-radius: 8px; text-align: center; }
.codigo { font-size: 2rem; font-weight: 700; letter-spacing: 2px; color: #5b3a1e; }
</style>