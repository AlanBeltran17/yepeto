import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '../services/api'

export const useAuthStore = defineStore('auth', () => {
  const usuario = ref(JSON.parse(sessionStorage.getItem('yepeto_usuario') || 'null'))
  const logueado = computed(() => !!usuario.value)

  const inicio = computed(() => {
    switch (usuario.value?.rol) {
      case 'FABRICACION': return '/taller'
      case 'INSTALACION': return '/instalaciones'
      default: return '/panel'
    }
  })

  async function login(username, password) {
    const token = 'Basic ' + btoa(`${username}:${password}`)
    const { data } = await api.get('/auth/me', { headers: { Authorization: token } })
    sessionStorage.setItem('yepeto_token', token)
    sessionStorage.setItem('yepeto_usuario', JSON.stringify(data))
    usuario.value = data
  }

  function logout() {
    sessionStorage.removeItem('yepeto_token')
    sessionStorage.removeItem('yepeto_usuario')
    usuario.value = null
  }

  return { usuario, logueado, inicio, login, logout }
})
