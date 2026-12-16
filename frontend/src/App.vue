<script setup>
import { useRouter } from 'vue-router'
import { useAuthStore } from './stores/auth'
import { computed } from 'vue'

const auth = useAuthStore()
const router = useRouter()
const puedeCatalogo = computed(() =>
  ['ADMINISTRADOR', 'COMERCIALIZACION'].includes(auth.usuario?.rol))

function salir() {
  auth.logout()
  router.push('/')
}
</script>

<template>
  <header class="top">
    <h1>Carpintería Yepeto</h1>
    <nav>
      <RouterLink to="/">Catálogo</RouterLink>
      <RouterLink to="/solicitud">Mueble a medida</RouterLink>
      <RouterLink to="/rastreo">Rastrear pedido</RouterLink>
    </nav>
    <div class="sesion">
      <template v-if="auth.logueado">
        <RouterLink v-if="puedeCatalogo" to="/panel/catalogo">Gestión catálogo</RouterLink>
        <RouterLink v-if="puedeCatalogo" to="/panel/clientes">Clientes</RouterLink>
        <RouterLink v-if="puedeCatalogo" to="/panel/historial">Historial</RouterLink>
        <RouterLink :to="auth.inicio">Panel</RouterLink>
        <template v-if="auth.usuario?.rol === 'ADMINISTRADOR'">
          <RouterLink to="/taller">Taller</RouterLink>
          <RouterLink to="/instalaciones">Instalaciones</RouterLink>
          <RouterLink to="/admin/trabajadores">Trabajadores</RouterLink>
        </template>
        <span>{{ auth.usuario?.nombre }}</span>
        <button @click="salir">Cerrar sesión</button>
      </template>
      <RouterLink v-else to="/login">Personal</RouterLink>
    </div>
  </header>
  <main class="contenido">
    <RouterView />
  </main>
</template>

<style>
body { margin: 0; font-family: system-ui, sans-serif; background: #f5f5f5; color: #222; }
.top { display: flex; align-items: center; gap: 2rem; padding: 1rem 2rem; background: #5b3a1e; color: #fff; }
.top h1 { margin: 0; font-size: 1.4rem; }
.top a { color: #fff; text-decoration: none; }
.top nav { display: flex; gap: 1.25rem; }
.sesion { margin-left: auto; display: flex; gap: 1rem; align-items: center; }
.sesion button { padding: .3rem .7rem; cursor: pointer; }
.contenido { max-width: 1100px; margin: 0 auto; padding: 1.5rem; }
</style>