export const API_BASE = 'http://localhost:8080'

export function fotoUrl(ruta) {
  if (!ruta) return ''
  return ruta.startsWith('http') ? ruta : API_BASE + ruta
}