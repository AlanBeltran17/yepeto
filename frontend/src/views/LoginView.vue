<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const router = useRouter()
const username = ref('')
const password = ref('')
const error = ref('')
const cargando = ref(false)

async function entrar() {
  error.value = ''
  cargando.value = true
  try {
    await auth.login(username.value, password.value)
    router.push(auth.inicio)
  } catch (e) {
    error.value = e.response?.status === 401
      ? 'Usuario o contraseña incorrectos.'
      : 'No se pudo conectar con el servidor.'
  } finally {
    cargando.value = false
  }
}
</script>

<template>
  <form class="login" @submit.prevent="entrar">
    <h2>Acceso del personal</h2>
    <label>Usuario <input v-model="username" required autofocus /></label>
    <label>Contraseña <input v-model="password" type="password" required /></label>
    <p v-if="error" class="error">{{ error }}</p>
    <button class="btn" :disabled="cargando">{{ cargando ? 'Ingresando...' : 'Ingresar' }}</button>
  </form>
</template>

<style scoped>
.login { background: #fff; padding: 1.5rem; border-radius: 8px; max-width: 360px; margin: 2rem auto; }
label { display: block; margin: .8rem 0; font-size: .9rem; }
input { display: block; width: 100%; padding: .5rem; margin-top: .2rem; box-sizing: border-box; }
.btn { padding: .6rem 1rem; background: #5b3a1e; color: #fff; border: 0; border-radius: 4px; cursor: pointer; }
.error { color: #b00020; }
</style>